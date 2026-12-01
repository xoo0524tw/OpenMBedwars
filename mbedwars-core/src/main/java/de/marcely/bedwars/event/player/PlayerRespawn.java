package de.marcely.bedwars.event.player;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerIngameDeathEvent;
import de.marcely.bedwars.api.event.player.PlayerIngameRespawnEvent;
import de.marcely.bedwars.api.event.player.PlayerKillPlayerEvent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.BaseData;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class PlayerRespawn implements Listener {
   @EventHandler(priority = EventPriority.HIGHEST)
   public void onPlayerRespawn(PlayerRespawnEvent var1) {
      Player var2 = var1.getPlayer();
      Spectator var3 = Service.spectatorsContainer.getSpectator(var2);
      if (var3 != null) {
         Arena var11 = (Arena)var3.getArena().getNative();
         Location var12 = Service.spectatorsContainer.getDeathSpectateLocation(var11, var2);
         if (var12 != null) {
            var1.setRespawnLocation(var12);
         } else {
            Message.of(Messages.SpectatorAdd_Failed_MissingLocation).send(var2);
         }
      } else {
         Arena var4 = Service.arenasContainer.getArenaByPlayer(var2);
         PlayerIngameDeathEvent var5 = (PlayerIngameDeathEvent)Service.weakMetadataStore.remove(var2, Key.AWAITING_RESPAWN_PASSTHROUGH);
         if (var4 != null) {
            if (var4.getStatus().isLobby()) {
               Location var6 = var4.getLobbyLocation().getIfLoaded();
               if (var6 != null) {
                  var1.setRespawnLocation(var6);
               }
            } else if (var4.getStatus() == ArenaStatus.RUNNING) {
               var2.setGameMode(GameMode.SURVIVAL);
               PlayerRecord var13 = var4.getPlayersHandler().getRecord(var2);
               if (var13 == null) {
                  Service.teleportationProcessor.teleportToHub(var2);
                  return;
               }

               Team var7 = var13.getTeam();
               boolean var8;
               int var9;
               if (var5 != null) {
                  var8 = var5.isFatalDeath();
                  var9 = var5.getDeathSpectateDuration();
               } else {
                  var8 = var4.getTeamsHandler().isBedDestroyed(var7);
                  var9 = ConfigValue.death_spectate_enabled ? ConfigValue.death_spectate_time : -1;
               }

               if (!var8) {
                  if (var9 <= 0) {
                     PlayerIngameRespawnEvent var10 = var4.getRespawnHandler().callRespawnEvent(var2, var7);
                     var1.setRespawnLocation(var10.getSpawnLocation());
                     Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> var4.getRespawnHandler().completeRespawn(var10, var7), 2L);
                  } else {
                     Location var14 = Service.spectatorsContainer.getDeathSpectateLocation(var4, var2);
                     if (var14 != null) {
                        var1.setRespawnLocation(var14);
                     }

                     var4.getRespawnHandler().startRespawnCountdown(var13, var9);
                  }
               } else {
                  Location var15 = var4.getLobbyLocation().getIfLoaded();
                  if (var15 != null) {
                     var1.setRespawnLocation(var15);
                  }

                  Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
                     Player var3x = null;
                     if (var5 instanceof PlayerKillPlayerEvent) {
                        var3x = ((PlayerKillPlayerEvent)var5).getKiller();
                     }

                     var4.getPlayersHandler().kickPlayer(var2, KickReason.GAME_LOSE, var3x);
                  }, 1L);
               }
            } else if (BukkitUtil.isLocalLobbyEnabled()) {
               if (!BaseData.HUB_LOCATION.isPresent()) {
                  Console.warnBoxed("/bw sethubpos hasn't been set");
               } else {
                  var1.setRespawnLocation(BaseData.HUB_LOCATION.getIfLoaded());
               }
            }
         }
      }
   }
}
