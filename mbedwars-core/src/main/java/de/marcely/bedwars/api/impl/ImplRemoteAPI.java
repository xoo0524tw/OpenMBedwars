package de.marcely.bedwars.api.impl;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.MigrationProcess;
import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.arena.AddPlayerIssue;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.remote.AddRemotePlayerInfo;
import de.marcely.bedwars.api.remote.RejoinRemotePlayerInfo;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.api.remote.RemotePlayerAddResult;
import de.marcely.bedwars.api.remote.RemoteServer;
import de.marcely.bedwars.api.remote.RemoteSpectatorAddResult;
import de.marcely.bedwars.api.remote.SpectateRemotePlayerInfo;
import de.marcely.bedwars.api.remote.RemotePlayerAddResult.GeneralResult;
import de.marcely.bedwars.api.remote.RemotePlayerAddResult.PlayerResult;
import de.marcely.bedwars.api.remote.RemoteSpectatorAddResult.Result;
import de.marcely.bedwars.api.unsafe.RemoteAPIUnsafe;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.Validate;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.player.ImplLocalServer;
import de.marcely.bedwars.api.impl.player.ImplRemotePlayer;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.Spectator;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.Util;

public final class ImplRemoteAPI implements RemoteAPI, RemoteAPIUnsafe {
   private final ImplLocalServer Hn = new ImplLocalServer(this);

   public boolean isLocalOnly() {
      return true;
   }

   public Plugin getImplementingPlugin() {
      return MBedwars.instance;
   }

   public Collection<RemoteArena> getArenas(boolean var1) {
      return !var1 ? Collections.emptyList() : Service.arenasContainer.getAll().stream().map(var0 -> var0.getApiArena()).collect(Collectors.toList());
   }

   @Nullable
   public RemoteArena getArenaByName(String var1) {
      Validate.notNull(var1, "name");
      return Service.arenasContainer.resolveRemoteArena(var1);
   }

   @Nullable
   public RemoteArena getArenaByExactName(String var1) {
      Validate.notNull(var1, "name");
      return (RemoteArena)BedwarsAPI.getGameAPI().getArenaByExactName(var1);
   }

   @Nullable
   public RemoteArena getArenaByPlayingPlayer(UUID var1) {
      Validate.notNull(var1, "uuid");
      Player var2 = Bukkit.getPlayer(var1);
      return var2 != null ? (RemoteArena)BedwarsAPI.getGameAPI().getArenaByPlayer(var2) : null;
   }

   @Nullable
   public RemoteArena getArenaBySpectator(UUID var1) {
      Validate.notNull(var1, "uuid");
      Player var2 = Bukkit.getPlayer(var1);
      return var2 != null ? (RemoteArena)BedwarsAPI.getGameAPI().getArenaBySpectator(var2) : null;
   }

   public Collection<RemotePlayer> getOnlinePlayers() {
      return Bukkit.getOnlinePlayers().stream().map(var0 -> new ImplRemotePlayer(var0)).collect(Collectors.toList());
   }

   @Nullable
   public RemotePlayer getOnlinePlayer(UUID var1) {
      Validate.notNull(var1, "uuid");
      Player var2 = Bukkit.getPlayer(var1);
      return var2 == null ? null : new ImplRemotePlayer(var2);
   }

   @Nullable
   public RemotePlayer getOnlinePlayer(OfflinePlayer var1) {
      Validate.notNull(var1, "player");
      return (RemotePlayer)(var1.isOnline() && var1 instanceof Player ? new ImplRemotePlayer((Player)var1) : this.getOnlinePlayer(var1.getUniqueId()));
   }

   @Nullable
   public RemotePlayer getOnlinePlayer(String var1) {
      Validate.notNull(var1, "name");
      Player var2 = BukkitUtil.getPlayerByRealName(var1);
      return var2 == null ? null : new ImplRemotePlayer(var2);
   }

   public Collection<RemoteServer> getServers() {
      return Collections.singletonList(this.Hn);
   }

   public RemoteServer getLocalServer() {
      return this.Hn;
   }

