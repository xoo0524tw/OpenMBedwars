package de.marcely.bedwars.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;

public final class PlayerDropItem implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onPlayerDropItem(PlayerDropItemEvent var1) {
      Player var2 = var1.getPlayer();
      Arena var3 = Service.arenasContainer.getArenaByPlayer(var2);
      if (var3 != null && var3.getStatus().isLobby() || Service.spectatorsContainer.isSpectating(var2)) {
         var1.setCancelled(true);
      }
   }
}
