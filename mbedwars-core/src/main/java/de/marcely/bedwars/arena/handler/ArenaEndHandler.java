package de.marcely.bedwars.arena.handler;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.api.arena.RejoinPlayerCause;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaWinningTeamDetermineEvent;
import de.marcely.bedwars.api.event.arena.RoundEndEvent;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.api.player.DefaultPlayerStatSet;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.CommandException;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.economy.CoinsEvent;
import de.marcely.bedwars.hook.economy.CoinsHook;
import de.marcely.bedwars.hook.economy.Vault;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.network.http.SimplePlayerDTO;
import de.marcely.bedwars.arena.Arena;

public final class ArenaEndHandler {
   private final Arena arena;

   public boolean endRound(@Nullable Team var1) {
      if (this.arena.getStatus() != ArenaStatus.RUNNING) {
         return false;
      }

      ArenaPlayersHandler var2 = this.arena.getPlayersHandler();
      this.arena.setRoundStopTime(Instant.now());
      ArenaWinningTeamDetermineEvent var3 = new ArenaWinningTeamDetermineEvent(this.arena.getApiArena(), var1);
      Bukkit.getPluginManager().callEvent(var3);
      Team var4 = var3.getWinningTeam();
      RoundEndEvent var5 = new RoundEndEvent(
         this.arena.getApiArena(), var4, var2.getRecords().stream().collect(Collectors.toMap(PlayerRecord::getPlayer, PlayerRecord::getTeam)), this.arena.getQuitPlayerMemories().values()
      );
      Bukkit.getPluginManager().callEvent(var5);
      if (var4 != null) {
         ArrayList<SimplePlayerDTO> var6 = new ArrayList<>();
         var2.getRecords().stream().map(SimplePlayerDTO::fromRecord).forEach(var6::add);
         this.arena.getQuitPlayerMemories().values().stream().map(var1x -> SimplePlayerDTO.fromQuitMemory(var1x, this.arena)).forEach(var6::add);
         this.arena
            .broadcastMessage(
               Message.of(Messages.Team_Won)
                  .withPlaceholder("color", var4.getDisplayName())
                  .withPlaceholder("colorcode", "" + var4.getBungeeChatColor())
                  .withPlaceholder(
                     "players",
                     var6.stream()
                        .filter(var1x -> var1x.getTeam() == var4)
                        .<CharSequence>map(SimplePlayerDTO::getDisplayName)
                        .collect(Collectors.joining(", "))
                  )
            );
         var6.forEach(var2x -> this.rewardPlayer(var2x, var4));
      }

      this.arena.getQuitPlayerMemories().values().forEach(var0 -> {
         if (var0.getSoloRejoinTask() != null) {
            var0.getSoloRejoinTask().cancel();
         }
      });
      this.arena.stopAllSpecialItems();
      if (!var2.isEmpty()) {
         this.arena.setStatus(ArenaStatus.END_LOBBY);

         for (Player var7 : this.arena.getSpectators()) {
            if (var7.isOnline()) {
               QuitPlayerMemory var8 = (QuitPlayerMemory)this.arena.getQuitPlayerMemories().get(var7.getUniqueId());
               if (var8 != null) {
                  var2.rejoinPlayer(var7, RejoinPlayerCause.END_LOBBY, var8);
               }
            }
         }

         Location var12 = this.arena.getLobbyLocation().getIfLoaded();
         if (ConfigValue.endlobby_tptolobby) {
            for (Player var19 : var2.getAll()) {
               if (var12 != null) {
                  this.arena.teleport(var19, var12);
               }

               BukkitUtil.resetPlayer(var19);
               if (ConfigValue.tab_removenonplayers) {
                  this.arena.getSpectators().forEach(var1x -> Version.getHandler().showPlayer(var19, var1x));
               }
            }

            for (Player var20 : this.arena.getSpectators()) {
               if (var12 != null) {
                  this.arena.teleport(var20, var12);
               }

               var20.setFallDistance(0.0F);
               var20.setFlying(false);
               BukkitUtil.resetPlayer(var20);
            }
         }

         for (PlayerRecord var21 : var2.getRecords()) {
            Player var9 = var21.getPlayer();
            Team var10 = var21.getTeam();
            if (var4 != null) {
               if (var10 == var4) {
                  BukkitUtil.sendTitle(
                     var9,
                     Message.of(Messages.EndLobby_BigTitle_Win).withPlaceholder("teamcolor", "" + var4.getBungeeChatColor()).withPlaceholder("team", var4.getDisplayName()),
                     Message.of(Messages.EndLobby_SmallTitle_Win).withPlaceholder("teamcolor", "" + var4.getBungeeChatColor()).withPlaceholder("team", var4.getDisplayName()),
                     20,
                     ConfigValue.endlobby_countdown_time / 2 * 20,
                     20
                  );
               } else {
                  BukkitUtil.sendTitle(
                     var9,
                     Message.of(Messages.EndLobby_BigTitle_Lose).withPlaceholder("teamcolor", "" + var4.getBungeeChatColor()).withPlaceholder("team", var4.getDisplayName()),
                     Message.of(Messages.EndLobby_SmallTitle_Lose).withPlaceholder("teamcolor", "" + var4.getBungeeChatColor()).withPlaceholder("team", var4.getDisplayName()),
                     20,
                     ConfigValue.endlobby_countdown_time / 2 * 20,
                     20
                  );
               }
            } else {
               BukkitUtil.sendTitle(var9, Message.of(Messages.EndLobby_BigTitle_Nobody), Message.of(Messages.EndLobby_SmallTitle_Nobody), 20, ConfigValue.endlobby_countdown_time / 2 * 20, 20);
            }
         }

         if (var4 != null) {
            if (ConfigValue.endlobby_tptolobby && var12 != null) {
               spawnWinnerFireworks(var12);
            } else {
               for (Player var22 : var5.getWinners()) {
                  spawnWinnerFireworks(var22.getLocation());
               }
            }
         }

         if (ConfigValue.endlobby_flying && var12 != null) {
            boolean var17 = var12.getBlock().getRelative(0, -1, 0).getType() == Material.AIR;

            for (Player var25 : var2.getAll()) {
               var25.setAllowFlight(true);
               var25.setFlying(var17);
            }
         }

         for (Player var24 : var2.getAll()) {
            Service.playerStatsStorage.getOrLoad(var24.getUniqueId(), var1x -> {
               if (DefaultPlayerStatSet.PLAY_TIME.getValue(var1x).intValue() / 3600000 >= 5) {
                  Service.playerAchievementsStorage.getOrLoad(var24.getUniqueId(), var0x -> var0x.earn(DefaultPlayerAchievement.HIGH_PLAY_TIME));
               }

               if (DefaultPlayerStatSet.K_D.getValue(var1x).intValue() >= 5) {
                  Service.playerAchievementsStorage.getOrLoad(var24.getUniqueId(), var0x -> var0x.earn(DefaultPlayerAchievement.GOOD_KD));
               }
            });
         }
      } else {
         var2.kickAll(KickReason.GAME_END);
         this.arena.setStatus(ArenaStatus.RESETTING);
      }

      return true;
   }

