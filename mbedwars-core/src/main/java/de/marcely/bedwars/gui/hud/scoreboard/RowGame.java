package de.marcely.bedwars.gui.hud.scoreboard;

import lombok.Generated;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Team;
import de.marcely.bedwars.util.ColorUtil;

public final class RowGame {
   private final PlayerScoreboardData playerData;
   private final Objective objective;
   private final Team team;
   private final int scoreValue;
   private final String initialEntry;
   private final RowLazy rowLazy;
   private Score score;

   public void init() {
      String var1 = this.initialEntry;
      this.team.addEntry(var1);
      this.score = this.objective.getScore(var1);
      this.score.setScore(this.scoreValue);
   }

   public void refresh() {
      RowProcessed var1 = (RowProcessed)this.rowLazy.resolve(this.playerData);
      var1.applyToTeam(this.team);
      if (var1.getEntryOverride() != null) {
         this.updateEntry(var1.getEntryOverride());
      }
   }

   private void updateEntry(String var1) {
      if (!this.score.getEntry().equals(var1)) {
         this.objective.getScoreboard().resetScores(this.score.getEntry());
         this.team.addEntry(var1);
         this.score = this.objective.getScore(var1);
         this.score.setScore(this.scoreValue);
      }
   }

   public static String getUniqueEntry(int var0) {
      return ColorUtil.CHAT_COLORS[var0].toString();
   }

   @Generated
   public RowGame(PlayerScoreboardData var1, Objective var2, Team var3, int var4, String var5, RowLazy var6) {
      this.playerData = var1;
      this.objective = var2;
      this.team = var3;
      this.scoreValue = var4;
      this.initialEntry = var5;
      this.rowLazy = var6;
   }

   @Generated
   public RowLazy getRowLazy() {
      return this.rowLazy;
   }
}
