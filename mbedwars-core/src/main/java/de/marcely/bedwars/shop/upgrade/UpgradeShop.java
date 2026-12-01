package de.marcely.bedwars.shop.upgrade;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Marker;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerBuyUpgradeEvent;
import de.marcely.bedwars.api.event.player.PlayerOpenUpgradeShopEvent;
import de.marcely.bedwars.api.event.player.PlayerBuyUpgradeEvent.DefaultProblem;
import de.marcely.bedwars.api.event.player.PlayerBuyUpgradeEvent.Problem;
import de.marcely.bedwars.api.game.upgrade.QueuedTrap;
import de.marcely.bedwars.api.game.upgrade.Upgrade;
import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.UpgradeShopOpenCause;
import de.marcely.bedwars.api.game.upgrade.UpgradeState;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandler;
import de.marcely.bedwars.api.game.upgrade.Upgrade.State;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayout;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.gui.AddItemCondition;
import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.ClickListener.Silent;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.api.impl.arena.ImplArena;
import de.marcely.bedwars.api.impl.shop.upgrade.ImplUpgrade;
import de.marcely.bedwars.api.impl.shop.upgrade.ImplUpgradeState;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.shop.ShopLayoutsPropertiesConfig;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.config.shop.UpgradeShopConfig;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class UpgradeShop {
   public static void open(Player var0, UpgradeShopOpenCause var1) {
      Arena var2 = Service.arenasContainer.getArenaByPlayer(var0);
      open(var0, var2, var2 != null ? var2.getPlayersHandler().getTeam(var0) : null, var1);
   }

   public static void open(Player var0, UpgradeShopLayout var1, UpgradeShopOpenCause var2) {
      Arena var3 = Service.arenasContainer.getArenaByPlayer(var0);
      open(var0, var3, var3 != null ? var3.getPlayersHandler().getTeam(var0) : null, var1, var2, null);
   }

   public static void open(Player var0, @Nullable Arena var1, @Nullable Team var2, UpgradeShopOpenCause var3) {
      Validate.notNull(var0, "player");
      Validate.notNull(var3, "cause");
      UpgradeShopLayout var4 = UpgradeShopConfig.getLayoutForPlayer(var0);
      if (var4 == null) {
         var0.sendMessage(
            ChatColor.DARK_RED
               + "Please report this to an admin: "
               + ChatColor.RED
               + "\""
               + UpgradeShopConfig.layoutName
               + "\" is not a valid upgrade shop layout. Rename it in upgrade-shop.yml"
         );
      } else {
         open(var0, var1, var2, UpgradeShopConfig.getLayoutForPlayer(var0), var3, null);
      }
   }

   public static void open(Player var0, @Nullable Arena var1, @Nullable Team var2, UpgradeShopLayout var3, UpgradeShopOpenCause var4, @Nullable Object var5) {
      Validate.notNull(var0, "player");
      Validate.notNull(var3, "layout");
      Validate.notNull(var4, "cause");
      ImplUpgradeState var6 = var1 != null && var2 != null ? var1.getTeamsHandler().getOrCreateUpgradeState(var2) : new ImplUpgradeState(null, var2);
      PlayerOpenUpgradeShopEvent var7 = new PlayerOpenUpgradeShopEvent(var0, var1 != null ? var1.getApiArena() : null, var2, var3, var4, var5);
      Bukkit.getPluginManager().callEvent(var7);
      if (!var7.isCancelled()) {
         var3 = var7.getLayout();
         var5 = var7.getLayoutData();
         boolean var13 = BukkitUtil.hasOpenCustomInventory(var0);
         UpgradeShopLayout var8 = var3;
         Object var9 = var5;
         List var10 = collectUpgradeLevels(var6, var1);
         Service.playerPropertiesStorage.getOrLoadSync(var0, var9x -> Service.asyncSpontaneousProcessor.supplyAsync(() -> UpgradeShopRenderer.renderUpgradeShop(var8, var9, var0, var2, var1, var9x, var10, var6), var4xx -> {
            if (var4xx != null && (var1 == null || var1.getPlayersHandler().contains(var0))) {
               if (!var13 || BukkitUtil.hasOpenCustomInventory(var0)) {
                  Bukkit.getPluginManager().callEvent(var4xx);
                  if (var4xx.getGUI() != null) {
                     if (var4.isInitial()) {
                        Sounds.UPGRADESHOP_OPEN.play(var0);
                     }

                     var4xx.getGUI().open(var0);
                     if (!var4xx.getGUI().getPlayers().isEmpty()) {
                        Service.weakMetadataStore.addMarker(var0, Marker.OPEN_UPGRADE_SHOP);
                        var4xx.getGUI().addCloseListener(var0xxx -> Service.weakMetadataStore.removeMarker(var0xxx, Marker.OPEN_UPGRADE_SHOP));
                     }
                  }
               }
            }
         }));
      }
   }

   public static boolean buyUpgrade(Upgrade var0, Player var1, Team var2, @Nullable Arena var3) {
      if (var3 != null && var3.getStatus() == ArenaStatus.RUNNING) {
         ImplUpgradeState var4 = var3.getTeamsHandler().getOrCreateUpgradeState(var2);
         if (var4 == null) {
            return false;
         }

         UpgradeLevel var5 = var4.getNextUpgradeLevel(var0);
         if (var5 == null) {
            var5 = var0.getMaxLevel();
         }

         State var6 = ((ImplUpgrade)var5.getUpgrade()).getState(var1, var4);
         ArrayList var7 = new ArrayList();
         switch (var6) {
            case NOT_UPGRADEABLE:
               var7.add(DefaultProblem.NOT_ENOUGH_ITEMS.get());
               break;
            case MAXIMUM:
               var7.add(DefaultProblem.MAX_UPGRADE_VALUE.get());
         }

         PlayerBuyUpgradeEvent var8 = new PlayerBuyUpgradeEvent(var1, var3.getApiArena(), var2, var4, var5, var7, true, true, true, true);
         Bukkit.getPluginManager().callEvent(var8);
         if (!var8.getProblems().isEmpty()) {
            try {
               ((Problem)var8.getProblems().get(0)).handleNotification(var8);
            } catch (Throwable var15) {
               var15.printStackTrace();
            }

            return false;
         } else {
            if (var8.isTakingPayments()) {
               DropType var9 = (DropType)var5.getPriceDropType();
               int var10 = var5.getPriceAmount(var3.getApiArena(), var2);
               if (var9.getCustomHandler() != null) {
                  try {
                     var9.getCustomHandler().take(var1, var10);
                  } catch (Exception var16) {
                     var16.printStackTrace();
                     return false;
                  }
               }

               for (ItemStack var14 : var9.getDroppingMaterials()) {
                  BukkitUtil.takeItems(var1, var14, var10);
               }
            }

            UpgradeTriggerHandler var17 = var5.getTriggerHandler();
            if (var8.isBroadcastingMessage()) {
               for (Player var19 : var3.getPlayersHandler().getPlayersInTeam(var2)) {
                  Message.of(var5.isTrap() ? Messages.UpgradeShop_Buy_Trap_Broadcast : Messages.UpgradeShop_Buy_Upgrade_Broadcast)
                     .withPlaceholder("player", BukkitUtil.getPlayerDisplayName(var1))
                     .withPlaceholder("upgrade", var17 != null ? var17.getName(var1) : "")
                     .withPlaceholder("lvl", var5.getLevel() - 1)
                     .withPlaceholder("newlvl", var5.getLevel())
                     .send(var19);
               }
            }

            if (var8.isBroadcastingSound()) {
               Sounds.UPGRADESHOP_BUYSUCCESS.play(var1);
            }

            if (var8.isDoingUpgrade()) {
               if (var5.isTrap()) {
                  var4.queueTrap(new QueuedTrap(var5, var1), false);
               } else {
                  var4.doUpgrade(var5, var1);
               }

               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static List<GUIItem> buildTrapQueueItems(Player var0, UpgradeState var1) {
      byte var2 = 3;
      int var3 = 1;
      ArrayList var4 = new ArrayList(3);

      for (QueuedTrap var6 : var1.getQueuedTraps()) {
         var4.add(buildTrapQueueItem(var6, var0, var3, var1));
         if (++var3 > 3) {
            break;
         }
      }

      while (var3 <= 3) {
         var4.add(buildTrapQueueItem(null, var0, var3, var1));
         var3++;
      }

      return var4;
   }

   public static void populateTrapQueueRow(ChestGUI var0, OpenEvent var1, int var2) {
      Player var3 = var1.getPlayer();
      UpgradeState var4 = var1.getUpgradeState();
      AddItemCondition var5 = AddItemCondition.within(3, 5, var2, var2);

      for (GUIItem var7 : buildTrapQueueItems(var3, var4)) {
         var0.addItem(var7, var5);
      }
   }

   private static GUIItem buildTrapQueueItem(@Nullable QueuedTrap var0, Player var1, int var2, UpgradeState var3) {
      UpgradeLevel var4 = var0 != null ? var0.getLevel() : null;
      boolean var5 = var0 != null;
      ItemBuilder var6;
      if (var5) {
         var6 = ItemBuilder.of(var4.getIcon());
      } else {
         var6 = ItemBuilder.of(ShopLayoutsPropertiesConfig.unqueuedTrapIcon).cloned();
      }

      var6.amount(var5 ? 1 : var2).hideAttributes();
      Messages var7 = var5 ? Messages.UpgradeShop_QueuedTrap_Icon : Messages.UpgradeShop_UnQueuedTrap_Icon;
      String var8 = Message.of(var7)
         .withPlaceholder("trap-name", var5 && var4.getTriggerHandler() != null ? var4.getTriggerHandler().getName(var1) : "")
         .withPlaceholder("queue-level", var2)
         .done(var1);
      if (var8 != null) {
         var6.friendlyDescription(var8, ChatColor.RED);
      }

      if (var0 != null && UpgradeShopConfig.trapRemovable) {
         if (!var1.getUniqueId().equals(var0.getBuyerUUID())) {
            return new GUIItem(var6.build(), Silent.INSTANCE);
         }

         var6.addEmptyLore();
         var6.addLore(Message.of(Messages.UpgradeShop_TrapRemove_Lore).done(var1));
         return new GUIItem(var6.build(), (var3x, var4x, var5x) -> {
            if (!var4x) {
               var3.removeTrap(var0, var1);
            }
         });
      } else {
         return new GUIItem(var6.build(), Silent.INSTANCE);
      }
   }

   private static List<UpgradeLevel> collectUpgradeLevels(UpgradeState var0, Arena var1) {
      ImplArena var2 = var1 != null ? var1.getApiArena() : null;
      List<UpgradeLevel> var3 = Registry.UPGRADE
         .getValues()
         .stream()
         .filter(var2x -> var2x.getRestriction() == null || var1 == null || var2x.getRestriction().check((de.marcely.bedwars.api.arena.Arena)var2))
         .map(var1x -> {
            UpgradeLevel var2x = var0.getNextUpgradeLevel(var1x);
            return var2x != null ? var2x : var1x.getMaxLevel();
         })
         .collect(Collectors.toCollection(ArrayList::new));
      if (var1 == null) {
         Iterator var4 = var3.iterator();

         while (var4.hasNext()) {
            UpgradeLevel var5 = (UpgradeLevel)var4.next();
            if (var5.getUpgrade().getRestriction() != null
               && var3.stream().anyMatch(var1x -> var5 != var1x && var5.getTriggerHandlerId().equals(var1x.getTriggerHandlerId()))) {
               var4.remove();
            }
         }
      }

      return var3;
   }
}
