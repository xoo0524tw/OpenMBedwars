package de.marcely.bedwars.shop;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerBuyInShopEvent;
import de.marcely.bedwars.api.event.player.PlayerOpenShopEvent;
import de.marcely.bedwars.api.event.player.PlayerBuyInShopEvent.DefaultProblem;
import de.marcely.bedwars.api.event.player.PlayerBuyInShopEvent.Problem;
import de.marcely.bedwars.api.game.shop.ShopOpenCause;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayout;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicReference;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.api.impl.shop.ImplBuyGroup;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;
import de.marcely.bedwars.api.impl.shop.ImplShopOpenEvent;
import de.marcely.bedwars.api.impl.shop.ImplShopPage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.game.AchievementsConfig;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.shop.ShopConfig;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;

public final class Shop {
   public static void open(Player var0, @Nullable Arena var1, ShopOpenCause var2) {
      open(var0, var1, null, var2);
   }

   public static void open(Player var0, ShopOpenCause var1) {
      open(var0, Service.arenasContainer.getArenaByPlayer(var0), null, var1);
   }

   public static void open(Player var0, @Nullable Arena var1, @Nullable ImplShopPage var2, ShopOpenCause var3) {
      ShopLayout var4 = ShopConfig.getLayoutForPlayer(var0);
      if (var4 == null) {
         var0.sendMessage(
            ChatColor.DARK_RED
               + "Please report this to an admin: "
               + ChatColor.RED
               + "\""
               + ShopConfig.layoutName
               + "\" is not a valid shop layout. Rename it in shop.yml"
         );
      } else {
         open(var0, var1, var2, var4, var3);
      }
   }

   public static void open(Player var0, ShopLayout var1, @Nullable ImplShopPage var2, ShopOpenCause var3) {
      if (var1 == null) {
         var0.sendMessage(
            ChatColor.DARK_RED
               + "Please report this to an admin: "
               + ChatColor.RED
               + "\""
               + ShopConfig.layoutName
               + "\" is not a valid shop layout. Rename it in shop.yml"
         );
      } else {
         open(var0, Service.arenasContainer.getArenaByPlayer(var0), var2, var1, var3);
      }
   }

   public static void open(Player var0, @Nullable ImplShopPage var1, ShopOpenCause var2) {
      ShopLayout var3 = ShopConfig.getLayoutForPlayer(var0);
      if (var3 == null) {
         var0.sendMessage(
            ChatColor.DARK_RED
               + "Please report this to an admin: "
               + ChatColor.RED
               + "\""
               + ShopConfig.layoutName
               + "\" is not a valid shop layout. Rename it in shop.yml"
         );
      } else {
         open(var0, Service.arenasContainer.getArenaByPlayer(var0), var1, var3, var2);
      }
   }

   public static void open(Player var0, ShopLayout var1, ShopOpenCause var2) {
      open(var0, Service.arenasContainer.getArenaByPlayer(var0), null, var1, var2);
   }

   public static void open(Player var0, @Nullable Arena var1, @Nullable ImplShopPage var2, ShopLayout var3, ShopOpenCause var4) {
      open(var0, var1, var2, var3, var4, null, null);
   }

