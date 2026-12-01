package de.marcely.bedwars.event.player;

import de.marcely.bedwars.api.arena.ArenaStatus;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class PlayerGameModeChange implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onPlayerGameModeChange(PlayerGameModeChangeEvent var1) {
      GameMode var2 = var1.getNewGameMode();
      Player var3 = var1.getPlayer();
      if (ConfigValue.anticheat_enabled && var2 == GameMode.CREATIVE) {
         boolean var4 = Service.arenasContainer.isPlaying(var3);
         if (var4) {
            var1.setCancelled(true);
            return;
         }
      }

      if (ConfigValue.spectating && var2 != GameMode.SPECTATOR) {
         Spectator var5 = Service.spectatorsContainer.getSpectator(var3);
         if (var5 != null && !var5.isProcessingKick()) {
            if (ConfigValue.endlobby_tptolobby && var5.getArena().getStatus() == ArenaStatus.END_LOBBY) {
               return;
            }

            var1.setCancelled(true);
            return;
         }
      }
   }
}
