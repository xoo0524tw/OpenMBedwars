package de.marcely.bedwars.arena.handler;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerIngamePostRespawnEvent;
import de.marcely.bedwars.api.event.player.PlayerIngameRespawnEvent;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.product.ShopProduct;
import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.game.upgrade.TeamEnchantment;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.Pair;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import lombok.Generated;
import org.apache.commons.lang.mutable.MutableLong;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.shop.ImplBuyGroup;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.gui.hud.ActionBarAnimation;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.shop.AbstractItemShopProduct;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.Spectator;

public final class ArenaRespawnHandler {
   private final Arena arena;

   public void startRespawnCountdown(final PlayerRecord var1, int var2) {
      Player var3 = var1.getPlayer();
      final Instant var4 = Instant.now().plusSeconds(var2 + 1);
      Spectator var5 = Service.spectatorsContainer.addSpectator(var3, this.arena, SpectateReason.DEATH, var4);
      if (var5 != null) {
         ActionBarAnimation var6 = var1.getActionBar();
         if (var6 != null && !ConfigValue.death_spectate_respawnmsg_astitle) {
            var6.setThrottled(false);
         }

         (new BukkitRunnable() {
            public final MutableLong lastDisplayedSeconds = new MutableLong(-1L);

            public void run() {
               if (ArenaRespawnHandler.this.tickRespawnCountdown(var1, var4, this.lastDisplayedSeconds)) {
                  this.cancel();
               }
            }
         }).runTaskTimer(MBedwars.instance, 0L, 10L);
      }
   }

   private boolean tickRespawnCountdown(PlayerRecord var1, Instant var2, MutableLong var3) {
      Player var4 = var1.getPlayer();
      Team var5 = var1.getTeam();
      if (this.arena.getPlayersHandler().contains(var4) && this.arena.getStatus() == ArenaStatus.RUNNING) {
         long var6 = Duration.between(Instant.now(), var2).getSeconds();
         if (var6 <= 0L) {
            this.arena.updateAllActionBars();
            if (ConfigValue.death_spectate_respawnmsg_astitle) {
               BukkitUtil.sendTitle(var4, "", "");
            }

            PlayerIngameRespawnEvent var10 = this.callRespawnEvent(var4, var5);
            this.arena.teleport(var4, var10.getSpawnLocation(), () -> {
               Service.spectatorsContainer.kickSpectator(var4, KickSpectatorReason.DEATH_RESPAWN);
               this.completeRespawn(var10, var5);
            });
            return true;
         } else {
            if (var3.longValue() != var6) {
               String var8 = Message.of(Messages.Death_Spectate_RespawnIn_BigTitle).withPlaceholder("time", "" + var6).done(var4);
               String var9 = Message.of(Messages.Death_Spectate_RespawnIn_SmallTitle).withPlaceholder("time", "" + var6).done(var4);
               if (ConfigValue.death_spectate_respawnmsg_astitle) {
                  BukkitUtil.sendTitle(var4, var8, var9, 0, 100, 10);
               } else if (var1.getActionBar() != null) {
                  var1.getActionBar().setMessage(var9);
               }

               var3.setValue(var6);
            }

            return false;
         }
      } else {
         return true;
      }
   }

   public PlayerIngameRespawnEvent callRespawnEvent(Player var1, Team var2) {
      PlayerIngameRespawnEvent var3 = new PlayerIngameRespawnEvent(var1, this.arena.getApiArena(), true, true, BukkitUtil.findSafeLocation(this.arena.getTeamsHandler().getSpawnLocation(var2).toLocation(this.arena.getGameWorld())));
      Bukkit.getPluginManager().callEvent(var3);
      return var3;
   }

   public void completeRespawn(PlayerIngameRespawnEvent var1, Team var2) {
      Player var3 = var1.getPlayer();
      if (this.arena.getStatus() == ArenaStatus.RUNNING && this.arena.getPlayersHandler().contains(var3)) {
         Service.weakMetadataStore.set(var3, Key.LAST_RESPAWN_TIME, Instant.now());
         BukkitUtil.resetPlayer(var3);
         Service.locatorBarHandler.hideForPlayer(var3);
         this.arena.displayScoreboard(var3);
         PlayerRecord var4 = this.arena.getPlayersHandler().getRecord(var3);
         Map var5 = var4.getBuyGroupLevels();
         Set var6 = var4.getOneTimePurchaseBoughtItems();
         if (var5 != null) {
            Iterator var7 = var5.entrySet().iterator();

            while (var7.hasNext()) {
               Entry var8 = (Entry)var7.next();
               ImplBuyGroup var9 = (ImplBuyGroup)var8.getKey();
               boolean var10 = false;

               for (int var11 = (Integer)var8.getValue(); var11 >= var9.getLowestLevel(); var11--) {
                  List<ImplShopItem> var12 = (List<ImplShopItem>)var9.levels.get(var11);
                  if (var12 != null && !var12.isEmpty()) {
                     for (ImplShopItem var14 : var12) {
                        if (var14.isKeptOnDeath()) {
                           var10 = true;
                        } else {
                           var6.remove(var14);
                        }
                     }

                     if (var10) {
                        break;
                     }
                  }
               }

               if (!var10) {
                  var7.remove();
               }
            }
         }

         if (var1.isGivingItems()) {
            this.giveStartOrRespawnItems(var3, var2, false);
         }

         for (PotionEffect var16 : this.arena.getTeamsHandler().getGlobalPotionEffects(var2)) {
            var3.addPotionEffect(var16);
         }

         if (var1.isGivingEffects()) {
            ConfigValue.giveeffects_on_respawn.forEach(var1x -> var3.addPotionEffect(var1x, true));
         }

         Bukkit.getPluginManager().callEvent(new PlayerIngamePostRespawnEvent(var3, this.arena.getApiArena()));
      }
   }

