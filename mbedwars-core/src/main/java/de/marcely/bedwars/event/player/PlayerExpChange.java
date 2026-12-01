package de.marcely.bedwars.event.player;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerExpChangeEvent;
import de.marcely.bedwars.core.Service;

public final class PlayerExpChange implements Listener {
   @EventHandler
   public void onPlayerExpChange(PlayerExpChangeEvent var1) {
      if (Service.spectatorsContainer.isSpectating(var1.getPlayer())) {
         var1.setAmount(0);
      }
   }
}
