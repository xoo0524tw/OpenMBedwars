package de.marcely.bedwars.event.entity;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Marker;
import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.tools.location.IntXYZ;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;

public final class EntityChangeBlock implements Listener {
   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onEntityChangeBlock(EntityChangeBlockEvent var1) {
      if (var1.getEntityType() == EntityType.FALLING_BLOCK && GameAPI.get().isPlayerBlockMarkingSupported()) {
         Location var2 = var1.getBlock().getLocation();
         Arena var3 = Service.arenasContainer.getArenaAt(var2);
         if (var3 != null && var3.getStatus() == ArenaStatus.RUNNING) {
            IntXYZ var4 = new IntXYZ(var2);
            if (var1.getTo() == Material.AIR) {
               if (var3.unmarkPlayerPlacedBlock(var4)) {
                  markPlayerPlaced(var1.getEntity());
               }
            } else {
               if (isPlayerPlaced(var1.getEntity())) {
                  byte var5 = 0;
                  if (!var3.isInside(var4)) {
                     var5 = 1;
                  } else if (var3.isInNonBuildableRadius(var2, true)) {
                     var5 = 2;
                  }

                  if (var5 == 0) {
                     var3.markPlayerPlacedBlock(var4);
                  } else {
                     byte var6 = var5;
                     Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
                        if (var6 == 2) {
                           var1.getBlock().breakNaturally();
                        } else {
                           var1.getBlock().setType(Material.AIR, false);
                        }
                     }, 1L);
                  }
               }
            }
         }
      }
   }

   private static void markPlayerPlaced(Entity var0) {
      Service.weakMetadataStore.addMarker(var0, Marker.PLAYER_PLACED);
   }

   private static boolean isPlayerPlaced(Entity var0) {
      return Service.weakMetadataStore.hasMarker(var0, Marker.PLAYER_PLACED);
   }
}
