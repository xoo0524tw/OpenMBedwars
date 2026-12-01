package de.marcely.bedwars.gui.hud.scoreboard;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import lombok.Generated;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.scoreboard.ScoreboardLayout;
import de.marcely.bedwars.gui.arenas.RenderVariant;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.hook.placeholder.stats.PlaceholderReplacerStats;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;

public final class PlayerScoreboardData {
   private final Player player;
   private final Supplier<Team> teamSupplier;
   private final Arena arena;
   private final ScoreboardType type;
   private final ScoreboardLayout layout;
   private final RenderVariant renderVariant;
   @Nullable
   private PlayerStats stats = null;
   private ScoreboardRenderer renderer = null;

   public boolean isReady() {
      return this.stats != null && this.renderer != null;
   }

   public boolean hasStats() {
      return this.stats != null;
   }

   public List<Team> getSortedTeams() {
      if (this.layout.getEachTeamLine() == null) {
         return Collections.emptyList();
      }

      Team[] var1 = (Team[])Util.sortByOrder(this.arena.getTeamsHandler().getEnabledTeams(), ConfigValue.eachteam_sortation, Team.class);
      return Arrays.stream(var1)
         .filter(var1x -> ConfigValue.scoreboard_ingame_display_emptyteams || !this.arena.getPlayersHandler().getPlayersInTeam(var1x).isEmpty())
         .collect(Collectors.toList());
   }

   public String replacePlaceholders(String var1, @Nullable Team var2) {
      PlaceholderReplacer var3 = this.createPlaceholderReplacer(var1);
      if (var2 != null) {
         var3.set("color", () -> String.valueOf(var2.getBungeeChatColor()))
            .set("name", () -> var2.getDisplayName(this.player))
            .set("playersinteam", () -> String.valueOf(this.arena.getPlayersHandler().getActivePlayersInTeamCount(var2)))
            .set("heart", () -> this.formatTeamHeart(var2))
            .set("firstletter", var2.getInitials())
            .set("team-indicator", () -> var2 == this.teamSupplier.get() ? Message.ofString(ConfigValue.scoreboard_team_indicator_placeholder).done(this.player) : "");
      }

      return var3.done();
   }

   private PlaceholderReplacer createPlaceholderReplacer(String var1) {
      PlaceholderReplacer var2 = PlaceholderReplacer.of(var1);
      var2.set("arena", this.arena::getDisplayName)
         .set("players", () -> String.valueOf(this.arena.getPlayersCount()))
         .set("maxplayers", () -> String.valueOf(this.arena.getMaxPlayers()))
         .set("teams", () -> String.valueOf(this.arena.getTeamsHandler().getEnabledTeams().size()))
         .set("maxplayersinteam", () -> String.valueOf(this.arena.getPlayersPerTeam()))
         .set("date", StringUtil::formatCurrentDate)
         .set("ip", ConfigValue.ip_display)
         .set("server:onlineplayers", () -> StringUtil.formatNumber(Bukkit.getOnlinePlayers().size()))
         .set("plugin:version", MBedwars::getVersion)
         .fallback(PlaceholderReplacerStats.createPrefixedReplacer(this.stats));
      if (this.arena.getStatus() == ArenaStatus.RUNNING || this.arena.getStatus() == ArenaStatus.END_LOBBY) {
         Team var3 = this.teamSupplier.get();
         var2.set("teamsleft", this::formatTeamsLeft)
            .set("team", () -> var3 != null ? var3.getDisplayName() : Message.of(Messages.Spectator).done(this.player))
            .set("teamcolor", () -> var3 != null ? String.valueOf(var3.getBungeeChatColor()) : String.valueOf(ChatColor.BOLD))
            .set("bedstate", () -> {
               if (var3 != null) {
                  return this.arena.getTeamsHandler().getDestroyedBedTeams().contains(var3) ? Message.of(Messages.Scoreboard_BedState_Destroyed).done(this.player) : Message.of(Messages.Scoreboard_BedState_Alive).done(this.player);
               } else {
                  return "?";
               }
            })
            .set("countdown", () -> !this.arena.hasTimer() ? "∞" : this.formatDuration(this.arena.getRemainingTime()))
            .set("running-time", () -> {
               Duration var1x = this.arena.getApiArena().getRunningTime();
               return this.formatDuration((int)(var1x != null ? var1x.getSeconds() : 0L));
            });
      }

      return var2;
   }

   public String formatMessage(String var1) {
      return Message.ofString(var1).done(this.player);
   }

   private String formatDuration(int var1) {
      int var2 = var1 / 60;
      String var3 = String.valueOf(var1 - var2 * 60);
      if (var3.length() == 1) {
         var3 = "0" + var3;
      }

      return var2 + ":" + var3;
   }

   private String formatTeamHeart(Team var1) {
      int var3 = this.arena.getPlayersHandler().getActivePlayersInTeamCount(var1);
      String var2;
      if (this.arena.getTeamsHandler().isBedDestroyed(var1)) {
         var2 = var3 > 0 ? ConfigValue.scoreboard_heart_bed_gone : ConfigValue.scoreboard_heart_dead;
      } else {
         var2 = ConfigValue.scoreboard_heart_alive;
      }

      return Message.ofString(var2).withPlaceholder("playersremaining", var3).done(this.player);
   }

   private String formatTeamsLeft() {
      StringBuilder var1 = new StringBuilder();

      for (Team var3 : this.arena.getTeamsHandler().getEnabledTeams()) {
         int var5 = this.arena.getPlayersHandler().getActivePlayersInTeamCount(var3);
         String var4;
         if (!this.arena.getTeamsHandler().isBedDestroyed(var3)) {
            var4 = var5 > 0 ? ConfigValue.scoreboard_ingame_teamsleft_bed_gone : ConfigValue.scoreboard_ingame_teamsleft_dead;
         } else {
            var4 = ConfigValue.scoreboard_ingame_teamsleft;
         }

         var1.append(
            PlaceholderReplacer.of(var4)
               .set("team", () -> var3.getDisplayName(this.player))
               .set("teamcolor", () -> String.valueOf(var3.getBungeeChatColor()))
               .set("playersremaining", () -> String.valueOf(var5))
               .done()
         );
      }

      return var1.toString();
   }

   @Generated
   public Player getPlayer() {
      return this.player;
   }

   @Generated
   public Supplier<Team> getTeamSupplier() {
      return this.teamSupplier;
   }

   @Generated
   public Arena getArena() {
      return this.arena;
   }

   @Generated
   public ScoreboardType getType() {
      return this.type;
   }

   @Generated
   public ScoreboardLayout getLayout() {
      return this.layout;
   }

   @Generated
   public RenderVariant getRenderVariant() {
      return this.renderVariant;
   }

   @Nullable
   @Generated
   public PlayerStats getStats() {
      return this.stats;
   }

   @Generated
   public ScoreboardRenderer getRenderer() {
      return this.renderer;
   }

   @Generated
   public PlayerScoreboardData(Player var1, Supplier<Team> var2, Arena var3, ScoreboardType var4, ScoreboardLayout var5, RenderVariant var6) {
      this.player = var1;
      this.teamSupplier = var2;
      this.arena = var3;
      this.type = var4;
      this.layout = var5;
      this.renderVariant = var6;
   }

   @Generated
   public void setStats(@Nullable PlayerStats var1) {
      this.stats = var1;
   }

   @Generated
   public void setRenderer(ScoreboardRenderer var1) {
      this.renderer = var1;
   }
}
