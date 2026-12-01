package de.marcely.bedwars.event.player;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;

public final class PlayerSwapHandItems implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onPlayerSwapHandItems(PlayerSwapHandItemsEvent var1) {
      Arena var2 = Service.arenasContainer.getArenaByPlayer(var1.getPlayer());
      if (var2 != null && var2.getStatus().isLobby()) {
         var1.setCancelled(true);
      }
   }
}
