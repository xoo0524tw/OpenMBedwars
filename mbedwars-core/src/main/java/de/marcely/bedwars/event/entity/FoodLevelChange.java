package de.marcely.bedwars.event.entity;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class FoodLevelChange implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onFoodLevelChange(FoodLevelChangeEvent var1) {
      if (var1.getEntity().getType() == EntityType.PLAYER) {
         Player var2 = (Player)var1.getEntity();
         Arena var3 = Service.arenasContainer.getArenaByPlayer(var2);
         if (var3 != null) {
            if (var3.getStatus().isLobby() || !ConfigValue.hunger) {
               var1.setCancelled(true);
            }
         } else if (Service.spectatorsContainer.isSpectating(var2)) {
            var1.setCancelled(true);
         }
      }
   }
}