   public void giveStartOrRespawnItems(Player var1, Team var2, boolean var3) {
      List<Either<Pair<ItemStack, Boolean>, ShopProduct>> var4 = this.collectStartOrRespawnItems(var1, var2, var3, true);
      if (!var4.isEmpty()) {
         for (Either<Pair<ItemStack, Boolean>, ShopProduct> var6 : var4) {
            if (var6.hasLeft()) {
               Pair var7 = (Pair)var6.left();
               if ((Boolean)var7.getValue()) {
                  if (!BukkitUtil.equipArmor(var1, this.formatItemStack((ItemStack)var7.getKey(), var1, var2))) {
                     Console.warn("'" + ((ItemStack)var7.getKey()).getType() + "' isn't a valid armor (Config: giveitems-on-respawn-armor)");
                  }
               } else {
                  BukkitUtil.giveItem(var1, (ItemStack)var7.getKey());
               }
            } else {
               ((ShopProduct)var6.right()).give(var1, var2, this.arena.getApiArena(), 1);
            }
         }
      }
   }

   public List<Either<Pair<ItemStack, Boolean>, ShopProduct>> collectStartOrRespawnItems(Player var1, Team var2, boolean var3, boolean var4) {
      ArrayList<Either<Pair<ItemStack, Boolean>, ShopProduct>> var5 = new ArrayList<>();
      PlayerRecord var6 = this.arena.getPlayersHandler().getRecord(var1);
      if (ConfigValue.giveitems_on_enabled) {
         List<ItemStack> var7 = var3 ? ConfigValue.giveitems_on_roundstart : ConfigValue.giveitems_on_respawn;
         List<ItemStack> var8 = var3 ? ConfigValue.giveitems_on_roundstart_armor : ConfigValue.giveitems_on_respawn_armor;

         for (ItemStack var10 : var7) {
            var5.add(Either.left(new Pair<>(this.formatItemStack(var10, var1, var2), false)));
         }

         for (ItemStack var21 : var8) {
            var5.add(Either.left(new Pair<>(this.formatItemStack(var21, var1, var2), true)));
         }
      }

      if (!var4) {
         return var5;
      }

      Set<ImplShopItem> var15 = var6.getOneTimePurchaseBoughtItems();
      if (var15 != null) {
         for (ImplShopItem var19 : var15) {
            if (var19.isKeptOnDeath()) {
               for (ShopProduct var11 : var19.getProducts()) {
                  var5.add(Either.right(var11));
               }
            }
         }
      }

      if (var3) {
         for (ImplBuyGroup var20 : Registry.BUY_GROUP.getValues()) {
            List<ImplShopItem> var23 = (List<ImplShopItem>)var20.levels.get(0);
            if (var23 != null) {
               for (ImplShopItem var12 : var23) {
                  if (!var12.isKeptOnDeath()) {
                     for (ShopProduct var14 : var12.getProducts()) {
                        var5.add(Either.right(var14));
                     }
                  }
               }
            }
         }
      }

      return var5;
   }

   public ItemStack formatItemStack(ItemStack var1, Player var2, Team var3) {
      ItemBuilder var4 = ItemBuilder.of(var1).cloned();
      if (ConfigValue.dye_block) {
         var4.dye(var3);
      }

      Collection<TeamEnchantment> var5 = this.arena.getTeamsHandler().getEnchantmentsForItem(var3, var1);
      if (var5 != null) {
         for (TeamEnchantment var7 : var5) {
            var4.addEnchant(var7.getEnchantment(), var7.getLevel(), true);
         }

         AbstractItemShopProduct.writeUpgradeEnchantsNbt(var4.getInternalMeta(), var5);
      }

      return var4.build();
   }

   @Generated
   public ArenaRespawnHandler(Arena var1) {
      this.arena = var1;
   }
}