   public void teleportPlayerToArena(RemotePlayer var1, RemoteArena var2, boolean var3, @Nullable Consumer<Boolean> var4) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "arena");
      if (var4 == null) {
         var4 = var0 -> {};
      }

      if (!var2.exists()) {
         var4.accept(false);
      } else {
         var2.getLocal().teleportHere(var1.asBukkit(), var3);
         var4.accept(true);
      }
   }

   public void addPlayerToArena(AddRemotePlayerInfo var1, RemoteArena var2, @Nullable Consumer<RemotePlayerAddResult> var3) {
      Validate.notNull(var1, "info");
      Validate.notNull(var2, "arena");
      if (var3 == null) {
         var3 = var0 -> {};
      }

      Arena var4 = (Arena)var2.getLocal().getNative();
      if (!var4.getApiArena().exists()) {
         var3.accept(new RemotePlayerAddResult(var1, GeneralResult.ARENA_NOT_EXISTING_ANYMORE));
      } else {
         boolean var5 = false;
         if (var2.getStatus() == ArenaStatus.RUNNING && var1.isSpectatorFallbackActive()) {
            var5 = true;
         } else if (var4.getStatus() != ArenaStatus.LOBBY) {
            var3.accept(new RemotePlayerAddResult(var1, GeneralResult.ARENA_NOT_LOBBY));
            return;
         }

         if (var1.getPlayers().isEmpty()) {
            var3.accept(new RemotePlayerAddResult(var1, GeneralResult.SUCCESS));
         } else {
            Team var6 = var1.getTargetTeam();
            if (var1.isAutoAssignTeam() && var6 == null) {
               var6 = var2.getEnabledTeams().stream().min(Comparator.comparingInt(var1x -> var4.getPlayersHandler().getPlayersInTeam(var1x).size())).orElse(null);
            }

            HashMap var7 = new HashMap();

            for (RemotePlayer var9 : var1.getPlayers()) {
               PlayerResult var10 = null;
               AddPlayerIssue var11 = null;
               if (var9.isOnline()) {
                  if (var1.isForcefully()) {
                     Arena var12 = Service.arenasContainer.getArenaByPlayer(var9.asBukkit());
                     if (var12 != null && var12 != var2.getLocal().getNative()) {
                        var12.getPlayersHandler()
                           .kickPlayer(
                              var9.asBukkit(),
                              var1.getCause() == AddPlayerCause.PARTY_SWITCH_ARENA ? KickReason.PARTY_SWITCH_ARENA : KickReason.FORCE_SWITCH_ARENA
                           );
                     }

                     Spectator var13 = Service.spectatorsContainer.getSpectator(var9.asBukkit());
                     if (var13 != null && var13.getArena() != var2.getLocal()) {
                        var13.kick(
                           var1.getCause() == AddPlayerCause.PARTY_SWITCH_ARENA ? KickSpectatorReason.FOLLOW_PARTY : KickSpectatorReason.FORCE_SWITCH_ARENA
                        );
                     }
                  }

                  if (var5) {
                     var10 = var2.getLocal().addSpectator(var9.asBukkit(), SpectateReason.ENTER) != null
                        ? PlayerResult.SUCCESS_SPECTATE
                        : PlayerResult.SPECTATE_FAILED;
                  } else {
                     var11 = var4.getPlayersHandler().addPlayer(var9.asBukkit(), var6, var1.getCause());
                  }
               } else {
                  var10 = PlayerResult.PLAYER_OFFLINE;
               }

               if (var10 == null) {
                  var10 = var11 != null ? PlayerResult.HAS_ISSUE : PlayerResult.SUCCESS;
               }

               if (var9.isOnline() && var1.isForcefully() && var10 != PlayerResult.SUCCESS && var10 != PlayerResult.SUCCESS_SPECTATE) {
                  Service.teleportationProcessor.teleportToHub(var9.asBukkit());
               }

               var7.put(var9.getUniqueId(), new Pair(var10, var11));
            }

            var3.accept(new RemotePlayerAddResult(var7));
         }
      }
   }

   public void addSpectatorToArena(SpectateRemotePlayerInfo var1, RemoteArena var2, @Nullable Consumer<RemoteSpectatorAddResult> var3) {
      Validate.notNull(var1, "info");
      Validate.notNull(var2, "arena");
      Validate.notNull(var1.getPlayer(), "SpectateRemotePlayerInfo must include a player!");
      RemotePlayer var4 = var1.getPlayer();
      if (var3 == null) {
         var3 = var0 -> {};
      }

      if (!var2.exists()) {
         var3.accept(new RemoteSpectatorAddResult(var4.getUniqueId(), Result.ARENA_NOT_EXISTING_ANYMORE));
      } else if (!var1.isIgnoringArenaStatus() && var2.getStatus() != ArenaStatus.RUNNING) {
         var3.accept(new RemoteSpectatorAddResult(var4.getUniqueId(), Result.ARENA_NOT_RUNNING));
      } else {
         boolean var5 = var2.getLocal().addSpectator(var4.asBukkit(), var1.getReason()) != null;
         var3.accept(new RemoteSpectatorAddResult(var4.getUniqueId(), var5 ? Result.SUCCESS : Result.PLUGIN_EVENT_CANCELLED));
      }
   }

   public void addSpectatorToArena(RemotePlayer var1, RemoteArena var2, SpectateReason var3, boolean var4, @Nullable Consumer<RemoteSpectatorAddResult> var5) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "arena");
      Validate.notNull(var3, "reason");
      SpectateRemotePlayerInfo var6 = new SpectateRemotePlayerInfo().setPlayer(var1).setReason(var3).setIgnoreArenaStatus(var4);
      this.addSpectatorToArena(var6, var2, var5);
   }

   public void rejoinPlayer(RejoinRemotePlayerInfo var1, RemoteArena var2, @Nullable Consumer<Optional<RejoinPlayerIssue>> var3) {
      Validate.notNull(var1, "info");
      Validate.notNull(var2, "arena");
      Validate.notNull(var1.getPlayer(), "RejoinRemotePlayerInfo must include a player!");
      if (var3 == null) {
         var3 = var0 -> {};
      }

      if (!var2.exists()) {
         var3.accept(Optional.of(RejoinPlayerIssue.NOT_ACTIVE));
      } else {
         RejoinPlayerIssue var4 = var2.getLocal().rejoinPlayer(var1.getPlayer().asBukkit(), var1.getMemory());
         var3.accept(Optional.ofNullable(var4));
      }
   }

   public void sendToHub(RemotePlayer var1) {
   }

   public boolean isInstantPlayerDataSyncingActive() {
      return false;
   }

   public void broadcastCustomMessage(String var1, byte[] var2) {
   }

   public void flushQueuedPlayerData() {
   }

   public void saveAllPlayerData(boolean var1, boolean var2, boolean var3, Runnable var4) {
      Validate.notNull(var4, "callback");
      AtomicInteger var5 = new AtomicInteger((var1 ? 1 : 0) + (var2 ? 1 : 0) + (var3 ? 1 : 0));
      if (var5.get() == 0) {
         throw new IllegalArgumentException("At least one of the three options must be true");
      }

      Runnable var6 = () -> {
         if (var5.decrementAndGet() == 0) {
            var4.run();
         }
      };
      if (var1) {
         Service.playerStatsStorage.saveAllDirty(var6);
      }

      if (var2) {
         Service.playerPropertiesStorage.saveAllDirty(var6);
      }

      if (var3) {
         Service.playerAchievementsStorage.saveAllDirty(var6);
      }
   }

   public int getImplementedAPIVersion() {
      return BedwarsAPI.getAPIVersion();
   }

   public int getReservationsCount(de.marcely.bedwars.api.arena.Arena var1) {
      Validate.notNull(var1, "arena");
      return 0;
   }

   public boolean hasReservation(UUID var1, de.marcely.bedwars.api.arena.Arena var2) {
      Validate.notNull(var1, "playerUUID");
      Validate.notNull(var2, "arena");
      return false;
   }

   public boolean isPerformingPlayerMigration() {
      return Util.ACTIVE_MIGRATIONS.stream().anyMatch(MigrationProcess::isModifyingPlayerData);
   }
}
