package de.marcely.bedwars.arena.handler;

import de.marcely.bedwars.event.ArenaUpdateListener.UpdateType;
import de.marcely.bedwars.event.Events.CustomEventListener.a_;
import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.arena.AddPlayerIssue;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.arena.PlayerDamageInfo;
import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.api.arena.RejoinPlayerCause;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.arena.BedDestructionInfo.Cause;
import de.marcely.bedwars.api.event.arena.ArenaLobbyCountdownCancelEvent;
import de.marcely.bedwars.api.event.arena.ArenaLobbyCountdownStartEvent;
import de.marcely.bedwars.api.event.player.PlayerJoinArenaEvent;
import de.marcely.bedwars.api.event.player.PlayerQuitArenaEvent;
import de.marcely.bedwars.api.event.player.PlayerRejoinArenaEvent;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardUpdateCause;
import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.VarParticle;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.scheduler.BukkitRunnable;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.Events;
import de.marcely.bedwars.event.player.PlayerDeath;
import de.marcely.bedwars.gui.hud.ActionBarAnimation;
import de.marcely.bedwars.gui.hud.BeautifulExpBar;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.HubOption;

public final class ArenaPlayersHandler {
   private final Arena arena;
   private final Map<Player, PlayerRecord> playerRecords = new ConcurrentHashMap<>();
   public final Map<Team, List<Player>> teamPlayers = new EnumMap<>(Team.class);

   public ArenaPlayersHandler(Arena var1) {
      this.arena = var1;
   }

   public Collection<Player> getAll() {
      return this.playerRecords.keySet();
   }

   public Collection<PlayerRecord> getRecords() {
      return this.playerRecords.values();
   }

   public List<Player> getPlayersInTeam(Team var1) {
      return this.teamPlayers.getOrDefault(var1, Collections.emptyList());
   }

   public int getActivePlayersInTeamCount(Team var1) {
      return this.arena.getStatus() == ArenaStatus.END_LOBBY
         ? (int)this.getPlayersInTeam(var1).stream().map(this::getRecord).filter(var0 -> var0 != null && !var0.isInvalidated()).count()
         : this.getPlayersInTeam(var1).size();
   }

   public boolean contains(Player var1) {
      return this.playerRecords.containsKey(var1);
   }

   public boolean isEmpty() {
      return this.playerRecords.isEmpty();
   }

   public int size() {
      return this.playerRecords.size();
   }

   @Nullable
   public PlayerRecord getRecord(Player var1) {
      return this.playerRecords.get(var1);
   }

