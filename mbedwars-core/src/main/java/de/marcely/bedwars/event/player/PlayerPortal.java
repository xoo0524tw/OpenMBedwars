package de.marcely.bedwars.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import de.marcely.bedwars.core.Service;

public final class PlayerPortal implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onPlayerPortal(PlayerPortalEvent var1) {
      Player var2 = var1.getPlayer();
      if (Service.arenasContainer.isPlaying(var2) || Service.spectatorsContainer.isSpectating(var2)) {
         var1.setCancelled(true);
      }
   }
}