   public static void open(
      Player var0,
      @Nullable Arena var1,
      @Nullable ImplShopPage var2,
      ShopLayout var3,
      ShopOpenCause var4,
      @Nullable Object var5,
      @Nullable ImplShopOpenEvent var6
   ) {
      ImplShopPage var7 = var2 != null ? var2.cloneImpl() : null;
      PlayerOpenShopEvent var8 = new PlayerOpenShopEvent(var0, var1 != null ? var1.getApiArena() : null, var3, var4, var7, var5);
      Bukkit.getPluginManager().callEvent(var8);
      if (!var8.isCancelled()) {
         var3 = var8.getLayout();
         var5 = var8.getLayoutData();
         boolean var15 = BukkitUtil.hasOpenCustomInventory(var0);
         ShopLayout var9 = var3;
         Object var10 = var5;
         Team var11 = var1 != null ? var1.getPlayersHandler().getTeam(var0) : null;
         AtomicReference<ChestGUI> var12 = new AtomicReference<>();
         Service.playerPropertiesStorage.getOrLoad(var0, var10x -> Service.asyncSpontaneousProcessor.supplyAsync(() -> {
            List<ShopPage> var9xx = ShopRenderer.preparePages(var1, var0, var11, var7);
            return ShopRenderer.renderShop(var9, var7, var10, var0, var1, var10x, var9xx, var4, var12::get);
         }, var6xx -> {
            if (var6xx != null && (var1 == null || var1.getPlayersHandler().contains(var0))) {
               if (!var15 || BukkitUtil.hasOpenCustomInventory(var0)) {
                  Bukkit.getPluginManager().callEvent(var6xx);
                  if (var6xx.getGUI() != null) {
                     if (var6xx.getGUI() instanceof ChestGUI) {
                        ChestGUI var7xx = (ChestGUI)var6xx.getGUI();
                        var12.set(var7xx);
                        if (var6 != null) {
                           GUI var8xx = (GUI)Service.weakMetadataStore.get(var0, Key.OPEN_GUI);
                           if (var8xx instanceof ChestGUI) {
                              ChestGUI var9xx = (ChestGUI)var8xx;
                              boolean var10xx = !var9xx.getTitle().equals(var7xx.getTitle()) || var9xx.getSize() != var7xx.getSize();
                              if (!var10xx) {
                                 var12.set(var9xx);
                                 Service.asyncSpontaneousProcessor.execute(() -> {
                                    var9xx.mergeFrom(var7xx, true);
                                    Version.getHandler().refreshPlayer(var0);
                                 });
                                 return;
                              }
                           }
                        }
                     }

                     if (var4.isInitial()) {
                        Sounds.VILLAGERSHOP_OPEN.play(var0);
                     } else {
                        Sounds.VILLAGERSHOP_CLICK_PAGE.play(var0);
                     }

                     var6xx.getGUI().open(var0);
                  }
               }
            }
         }));
      }
   }

   public static PlayerBuyInShopEvent buyItem(
      @Nullable Arena var0,
      Player var1,
      ImplShopItem var2,
      boolean var3,
      @Nullable Integer var4,
      ShopOpenCause var5,
      boolean var6,
      @Nullable ItemStack[] var7,
      @Nullable ShopPage var8,
      @Nullable ShopLayout var9,
      @Nullable Object var10,
      @Nullable ImplShopOpenEvent var11
   ) {
      ImplShopItem var12 = (ImplShopItem)var2.getOriginal();
      int var13 = Math.min(var12.calcPurchasableQuantity(var1, var7), var3 ? var12.getCapsMultiply() : 1);
      PlayerBuyInShopEvent var14 = new PlayerBuyInShopEvent(
         var1, var0 != null ? var0.getApiArena() : null, var12, var2.isClone() ? var2 : null, var5, var3, var4, var13, findBuyProblems(var0, var1, var12, var13), true, true
      );
      Bukkit.getPluginManager().callEvent(var14);
      var13 = var14.getMultiplier();
      if (!var14.getProblems().isEmpty()) {
         try {
            ((Problem)var14.getProblems().get(0)).handleNotification(var14);
         } catch (Throwable var21) {
            var21.printStackTrace();
         }

         return var14;
      } else {
         PlayerRecord var15 = var0 != null ? var0.getPlayersHandler().getRecord(var1) : null;
         if (var15 != null && var15.getTeam() == null) {
            var15 = null;
         }

         ImplBuyGroup var16 = var12.getBuyGroupImpl();
         int var17 = var12.getBuyGroupLevel();
         Sounds.VILLAGERSHOP_BUYSUCCESS.play(var1);
         if (var15 != null && (var12.isOneTimePurchase() || var12.isKeptOnDeath())) {
            Set var18 = var15.getOneTimePurchaseBoughtItems();
            if (var18.add(var12) && var16 != null) {
               for (Entry var20 : var16.levels.entrySet()) {
                  if ((Integer)var20.getKey() < var17) {
                     ((List)var20.getValue()).forEach(var18::remove);
                  }
               }
            }
         }

         if (var16 != null && var15 != null) {
            var15.setBuyGroupLevel(var16, var17);
         }

         if (var6 && var13 >= 1) {
            if (var14.isTakingPayments()) {
               int var23 = 0;

               for (AbstractShopPrice var27 : var12.prices) {
                  var27.take(var1, var13, var7);
                  var23 += var27.getAmount(var1) * var13;
               }

               if (var15 != null) {
                  var15.setShopResourcesSpentAmount(var15.getShopResourcesSpentAmount() + var23);
                  if (var15.getShopResourcesSpentAmount() >= 200) {
                     Service.playerAchievementsStorage.getOrLoad(var1, var0x -> var0x.earn(DefaultPlayerAchievement.SPEND_200_RESOURCES));
                  }
               }
            }

            if (var14.isGivingProducts()) {
               Team var24 = var0 != null ? var0.getPlayersHandler().getTeam(var1) : null;

               for (AbstractShopProduct var28 : var12.products) {
                  var28.give(var1, var24, var0 != null ? var0.getApiArena() : null, var13, var4);
               }
            }
         }

         if (var0 != null && AchievementsConfig.bestBowShopItem != null && AchievementsConfig.bestBowShopItem == var12) {
            Service.playerAchievementsStorage.getOrLoadSync(var1, var0x -> var0x.earn(DefaultPlayerAchievement.OP_BOW));
         }

         if (var9 != null && var1.getOpenInventory().getType() != InventoryType.MERCHANT) {
            open(var1, var0, (ImplShopPage)var8, var9, ShopOpenCause.REFRESH, var10, var11);
         }

         return var14;
      }
   }

