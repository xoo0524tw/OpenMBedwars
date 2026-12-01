package de.marcely.bedwars.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class PlayerToggleFlight implements Listener {
   @EventHandler
   public void onPlayerToggleFlight(PlayerToggleFlightEvent var1) {
      if (ConfigValue.anticheat_enabled) {
         Player var2 = var1.getPlayer();
         boolean var3 = Service.arenasContainer.isPlaying(var2);
         boolean var4 = ConfigValue.spectating && Service.spectatorsContainer.isSpectating(var2);
         if (var3 && !var4) {
            var1.getPlayer().setAllowFlight(false);
         }
      }
   }
}
