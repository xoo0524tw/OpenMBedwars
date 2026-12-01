package de.marcely.bedwars.arena.loop;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.event.arena.ArenaPreparingStartEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.gui.hud.BeautifulExpBar;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.arena.Arena;

public final class LobbyGameLoop {
   private final ArenaGameLoop gameLoop;
   private int waitingMessageTicks = 0;
   public boolean endStatsShown = false;

   public LobbyGameLoop(ArenaGameLoop var1) {
      this.gameLoop = var1;
   }

   public void tickLobby(int var1) {
      Arena var2 = this.gameLoop.getArena();
      var2.getLobbyHotbarHandler().tick();
      if (var2.getPlayersCount() < var2.getMinPlayers()) {
         this.waitingMessageTicks++;
         if (this.waitingMessageTicks >= 21) {
            var2.broadcastMessage(Message.of(Messages.Lobby_Waiting).withPlaceholder("amount", "" + (var2.getMinPlayers() - var2.getPlayersCount())));
            this.waitingMessageTicks = 0;
         }
      }

      if (var2.getExpBar() == null) {
         this.sendCountdownTitle(-30, 50);
      } else {
         if (var1 > ConfigValue.auto_shorten_countdown_time
            && (float)var2.getPlayersCount() / var2.getMaxPlayers() * 100.0F >= ConfigValue.auto_shorten_countdown_percent) {
            var2.broadcastMessage(Message.of(Messages.Lobby_Enough));
            var2.broadcastMessage(Message.of(Messages.Countdown_Changed).withPlaceholder("number", ConfigValue.auto_shorten_countdown_time));
            this.setCountdownSeconds(ConfigValue.auto_shorten_countdown_time, false);
         }

         if (var2.getRegenerationType() != RegenerationType.VOTING) {
            this.sendCountdownTitle(Math.max(0, var1));
         }

         if ((var1 <= 30 && var1 % 30 == 0 || var1 == 20 || var1 == 10 || var1 <= 5) && var1 >= 1) {
            if (var2.getRegenerationType() != RegenerationType.VOTING) {
               var2.broadcastMessage(Message.of(Messages.Countdown_Counting).withPlaceholder("number", "" + var1));
            } else {
               var2.broadcastMessage(Message.of(Messages.Countdown_Voting_Counting).withPlaceholder("number", "" + var1));
            }

            var2.broadcast(Sounds.COUNTDOWN_COUNTING);
         }

         if (ConfigValue.lobby_printmapinfo_enabled
            && var1 == Math.max(0, ConfigValue.lobby_printmapinfo_time)
            && var2.getRegenerationType() != RegenerationType.VOTING) {
            for (String var4 : ConfigValue.lobby_printmapinfo_lines) {
               var2.broadcastMessage(
                  Message.ofString(var4)
                     .withPlaceholder("arena", var2.getDisplayName())
                     .withPlaceholder("madeby", var2.getDisplayedAuthors())
                     .withPlaceholder("teams", "" + var2.getTeamsHandler().getEnabledTeams().size())
                     .withPlaceholder("players", "" + var2.getPlayersCount())
                     .withPlaceholder("maxplayers", "" + var2.getMaxPlayers())
                     .withPlaceholder("teamsize", "" + var2.getPlayersPerTeam())
                     .withPlaceholder("^#", " ")
               );
            }
         }

         if (var1 <= 0) {
            ArenaPreparingStartEvent var5 = new ArenaPreparingStartEvent(var2.getApiArena());
            Bukkit.getPluginManager().callEvent(var5);
            if (var5.getCountdown() > 0) {
               this.setCountdownSeconds(var5.getCountdown(), true);
               return;
            }

            var2.setExpBar((BeautifulExpBar)null);
            if (var2.getRegenerationType() == RegenerationType.VOTING) {
               var2.getVotingHandler().concludeVoting();
            } else {
               var2.setStatus(ArenaStatus.RUNNING);
            }
         }
      }
   }

   public void tickEndLobby(int var1) {
      Arena var2 = this.gameLoop.getArena();
      if (ConfigValue.endlobby_show_kick_time) {
         for (Player var4 : var2.getPlayersHandler().getAll()) {
            if ((var1 > 30 || var1 % 30 != 0) && var1 != 20 && var1 != 10 && (var1 > 5 || var1 < 1)) {
               if (var1 == 0) {
                  Sounds.COUNTDOWN_DONECOUNTING.play(var4);
               }
            } else {
               Message.of(Messages.EndLobby_Counting).withPlaceholder("number", "" + var1).send(var4);
               Sounds.COUNTDOWN_COUNTING.play(var4);
            }
         }
      }

      if (var1 <= 0) {
         var2.getPlayersHandler().kickAll(KickReason.GAME_END);
      } else if (var2.getPlayersHandler().isEmpty()) {
         var2.setStatus(ArenaStatus.RESETTING);
         var2.setExpBar((BeautifulExpBar)null);
      } else if (var1 <= ConfigValue.endlobby_countdown_time / 100.0 * 70.0 && !this.endStatsShown) {
         this.endStatsShown = true;
         if (ConfigValue.lobby_endstats_enabled) {
            SubCommand var6 = Service.baseCommandExecutor.getCommandsCollection().getCommand("stats");
            if (var6 != null) {
               for (Player var5 : var2.getPlayersHandler().getAll()) {
                  var6.getHandler().onFire(var5, "/mbedwars stats", new String[0]);
               }
            }
         }
      }
   }

   public void setCountdownSeconds(double var1) {
      this.setCountdownSeconds(var1, true);
   }

   public void sendCountdownTitle(int var1) {
      this.sendCountdownTitle(var1, ConfigValue.lobby_countdowntitles_stay);
   }

   public void sendCountdownTitle(int var1, int var2) {
      String var3 = (String)ConfigValue.lobby_countdowntitles.get(var1);
      if (var3 != null) {
         String[] var4 = StringUtil.splitNewlines(this.replacePlaceholders(var3));
         if (var4.length != 0 && !var4[0].isEmpty()) {
            String var5 = var4[0];
            String var6 = var4.length > 1 ? var4[1] : "";
            this.gameLoop.getArena().broadcastTitle(Message.ofString(var5), Message.ofString(var6), ConfigValue.lobby_countdowntitles_fadein, var2, ConfigValue.lobby_countdowntitles_fadeout);
         }
      }
   }

   public void setCountdownSeconds(double var1, boolean var3) {
      Arena var4 = this.gameLoop.getArena();
      if (var4.getExpBar() == null) {
         var4.setExpBar(new BeautifulExpBar(100.0));
      }

      this.gameLoop.lastExpBarSeconds = (int)var1;
      var4.getExpBar().setValue(var1, var3);
   }

   private String replacePlaceholders(String var1) {
      Arena var2 = this.gameLoop.getArena();
      return PlaceholderReplacer.of(var1)
         .set("arena", var2::getDisplayName)
         .set("madeby", var2::getDisplayedAuthors)
         .set("teams", () -> "" + var2.getTeamsHandler().getEnabledTeams().size())
         .set("players", () -> "" + var2.getPlayersCount())
         .set("maxplayers", () -> "" + var2.getMaxPlayers())
         .set("teamsize", () -> "" + var2.getPlayersPerTeam())
         .done();
   }
}
