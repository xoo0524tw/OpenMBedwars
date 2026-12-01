package de.marcely.bedwars.event.player;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.event.player.PlayerPickupDropEvent;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPickupArrowEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.arena.spawner.Spawner;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.nms.legacy.R3_8;
import de.marcely.bedwars.shop.AbstractItemShopProduct;
import de.marcely.bedwars.shop.AbstractShopProduct;

public final class PlayerPickupItem implements Listener {
   @EventHandler(priority = EventPriority.HIGH)
   public void onPlayerPickupItem(PlayerPickupItemEvent var1) {
      Player var2 = var1.getPlayer();
      Item var3 = var1.getItem();
      ItemStack var4 = var3.getItemStack();
      if (Service.spectatorsContainer.isSpectating(var2)) {
         var1.setCancelled(true);
      } else if (Service.teleportationProcessor.isTeleportingToHub(var2)) {
         var1.setCancelled(true);
      } else {
         Arena var5 = Service.arenasContainer.getArenaByPlayer(var2);
         DropType var6 = null;
         if (var5 != null) {
            if (var5.getStatus().isLobby()) {
               var1.setCancelled(true);
            } else if (var5.getStatus() == ArenaStatus.RUNNING) {
               var6 = DropType.findByItemStack(var4);
               if (var6 == null) {
                  ItemMeta var7 = var4.getItemMeta();
                  if (!var7.hasDisplayName()) {
                     AbstractItemShopProduct var8 = AbstractItemShopProduct.fromItemMeta(var7);
                     if (var8 == null) {
                        Optional var9 = Registry.SHOP_PRODUCTS_BY_MATERIAL.get(var4.getType());
                        if (var9.isPresent()) {
                           for (AbstractShopProduct var11 : (Collection<AbstractShopProduct>)var9.get()) {
                              if (var11 instanceof AbstractItemShopProduct) {
                                 var8 = (AbstractItemShopProduct)var11;
                                 break;
                              }
                           }
                        }
                     }

                     if (var8 != null) {
                        boolean var14 = var4.getType() == Material.ARROW;
                        var4 = var8.applyPickupFormatting(var4, var2, var5.getPlayersHandler().getTeam(var2));
                        if (Version.getInfo().getMajorVersion() >= (var14 ? 12 : 16)) {
                           var3.setItemStack(var4);
                        } else if (var14) {
                           handleLegacyArrowPickup(var1);
                        }
                     }
                  }
               }
            }
         }

         if (!var1.isCancelled()) {
            ItemMeta var12 = var4.getItemMeta();
            Integer var13 = Spawner.getDropMagicTag(var12);
            boolean var15 = var13 != null;
            if (var15) {
               Spawner.clearDropMagicTag(var12);
               var4.setItemMeta(var12);
               if (var6 != null) {
                  PlayerPickupDropEvent var16 = new PlayerPickupDropEvent(var2, var5.getApiArena(), var6, var3, true);
                  Bukkit.getPluginManager().callEvent(var16);
                  if (var16.isCancelled()) {
                     var1.setCancelled(true);
                     Spawner.setDropMagicTag(var12, var13);
                     var4.setItemMeta(var12);
                  }
               }
            } else if (var6 != null) {
               PlayerPickupDropEvent var17 = new PlayerPickupDropEvent(var2, var5.getApiArena(), var6, var3, false);
               Bukkit.getPluginManager().callEvent(var17);
               var1.setCancelled(var17.isCancelled());
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onPlayerPickupItemShare(PlayerPickupItemEvent var1) {
      if (ConfigValue.smart_item_sharing_enabled) {
         Item var2 = var1.getItem();
         Arena var3 = Service.arenasContainer.getArenaByPlayer(var1.getPlayer());
         if (var3 != null && var3.getStatus() == ArenaStatus.RUNNING) {
            DropType var4 = DropType.findByItemStack(var2.getItemStack());
            if (var4 != null) {
               List<Entity> var5 = var2.getNearbyEntities(1.0, 1.0, 1.0).stream().filter(var0 -> var0.getType() == EntityType.PLAYER).collect(Collectors.toList());
               if (var5.size() >= 2) {
                  Collections.shuffle(var5);
                  var1.setCancelled(true);

                  for (Entity var7 : var5) {
                     Player var8 = (Player)var7;
                     Arena var9 = Service.arenasContainer.getArenaByPlayer(var8);
                     if (var9 != null && var9 == var3) {
                        HashMap var10 = var8.getInventory().addItem(new ItemStack[]{var2.getItemStack()});
                        int var11 = var2.getItemStack().getAmount() - (!var10.isEmpty() ? ((ItemStack)var10.get(0)).getAmount() : 0);
                        if (var11 >= 1) {
                           Version.getHandler().playPickupAnimation(var8, var2, var11);
                           if (var10.isEmpty()) {
                              var2.remove();
                              break;
                           }
                        }

                        var2.setItemStack((ItemStack)var10.get(0));
                     }
                  }
               }
            }
         }
      }
   }

   private static void handleLegacyArrowPickup(PlayerPickupItemEvent var0) {
      Arrow var1;
      if (Version.getInfo().getMajorVersion() == 8) {
         var1 = ((R3_8)Version.getHandler()).getPickedUpArrow(var0);
      } else {
         if (!(var0 instanceof PlayerPickupArrowEvent)) {
            return;
         }

         var1 = (Arrow)((PlayerPickupArrowEvent)var0).getArrow();
      }

      if (var1 != null) {
         Version.getHandler().setArrowPickupable(var1, false);
         Bukkit.getScheduler().runTask(MBedwars.instance, () -> {
            Version.getHandler().setArrowPickupable(var1, true);
            if (!var0.isCancelled()) {
               ItemStack var2 = var0.getItem().getItemStack();
               int var3 = BukkitUtil.giveItem(var0.getPlayer(), var2, false);
               if (var3 != var2.getAmount()) {
                  var1.getWorld().playSound(var1.getLocation(), BukkitUtil.parseSound("random.pop"), 0.2F, ThreadLocalRandom.current().nextFloat() * 2.8F);
                  Version.getHandler().playPickupAnimation(var0.getPlayer(), var1, 1);
                  var1.remove();
               }
            }
         });
      }
   }
}
