package de.marcely.bedwars.event.entity;

import de.marcely.bedwars.config.ConfigTypes.VoidKillMode;
import de.marcely.bedwars.api.arena.ArenaStatus;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.shop.AbstractItemShopProduct;

public final class EntityDamage implements Listener {
   @EventHandler
   public void onEntityDamage(EntityDamageEvent var1) {
      if (!var1.isCancelled() || !ConfigValue.respect_event_cancellations) {
         Entity var2 = var1.getEntity();
         if (var2.getType() == EntityType.PLAYER) {
            Player var3 = (Player)var2;
            if (Service.spectatorsContainer.isSpectating(var3)) {
               var1.setCancelled(true);
               return;
            }

            if (Service.teleportationProcessor.isTeleportingToHub(var3)) {
               var1.setCancelled(true);
               return;
            }

            Arena var4 = Service.arenasContainer.getArenaByPlayer(var3);
            if (var4 == null) {
               return;
            }

            if (var4.getStatus() == ArenaStatus.RUNNING) {
               if (var1.getCause() == DamageCause.FALL) {
                  var1.setDamage(var1.getDamage() * ConfigValue.fall_damage_multiplier);
                  if (ConfigValue.rescueplatform_nodamage
                     && ConfigValue.rescueplatform_material.matches(var3.getLocation().getBlock().getRelative(BlockFace.DOWN))) {
                     var1.setCancelled(true);
                     return;
                  }
               }

               if (ConfigValue.diein_boundary_method == VoidKillMode.VOID && var1.getCause() == DamageCause.VOID) {
                  var1.setCancelled(true);
                  var3.setLastDamageCause(Version.getHandler().createEntityDamageEvent(var3, DamageCause.VOID, 4.0));
                  var3.setHealth(0.0);
                  return;
               }
            } else {
               var1.setCancelled(true);
            }
         } else if (var1.getCause() == DamageCause.ENTITY_EXPLOSION || var1.getCause() == DamageCause.BLOCK_EXPLOSION) {
            Arena var5 = Service.arenasContainer.getArenaAt(var2.getLocation());
            if (var5 != null && ConfigValue.explosion_entities_blacklist.contains(var2.getType())) {
               var1.setCancelled(true);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void onEntityDamagePost(EntityDamageEvent var1) {
      if (!var1.isCancelled() || !ConfigValue.respect_event_cancellations) {
         if (var1.getEntityType() == EntityType.PLAYER) {
            Player var2 = (Player)var1.getEntity();
            Arena var3 = Service.arenasContainer.getArenaByPlayer(var2);
            if (var3 != null) {
               ItemStack[] var4 = var2.getInventory().getArmorContents();
               boolean[] var5 = new boolean[var4.length];
               int var6 = 0;

               for (int var7 = 0; var7 < var4.length; var7++) {
                  if (var4[var7] != null && var4[var7].getType() != Material.AIR) {
                     AbstractItemShopProduct var8 = AbstractItemShopProduct.fromItemMeta(var4[var7].getItemMeta());
                     if (var8 != null && var8.isUnbreakable()) {
                        var5[var7] = true;
                        var6++;
                     }
                  }
               }

               if (var6 >= 1) {
                  ItemStack[] var9 = var2.getInventory().getArmorContents();
                  Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
                     for (int var4x = 0; var4x < var9.length; var4x++) {
                        if (var5[var4x]) {
                           AbstractItemShopProduct var5x = AbstractItemShopProduct.fromItemMeta(var4[var4x].getItemMeta());
                           if (var5x != null && var5x.isUnbreakable()) {
                              ItemStack var6x = var9[var4x];
                              var6x.setDurability((short)-1);
                           }
                        }
                     }

                     var2.getInventory().setArmorContents(var9);
                  }, 1L);
               }
            }
         }
      }
   }
}
