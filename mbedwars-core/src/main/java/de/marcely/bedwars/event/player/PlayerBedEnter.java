package de.marcely.bedwars.event.player;

import de.marcely.bedwars.api.arena.ArenaStatus;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class PlayerBedEnter implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onPlayerBedEnter(PlayerBedEnterEvent var1) {
      Arena var2 = Service.arenasContainer.getArenaByPlayer(var1.getPlayer());
      if (var2 != null && (var2.getStatus() != ArenaStatus.RUNNING || !ConfigValue.interacting_physical)) {
         var1.setCancelled(true);
      }
   }
}