   @Nullable
   public AddPlayerIssue addPlayer(Player var1, Team var2, AddPlayerCause var3) {
      if (!this.arena.exists()) {
         throw new IllegalStateException("Arena does not exist");
      }

      if (!var1.isOnline()) {
         throw new IllegalStateException("Player is not online");
      }

      if (this.arena.getStatus() != ArenaStatus.LOBBY) {
         throw new IllegalStateException("Arena is not in the lobby phase");
      }

      LinkedHashSet var4 = new LinkedHashSet();
      if (Service.arenasContainer.isPlaying(var1)) {
         var4.add(AddPlayerIssue.ALREADY_INSIDE);
      }

      if (var3 != AddPlayerCause.VOTING_SWITCH_ARENA) {
         if (ConfigValue.beta && !Permissions.BETA_USER.has(var1)) {
            var4.add(AddPlayerIssue.NOT_BETA_USER);
         }

         if (this.arena.getVotingHandler().getParticipatingVotingArena() != null) {
            var4.add(AddPlayerIssue.VOTING_PARTICIPATING);
         }
      }

      int var5 = this.playerRecords.size() + RemoteAPI.get().getReservationsCount(this.arena.getApiArena());
      boolean var6 = var5 >= this.arena.getMaxPlayers();
      if (var6) {
         boolean var7 = RemoteAPI.get().hasReservation(var1.getUniqueId(), this.arena.getApiArena());
         if (var7) {
            var6 = this.playerRecords.size() >= this.arena.getMaxPlayers();
         }
      }

      if (var6 && Permissions.JOIN_FULL_LOBBIES.has(var1)) {
         Optional var12 = this.getAll().stream().filter(var0 -> !Permissions.JOIN_FULL_LOBBIES.has(var0)).findAny();
         if (var12.isPresent()) {
            this.kickPlayer((Player)var12.get(), KickReason.LOBBY_NEED_SLOT);
            var6 = false;
         }
      }

      if (var6) {
         var4.add(AddPlayerIssue.FULL);
      }

      PlayerJoinArenaEvent var10 = new PlayerJoinArenaEvent(var1, this.arena.getApiArena(), var3, var2, var4);
      Bukkit.getPluginManager().callEvent(var10);
      if (var10.hasIssues()) {
         return (AddPlayerIssue)var4.iterator().next();
      }

      var2 = var10.getTeam();
      Location var11 = this.arena.getLobbyLocation().getIfLoaded();
      if (var11 != null && var11.getWorld() != null) {
         if (var2 != null && this.arena.getPlayersHandler().getPlayersInTeam(var2).size() >= this.arena.getPlayersPerTeam()) {
            var2 = null;
         }

         Service.spectatorsContainer.kickSpectator(var1, KickSpectatorReason.JOIN_ARENA);
         if (!var1.isOnline()) {
            Bukkit.getPluginManager().callEvent(new PlayerQuitArenaEvent(var1, this.arena.getApiArena(), KickReason.SERVER_DISCONNECT, var2, null, false));
            return AddPlayerIssue.LEFT_SERVER;
         }

         PlayerRecord var13 = new PlayerRecord(var1, this.arena);
         this.playerRecords.put(var1, var13);
         Service.arenasContainer.putPlayingPlayer(var1, this.arena);
         var13.setTeam(var2);
         if (ConfigValue.actionbar_enabled) {
            ActionBarAnimation var8 = new ActionBarAnimation(var1);
            var13.setActionBar(var8);
            var8.setThrottled(true);
         }

         this.arena.teleport(var1, var11, () -> this.onPlayerJoined(var13, var3));
         this.arena.updateActiveTickState();
         if (var3 != AddPlayerCause.VOTING_SWITCH_ARENA) {
            this.arena
               .broadcastMessage(
                  Message.of(Messages.JoinMessage)
                     .withPlaceholderPlayer(var1)
                     .withPlaceholder("player", BukkitUtil.getPlayerDisplayName(var1))
                     .withPlaceholder("players", StringUtil.formatNumber(this.arena.getPlayersCount()))
                     .withPlaceholder("maxplayers", StringUtil.formatNumber(this.arena.getMaxPlayers()))
                     .withPlaceholder("arena", this.arena.getDisplayName())
               );
         }

         return null;
      } else {
         var1.sendMessage(ChatColor.RED + "Critical error, lobby isn't loaded. Please contact an admin.");
         return AddPlayerIssue.BROKEN_LOBBY;
      }
   }

