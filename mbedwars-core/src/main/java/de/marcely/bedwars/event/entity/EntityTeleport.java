package de.marcely.bedwars.event.entity;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTeleportEvent;
import de.marcely.bedwars.core.Service;

public final class EntityTeleport implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onEntityTeleport(EntityTeleportEvent var1) {
      if (var1.getEntityType() == EntityType.WOLF) {
         Wolf var2 = (Wolf)var1.getEntity();
         if (var2.getOwner() != null && var2.getOwner() instanceof Player) {
            if (Service.arenasContainer.getArenaAt(var1.getFrom()) != Service.arenasContainer.getArenaAt(var1.getTo())) {
               var1.setCancelled(true);
            }
         }
      }
   }
}