   private void rewardPlayer(SimplePlayerDTO var1, Team var2) {
      Player var3 = var1.asBukkit();
      if (var1.getTeam() == var2) {
         this.updateEndStats(var1.getUniqueId(), var1.getPlayTime(), false);
         if (this.arena.isStatsEnabled() && ConfigValue.prize_enabled) {
            if (var3 == null) {
               for (String var12 : ConfigValue.prize_commands) {
                  this.dispatchPrizeCommand(var12, var1.getRealName(), var1.getUniqueId());
               }
            } else {
               Vault var4 = (Vault)Service.hookManager.getHook(Vault.class);
               Double var5 = var4 != null ? var4.getBalance(var3) : null;

               for (String var7 : ConfigValue.prize_commands) {
                  this.dispatchPrizeCommand(var7, var3.getName(), var3.getUniqueId());
               }

               if (var5 != null) {
                  double var16 = var4.getBalance(var3) - var5;
                  if (var16 > 0.0) {
                     Message.of(Messages.Win_Money).withPlaceholder("number", var16).send(var3);
                  }
               }
            }
         }

         if (this.arena.getRoundStartTime().plus(3L, ChronoUnit.MINUTES).isAfter(Instant.now())) {
            Service.playerAchievementsStorage.getOrLoad(var1.getUniqueId(), var0 -> var0.earn(DefaultPlayerAchievement.WIN_WITHIN_TIME));
         }

         if (this.arena.getTeamsHandler().getDestroyedBedTeams().contains(var2)) {
            Service.playerAchievementsStorage.getOrLoad(var1.getUniqueId(), var0 -> var0.earn(DefaultPlayerAchievement.WIN_WITHOUT_BED));
         }

         if (var3 != null) {
            for (CoinsHook var13 : Service.hookManager.getHooks(CoinsHook.class)) {
               var13.giveCoins(var3, CoinsEvent.WIN);
            }
         }
      } else {
         this.updateEndStats(var1.getUniqueId(), var1.getPlayTime(), true);
         if (var3 != null) {
            for (CoinsHook var14 : Service.hookManager.getHooks(CoinsHook.class)) {
               var14.giveCoins(var3, CoinsEvent.LOSE);
            }
         }

         if (this.arena.isStatsEnabled() && ConfigValue.prize_enabled) {
            for (String var15 : ConfigValue.prize_loser_commands) {
               this.dispatchPrizeCommand(var15, var1.getRealName(), var1.getUniqueId());
            }
         }
      }
   }