   private static List<Problem> findBuyProblems(@Nullable Arena var0, Player var1, ImplShopItem var2, int var3) {
      PlayerRecord var4 = var0 != null ? var0.getPlayersHandler().getRecord(var1) : null;
      if (var4 != null && var4.getTeam() == null) {
         var4 = null;
      }

      ArrayList var5 = new ArrayList(4);
      if (ConfigValue.block_purchases_outside_running_arenas && var0 == null) {
         var5.add(DefaultProblem.NOT_IN_RUNNING_ARENA.get());
      }

      if (!var2.hasBuyPermission(var1)) {
         var5.add(DefaultProblem.INSUFFICIENT_PERMISSIONS.get());
      }

      if (var2.isOneTimePurchase() && var4 != null && var4.getOneTimePurchaseBoughtItems() != null) {
         for (ImplShopItem var7 : var4.getOneTimePurchaseBoughtItems()) {
            if (var7.getOriginal() == var2.getOriginal()) {
               var5.add(DefaultProblem.ONETIMEPURCHASE.get());
               break;
            }
         }
      }

      if (var2.getBuyGroupImpl() != null && var4 != null) {
         int var8 = var4.getBuyGroupLevelOrDefault(var2.getBuyGroupImpl(), var2.getBuyGroupImpl().getLowestLevel() - 1);
         if (var2.getBuyGroupLevel() <= var8) {
            var5.add(DefaultProblem.BUYGROUP.get());
         }
      }

      if (ConfigValue.block_purchases_when_inventory_full && !hasInventorySpace(var0, var1, var2.products, var3)) {
         var5.add(DefaultProblem.NO_INVENTORY_SPACE.get());
      }

      if (var3 == 0) {
         var5.add(DefaultProblem.NOT_ENOUGH_ITEMS.get());
      }

      return var5;
   }

   private static boolean hasInventorySpace(@Nullable Arena var0, Player var1, List<AbstractShopProduct> var2, int var3) {
      return var2.isEmpty()
         ? true
         : BukkitUtil.hasSpaceForItems(
            var1,
            var2.stream()
               .filter(var0x -> !var0x.isAutoWear())
               .map(var3x -> var3x.getGivingItems(var1, var0 != null ? var0.getPlayersHandler().getTeam(var1) : null, var0 != null ? var0.getApiArena() : null, var3))
               .flatMap(Arrays::stream)
               .iterator()
         );
   }
}
