package de.marcely.bedwars.event.player;

import com.destroystokyo.paper.event.player.PlayerStartSpectatingEntityEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.nms.handler.VersionHandler13;

public final class PlayerStartSpectatingEntity implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onPlayerStartSpectatingEntity(PlayerStartSpectatingEntityEvent var1) {
      if (!ConfigValue.spectator_permit_other_player_view) {
         Player var2 = var1.getPlayer();
         if (Service.spectatorsContainer.isSpectating(var2)) {
            var1.setCancelled(true);
            if (Version.getInfo().isOlderThan(Version.R3_20)) {
               ((VersionHandler13)Version.getHandler()).resetSpectatorTarget(var2);
            }
         }
      }
   }
}
