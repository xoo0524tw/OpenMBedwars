package de.marcely.bedwars.event.player;

import de.marcely.bedwars.api.arena.ArenaStatus;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;

public final class PlayerBucketEmpty implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onPlayerBucketEmpty(PlayerBucketEmptyEvent var1) {
      Player var2 = var1.getPlayer();
      Arena var3 = Service.arenasContainer.getArenaByPlayer(var2);
      Location var4 = var1.getBlockClicked().getRelative(var1.getBlockFace()).getLocation();
      if (var3 != null && var3.getStatus() == ArenaStatus.RUNNING && (!var3.isInside(var4) || var3.isInNonBuildableRadius(var4, true))) {
         var1.setCancelled(true);
      }
   }
}