   private void dispatchPrizeCommand(String var1, String var2, UUID var3) {
      try {
         Bukkit.dispatchCommand(Bukkit.getConsoleSender(), PlaceholderReplacer.of(var1).set("name", var2).set("uuid", var3::toString).done());
      } catch (CommandException var5) {
         Console.warn(
            "Failed to run dispatch prize command \""
               + var1
               + "\". It is possible the server is shutting down, and the plugin that registered this command has already been disabled. If this is the case, you can ignore this warning."
         );
      }
   }

   private void updateEndStats(UUID var1, Duration var2, boolean var3) {
      Service.playerStatsStorage.getOrLoad(var1, var3x -> {
         if (var3) {
            DefaultPlayerStatSet.WIN_STREAK.setValue(var3x, 0);
            DefaultPlayerStatSet.LOSES.addValue(var3x, 1);
            if (ConfigValue.stats_antiabuse_enabled) {
               Service.playerPropertiesStorage.getOrLoad(var1, var0x -> var0x.remove("bedwars:anti_stats_abuse_wins_count"));
            }
         } else {
            Runnable var4 = () -> {
               int var1xx = DefaultPlayerStatSet.WIN_STREAK.getValue(var3x).intValue();
               int var2xx = DefaultPlayerStatSet.TOP_WIN_STREAK.getValue(var3x).intValue();
               if (var1xx >= var2xx) {
                  DefaultPlayerStatSet.TOP_WIN_STREAK.setValue(var3x, var1xx + 1);
               }

               DefaultPlayerStatSet.WIN_STREAK.addValue(var3x, 1);
               DefaultPlayerStatSet.WINS.addValue(var3x, 1);
            };
            if (!ConfigValue.stats_antiabuse_enabled) {
               var4.run();
            } else if (var2.toMinutes() >= ConfigValue.stats_antiabuse_count_round_min_duration) {
               var4.run();
               Service.playerPropertiesStorage.getOrLoad(var1, var0x -> var0x.remove("bedwars:anti_stats_abuse_wins_count"));
            } else {
               Service.playerPropertiesStorage.getOrLoad(var1, var2xx -> {
                  int var3xx = var2xx.getInt("bedwars:anti_stats_abuse_wins_count").orElse(0) + 1;
                  var2xx.set("bedwars:anti_stats_abuse_wins_count", var3xx);
                  if (var3xx < ConfigValue.stats_antiabuse_count_wins_count) {
                     var4.run();
                  } else {
                     RemotePlayer var4x = RemoteAPI.get().getOnlinePlayer(var1);
                     if (var4x != null) {
                        Message.of(Messages.AntiAbuse_StatsNotCounted).send(var4x);
                     }
                  }
               });
            }
         }

         Service.playerAchievementsStorage.getOrLoad(var1, var1xx -> var1xx.earn(var3 ? DefaultPlayerAchievement.LOSE_ROUND : DefaultPlayerAchievement.WIN_ROUND));
         if (DefaultPlayerStatSet.WINS.getValue(var3x).intValue() >= 100) {
            Service.playerAchievementsStorage.getOrLoad(var1, var0x -> var0x.earn(DefaultPlayerAchievement.WIN_100_ROUNDS));
         }

         var3x.save();
      });
   }

   private static void spawnWinnerFireworks(Location var0) {
      Consumer<Location> var1 = var0x -> {
         Firework var1x = (Firework)var0x.getWorld().spawnEntity(var0x, BukkitUtil.FIREWORK_ROCKET_ENTITY_TYPE);
         FireworkMeta var2x = var1x.getFireworkMeta();
         var2x.addEffect(BukkitUtil.randomFireworkEffect());
         var1x.setFireworkMeta(var2x);
      };
      var0 = var0.clone();
      var1.accept(var0.add(1.0, 0.0, 0.0));
      var1.accept(var0.add(-2.0, 0.0, 0.0));
      var1.accept(var0.add(1.0, 0.0, 1.0));
      var1.accept(var0.add(0.0, 0.0, -2.0));
   }

   @Generated
   public ArenaEndHandler(Arena var1) {
      this.arena = var1;
   }
}
