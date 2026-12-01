package de.marcely.bedwars.event.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class EntitySpawn implements Listener {
   public static final Map<Block, AtomicInteger> SUPPRESSED_ITEM_SPAWNS = new HashMap<>();

   @EventHandler(priority = EventPriority.HIGH)
   public void onEntitySpawn(EntitySpawnEvent var1) {
      if (var1.getEntityType() == EntityType.DROPPED_ITEM) {
         Location var4 = var1.getLocation();
         AtomicInteger var3 = SUPPRESSED_ITEM_SPAWNS.get(var4.getBlock());
         if (var3 != null) {
            var3.incrementAndGet();
            var1.setCancelled(true);
         }
      } else {
         if (var1 instanceof CreatureSpawnEvent) {
            if (ConfigValue.natural_mob_spawning_enabled) {
               return;
            }

            if (ConfigValue.natural_mob_spawning_reasons_whitelist.contains(((CreatureSpawnEvent)var1).getSpawnReason().name())) {
               return;
            }

            Arena var2 = Service.arenasContainer.getArenaAt(var1.getLocation());
            if (var2 != null) {
               var1.setCancelled(true);
            }
         }
      }
   }
}