   private void onPlayerJoined(PlayerRecord var1, AddPlayerCause var2) {
      final Player var3 = var1.getPlayer();
      if (this.arena.getPlayersHandler().contains(var3)) {
         Service.inventoryDataProvider.backupInventory(var3);
         Service.locatorBarHandler.hideForPlayer(var3);
         BukkitUtil.updateTabVisibility(var3, this.arena, false, true);
         BukkitUtil.resetPlayer(var3);
         var3.getInventory().setHeldItemSlot(4);
         this.arena.applyTimeAndWeather(var3, true);
         this.arena.displayScoreboard(var3);
         this.arena.updateScoreboard(ScoreboardUpdateCause.PLAYER_ADD, var3);
         this.arena.fireUpdateEvent(UpdateType.PLAYER_ADD);
         this.arena.applyAllTeamColorsToPlayer(var3);
         var1.runJoinListeners();
         if (this.arena.getStatus() == ArenaStatus.LOBBY) {
            var3.setGameMode(GameMode.ADVENTURE);
            Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
               if (this.arena.getPlayersHandler().contains(var3) && this.arena.getStatus() == ArenaStatus.LOBBY) {
                  var3.setGameMode(GameMode.ADVENTURE);
               }
            }, 5L);
            if (this.arena.getPlayersCount() >= this.arena.getMinPlayers() && this.arena.getExpBar() == null) {
               ArenaLobbyCountdownStartEvent var4 = new ArenaLobbyCountdownStartEvent(this.arena.getApiArena(), Duration.ofSeconds(this.arena.calculateLobbyCountdown()));
               Bukkit.getPluginManager().callEvent(var4);
               if (!var4.isCancelled()) {
                  int var5 = (int)var4.getDuration().getSeconds();
                  this.arena.setExpBar(new BeautifulExpBar(var5));
                  if (var2 != AddPlayerCause.VOTING_SWITCH_ARENA) {
                     this.arena.broadcastMessage(Message.of(Messages.Countdown_Start).withPlaceholder("number", var5));
                  }

                  this.arena.setActionBarText("");
                  this.arena.getGameLoop().getLobbyLoop().sendCountdownTitle(-10);
               }
            } else if (this.arena.getPlayersCount() < this.arena.getMinPlayers()) {
               this.arena.setActionBarMessage(Message.of(Messages.Lobby_Waiting).withPlaceholder("amount", "" + (this.arena.getMinPlayers() - this.arena.getPlayersCount())), 15);
            }

            this.arena.getLobbyHotbarHandler().addPlayer(var3);
            this.arena.getVotingHandler().onPlayerJoin();
            if (var2 != AddPlayerCause.VOTING_SWITCH_ARENA && ConfigValue.lobby_join_leave_particles) {
               (new BukkitRunnable() {
                  public VarParticle particle = null;
                  public double y = 0.1;
                  public boolean ascending = true;

                  public void run() {
                     if (this.particle == null) {
                        this.particle = VarParticle.newDyedParticle(Color.WHITE);
                     }

                     if (this.ascending) {
                        if (this.y < 1.7) {
                           this.y = this.y + Math.sin(this.y / 1.7);
                        } else {
                           this.ascending = false;
                        }
                     } else if (this.y > 0.1) {
                        this.y = this.y - this.y / 5.0;
                     } else {
                        this.cancel();
                     }

                     for (Location var2x : BukkitUtil.getCircleLocations(var3.getLocation().add(0.0, this.y, 0.0), 0.6, 5)) {
                        this.particle.play(var2x);
                     }
                  }
               }).runTaskTimerAsynchronously(MBedwars.instance, 2L, 3L);
            }

            if (var2 == AddPlayerCause.SPECTATOR_FIND_NEXT_ROUND) {
               Sounds.SPECTATOR_CHANGE_ARENA.play(var3);
            }
         }
      }
   }

   public void kickAll(KickReason var1) {
      try {
         for (Player var3 : this.getAll()) {
            this.kickPlayer(var3, var1);
         }

         this.arena.getQuitPlayerMemories().clear();
      } catch (Throwable var4) {
         var4.printStackTrace();
      }
   }

   public boolean kickPlayer(Player var1, KickReason var2) {
      return this.kickPlayer(var1, var2, null);
   }

   public boolean kickPlayer(Player var1, KickReason var2, @Nullable Player var3) {
      if (!this.arena.getPlayersHandler().contains(var1)) {
         return false;
      }

      PlayerRecord var4 = this.playerRecords.get(var1);
      Team var5 = var4.getTeam();
      if (var2 != KickReason.VOTING_SWITCH_ARENA && ConfigValue.lobby_join_leave_particles) {
         Service.asyncSpontaneousProcessor
            .execute(
               () -> {
                  for (int var1x = 0; var1x < 6; var1x++) {
                     VarParticle.PARTICLE_SMOKE
                        .play(
                           var1.getLocation()
                              .add(
                                 ThreadLocalRandom.current().nextDouble(0.6),
                                 ThreadLocalRandom.current().nextDouble(1.6),
                                 ThreadLocalRandom.current().nextDouble(0.6)
                              )
                        );
                  }

                  VarParticle.PARTICLE_CLOUD.play(var1.getLocation().add(0.4, 1.4, 0.4));
                  VarParticle.PARTICLE_CLOUD.play(var1.getLocation().add(0.4, 0.6, 0.4));
                  VarParticle.PARTICLE_CLOUD.play(var1.getLocation().add(0.4, 0.1, 0.4));
               }
            );
      }

      Service.spectatorsContainer.kickSpectator(var1, var2.getMatchingSpectatorKickReason());
      boolean var7 = false;
      QuitPlayerMemory var6;
      if (this.arena.getStatus() != ArenaStatus.RUNNING && this.arena.getStatus() != ArenaStatus.END_LOBBY) {
         var6 = null;
      } else {
         var7 = var2.isRejoinPermitted();
         var6 = var4.toQuitPlayerMemory(null, var7);
         Service.playerStatsStorage.getOrLoadSync(var1, var1x -> var6.getGameStats().putAll(var1x.getInternalGameStats().getEntries()));
         this.arena.getQuitPlayerMemories().put(var1.getUniqueId(), var6);
      }

      List var8 = this.arena.getAliveTeams(ConfigValue.solo_rejoin_enabled, new Player[]{var1});
      if (this.arena.getStatus() == ArenaStatus.RUNNING) {
         Instant var9 = this.arena.getTeamsHandler().getBedDestructionTime(var5);
         if (var2 == KickReason.DEBUG || var7 && var8.size() > 1) {
            if (ConfigValue.solo_rejoin_enabled && var2.isRejoinPermitted() && !this.arena.isTeamAlive(var5, false, new Player[]{var1})) {
               Instant var10 = this.arena.getRoundStartTime();
               var6.setSoloRejoinTask(Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
                  if (this.arena.getStatus() == ArenaStatus.RUNNING && var10.equals(this.arena.getRoundStartTime()) && this.arena.getPlayersHandler().getPlayersInTeam(var5).isEmpty()) {
                     this.arena.breakBed(null, null, this.arena.getTeamsHandler().getBedLocation(var5).toLocation(this.arena.getGameWorld()), var5, Cause.REJOIN_TIMEOUT);
                  }
               }, 20L * ConfigValue.solo_rejoin_time));
            }

            if (Service.bungeecordManager.getServerName() != null) {
               Service.playerPropertiesStorage.getOrLoad(var1, var0 -> var0.set("bedwars:rejoin_server_name", Service.bungeecordManager.getServerName()));
            }
         } else {
            Service.playerPropertiesStorage.getOrLoad(var1, var0 -> {
               var0.remove("bedwars:rejoin_arena_name");
               var0.remove("bedwars:rejoin_server_name");
            });
         }

         if (ConfigValue.rage_quit_auto_detect && var2.isRageQuit()) {
            PlayerDamageInfo var14 = (PlayerDamageInfo)Service.weakMetadataStore.get(var1, Key.LAST_DAMAGE);
            boolean var11 = false;
            if (var14 != null && !var14.isOutdated()) {
               var11 = true;
            } else if (ConfigValue.reward_recent_deaths_to_bed_destroyer && PlayerDeath.wasBedRecentlyDestroyed(this.arena, var5)) {
               var11 = true;
            }

            if (var11) {
               PlayerDeathEvent var12 = Version.getHandler().createPlayerDeathEvent(var1);
               Events.dispatchEvent(a_.PLAYER_DEATH, var12);
            }
         }

         if (var9 != null && var9.plus(10L, ChronoUnit.SECONDS).isAfter(Instant.now())) {
            Service.playerAchievementsStorage.getOrLoadSync(var1, var0 -> var0.earn(DefaultPlayerAchievement.DIE_10_SECONDS_AFTER_BED_DESTRUCTION));
         }

         if (var2 == KickReason.GAME_LOSE && ConfigValue.spectator_autojoin) {
            this.removePlayerRecord(var4, var2, var6, false);
            Service.spectatorsContainer.addSpectator(var1, this.arena, SpectateReason.LOSE);
         } else {
            this.removePlayerRecord(var4, var2, var6);
         }

         boolean var15 = var7 && var6.getSoloRejoinTask() != null;
         boolean var17 = this.arena.getTeamsHandler().isBedDestroyed(var5);
         if (var2 != KickReason.DEBUG
            && (
               this.arena.getPlayersHandler().isEmpty()
                  || !var15 && !var8.contains(var5)
                  || var15 && this.arena.getAliveTeams(false, new Player[0]).size() <= 1
                  || var17 && this.arena.getPlayersHandler().getPlayersInTeam(var5).isEmpty()
            )) {
            if (var17) {
               this.arena.eliminateTeam(var5, var3, var1, var8);
            } else {
               this.arena.breakBed(null, null, this.arena.getTeamsHandler().getBedLocation(var5).toLocation(this.arena.getGameWorld()), var5, Cause.TEAM_LEFT);
            }
         }
      } else if (this.arena.getStatus() == ArenaStatus.LOBBY) {
         this.removePlayerRecord(var4, var2, null);
         if (this.arena.getExpBar() != null && this.arena.getPlayersHandler().size() < this.arena.getMinPlayers()) {
            ArenaLobbyCountdownCancelEvent var13 = new ArenaLobbyCountdownCancelEvent(this.arena.getApiArena());
            Bukkit.getPluginManager().callEvent(var13);
            if (!var13.isCancelled()) {
               this.arena.setExpBar((BeautifulExpBar)null);

               for (Player var18 : this.getAll()) {
                  var18.setLevel(0);
                  var18.setExp(0.0F);
               }

               this.arena.broadcastMessage(Message.of(Messages.Countdown_Stop));
               this.arena.getGameLoop().getLobbyLoop().sendCountdownTitle(-20);
            }
         }
      } else if (this.arena.getStatus() == ArenaStatus.END_LOBBY) {
         this.removePlayerRecord(var4, var2, null);
         if (this.arena.getPlayersHandler().isEmpty()) {
            this.arena.setExpBar((BeautifulExpBar)null);
            this.arena.setStatus(ArenaStatus.RESETTING);
         }
      }

      return true;
   }

   private void removePlayerRecord(PlayerRecord var1, KickReason var2, @Nullable QuitPlayerMemory var3) {
      this.removePlayerRecord(var1, var2, var3, true);
   }

   private void removePlayerRecord(PlayerRecord var1, KickReason var2, @Nullable QuitPlayerMemory var3, boolean var4) {
      Player var5 = var1.getPlayer();
      this.arena.stopSpecialItemsOnQuit(var5);
      this.arena.applyTimeAndWeather(var5, false);
      var5.setFireTicks(0);
      var5.setFallDistance(0.0F);
      Version.getHandler().sendActionBar(var5, "");
      BukkitUtil.sendTitle(var5, "", "");
      this.arena.clearAllTeamColorsForPlayer(var5);
      var1.flushPlayTime();
      this.playerRecords.remove(var5);
      this.teamPlayers.computeIfPresent(var1.getTeam(), (var1x, var2x) -> {
         var2x.remove(var5);
         return var2x.isEmpty() ? null : var2x;
      });
      this.arena.getLobbyHotbarHandler().removePlayer(var5);
      Service.locatorBarHandler.showForPlayer(var5);
      Service.arenasContainer.removePlayingPlayer(var5, this.arena);
      Service.weakMetadataStore.remove(var5, Key.LAST_DAMAGE);
      this.arena.getVotingHandler().onPlayerQuit(var5);
      this.arena.updateActiveTickState();
      if (ConfigValue.scoreboard_enabled) {
         this.arena.hideScoreboard(var5);
         this.arena.updateScoreboard(ScoreboardUpdateCause.PLAYER_REMOVE, var5);
      }

      if (var1.getTeam() != null) {
         this.arena.updateTeamColors(var1.getTeam());
      }

      BukkitUtil.updateTabVisibility(var5, this.arena, false, false);
      if (var2.isApplyingStoredInventory() && var4) {
         Service.inventoryDataProvider.restoreInventory(var5, HubOption.NONE);
         if (var2.isTeleportingToHub()) {
            Service.teleportationProcessor.teleportToHub(var5);
         }
      }

      boolean var6 = ConfigValue.leavemessage_at_end || var2 != KickReason.GAME_LOSE;
      PlayerQuitArenaEvent var7 = new PlayerQuitArenaEvent(var5, this.arena.getApiArena(), var2, var1.getTeam(), var3, var6);
      Bukkit.getPluginManager().callEvent(var7);
      this.arena.fireUpdateEvent(UpdateType.PLAYER_REMOVE);
      if (var7.hasLeaveMessage()) {
         this.arena
            .broadcastMessage(
               Message.of(Messages.LeaveMessage)
                  .withPlaceholderPlayer(var5)
                  .withPlaceholder("player", BukkitUtil.getPlayerDisplayName(var5))
                  .withPlaceholder("players", "" + this.arena.getPlayersCount())
                  .withPlaceholder("maxplayers", "" + this.arena.getMaxPlayers())
                  .withPlaceholder("arena", this.arena.getDisplayName())
            );
      }
   }

   private void noop(PlayerRecord var1) {
   }

   @Nullable
   public RejoinPlayerIssue rejoinPlayer(Player var1, RejoinPlayerCause var2, @Nullable QuitPlayerMemory var3) {
      Validate.notNull(var1, "player");
      Validate.isTrue(var3 == null || var1.getUniqueId().equals(var3.getUniqueId()), "UUIDs don't match");
      Validate.isTrue(var1.isOnline(), "Player is not online");
      LinkedHashSet var4 = new LinkedHashSet(2);
      if (Service.arenasContainer.isPlaying(var1)) {
         var4.add(RejoinPlayerIssue.ALREADY_INSIDE);
      }

      if (var2 == RejoinPlayerCause.END_LOBBY) {
         if (this.arena.getStatus() != ArenaStatus.END_LOBBY) {
            var4.add(RejoinPlayerIssue.NOT_ACTIVE);
         }
      } else if (this.arena.getStatus() != ArenaStatus.RUNNING) {
         var4.add(RejoinPlayerIssue.NOT_ACTIVE);
      }

      if (var3 == null) {
         var3 = (QuitPlayerMemory)this.arena.getQuitPlayerMemories().get(var1.getUniqueId());
         if (var3 == null) {
            var4.add(RejoinPlayerIssue.NOT_VALID_PLAYER);
         }
      }

      if (var3 != null && var2 != RejoinPlayerCause.END_LOBBY) {
         if (!var3.isRejoinPermitted()) {
            var4.add(RejoinPlayerIssue.NOT_PERMITTED);
         }

         if (this.arena.getTeamsHandler().isBedDestroyed(var3.getTeam())) {
            var4.add(RejoinPlayerIssue.TEAM_DEAD);
         }
      }

      PlayerRejoinArenaEvent var5 = new PlayerRejoinArenaEvent(var1, this.arena.getApiArena(), var2, var3, var4);
      Bukkit.getPluginManager().callEvent(var5);
      if (!var4.isEmpty()) {
         return (RejoinPlayerIssue)var4.iterator().next();
      }

      if (var3 == null) {
         return RejoinPlayerIssue.NOT_VALID_PLAYER;
      }

      if (var2 == RejoinPlayerCause.END_LOBBY) {
         Service.spectatorsContainer.kickSpectator(var1, KickSpectatorReason.END_LOBBY);
      } else {
         Service.spectatorsContainer.kickSpectator(var1, KickSpectatorReason.LEAVE);
      }

      Team var6 = var3.getTeam();
      this.arena.getQuitPlayerMemories().remove(var1.getUniqueId());
      PlayerRecord var7 = new PlayerRecord(var1, this.arena);
      this.playerRecords.put(var1, var7);
      var7.setTeam(var6);
      var7.restoreFromQuitMemory(var3);
      Service.arenasContainer.putPlayingPlayer(var1, this.arena);
      if (var3.getSoloRejoinTask() != null) {
         var3.getSoloRejoinTask().cancel();
      }

      Map var8 = var3.getGameStats();
      Service.playerStatsStorage.getOrLoadSync(var1, var1x -> var1x.getInternalGameStats().getEntries().putAll(var8));
      this.arena.saveRejoinProperties(var1);
      this.arena.updateActiveTickState();
      var1.closeInventory();
      Location var9 = null;
      if (var2 == RejoinPlayerCause.END_LOBBY) {
         if (ConfigValue.endlobby_tptolobby) {
            var9 = this.arena.getLobbyLocation().getIfLoaded();
         } else if (!this.playerRecords.isEmpty()) {
            var9 = this.getAll().iterator().next().getLocation();
         }
      }

      if (var9 == null) {
         var9 = this.arena.getTeamsHandler().getSpawnLocation(var6).toLocation(this.arena.getGameWorld());
      }

      this.arena.teleport(var1, var9, () -> this.onPlayerRejoined(var7, var6, var2));
      if (var2 != RejoinPlayerCause.END_LOBBY) {
         this.arena
            .broadcastMessage(
               Message.of(Messages.Rejoin_Success_Global)
                  .withPlaceholderPlayer(var1)
                  .withPlaceholder("player", BukkitUtil.getPlayerDisplayName(var1))
                  .withPlaceholder("team", var6.getDisplayName())
                  .withPlaceholder("teamcolor", "" + var6.getBungeeChatColor())
            );
      }

      return null;
   }

   private void onPlayerRejoined(PlayerRecord var1, Team var2, RejoinPlayerCause var3) {
      Player var4 = var1.getPlayer();
      if (this.getAll().contains(var4)) {
         Service.inventoryDataProvider.backupInventory(var4);
         Service.locatorBarHandler.hideForPlayer(var4);
         var4.getInventory().setHeldItemSlot(4);
         BukkitUtil.updateTabVisibility(var4, this.arena, false, true);
         BukkitUtil.resetPlayer(var4);
         this.arena.applyTimeAndWeather(var4, true);
         this.arena.updateTeamColors(var2);
         this.arena.updateTeamActionBar(var2);
         this.arena.clearAllTeamColorsForPlayer(var4);
         if (ConfigValue.actionbar_enabled) {
            ActionBarAnimation var5 = new ActionBarAnimation(var4);
            var1.setActionBar(var5);
            var5.setThrottled(false);
         }

         this.arena.fireUpdateEvent(UpdateType.PLAYER_ADD);
         this.arena.displayScoreboard(var4);
         this.arena.updateScoreboard(ScoreboardUpdateCause.PLAYER_ADD, var4);
         var1.runJoinListeners();
         if (var3 != RejoinPlayerCause.END_LOBBY) {
            var4.setHealth(0.0);
         }
      }
   }

   public boolean selectTeam(Player var1, Team var2) {
      if (this.arena.getStatus() == ArenaStatus.LOBBY && this.arena.getTeamsHandler().getEnabledTeams().contains(var2)) {
         PlayerRecord var3 = this.getRecord(var1);
         if (var3 == null) {
            return false;
         } else {
            Team var4 = var3.getTeam();
            if (var4 != null && var4 == var2) {
               Sounds.LOBBY_SELECTTEAM_ALREADYSELECTED.play(var1);
               Message.of(Messages.ChangeTeam_AlreadyInside).withPlaceholder("color", var2.getDisplayName(var1)).withPlaceholder("colorcode", "" + var2.getBungeeChatColor()).send(var1);
               return false;
            } else if (this.getPlayersInTeam(var2).size() >= this.arena.getPlayersPerTeam()) {
               Sounds.LOBBY_SELECTTEAM_FULL.play(var1);
               Message.of(Messages.ChangeTeam_Full).withPlaceholder("color", var2.getDisplayName(var1)).withPlaceholder("colorcode", "" + var2.getBungeeChatColor()).send(var1);
               return false;
            } else {
               var3.setTeam(var2);
               Message.of(Messages.ChangeTeam_Changed).withPlaceholder("color", var2.getDisplayName(var1)).withPlaceholder("colorcode", "" + var2.getBungeeChatColor()).send(var1);
               Sounds.LOBBY_SELECTTEAM_SELECT.play(var1);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public boolean leaveTeam(Player var1) {
      if (this.arena.getStatus() != ArenaStatus.LOBBY) {
         return false;
      } else {
         PlayerRecord var2 = this.getRecord(var1);
         if (var2 == null) {
            return false;
         } else {
            Team var3 = var2.getTeam();
            if (var3 == null) {
               Sounds.LOBBY_SELECTTEAM_ALREADYSELECTED.play(var1);
               return false;
            } else {
               var2.setTeam(null);
               Message.of(Messages.ChangeTeam_None).send(var1);
               Sounds.LOBBY_SELECTTEAM_UNDO.play(var1);
               return true;
            }
         }
      }
   }

   @Nullable
   public Team getTeam(Player var1) {
      PlayerRecord var2 = this.playerRecords.get(var1);
      return var2 != null ? var2.getTeam() : null;
   }
}
