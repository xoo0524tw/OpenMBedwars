package de.marcely.bedwars.gui.hud.scoreboard;

import de.marcely.bedwars.config.scoreboard.PreProcessScoreboardLayouts.ProcessedVariant;
import de.marcely.bedwars.api.arena.Team;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.compat.wrapper.Wrappers;
import de.marcely.bedwars.core.threading.RefreshTask;
import de.marcely.bedwars.gui.arenas.RenderVariant;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.nms.handler.VersionHandler20;

public final class ScoreboardRenderer {
   private final ProcessedVariant layoutVariant;
   private final Scoreboard scoreboard;
   private final Objective objective;
   private final PlayerScoreboardData playerData;
   private List<RowGame> allRows;
   private List<RowGame> frequentRows;
   private List<RowGame> dynamicRows;
   private int interferenceCount = 0;
   private boolean scoreboardApplied = false;

   private ScoreboardRenderer(ProcessedVariant var1, Scoreboard var2, Objective var3, PlayerScoreboardData var4) {
      this.layoutVariant = var1;
      this.scoreboard = var2;
      this.objective = var3;
      this.playerData = var4;
   }

   public static ScoreboardRenderer create(Scoreboard var0, PlayerScoreboardData var1, String var2) {
      RenderVariant var3 = var1.getRenderVariant();
      ProcessedVariant var4 = var1.getLayout().getPreProcessed().getVariant(var3);
      Objective var5 = var0.registerNewObjective(var2, "none");
      var5.setDisplaySlot(DisplaySlot.SIDEBAR);
      if (Version.getInfo().getMajorVersion() >= 20) {
         ((VersionHandler20)Version.getHandler()).hideObjectiveNumbers(var5);
      }

      ScoreboardRenderer var6 = new ScoreboardRenderer(var4, var0, var5, var1);
      var6.initRows();
      return var6;
   }

   public void refresh(RefreshTask var1) {
      String var2 = (String)this.layoutVariant.getTitleLazy().resolve(this.playerData);
      Wrappers.scoreboard().setDisplayName(this.objective, var2);
      switch (var1) {
         case ALL_PLACEHOLDERS:
            for (RowGame var6 : this.dynamicRows) {
               var6.refresh();
            }
            break;
         case FREQUENT_PLACEHOLDERS:
            for (RowGame var3 : this.frequentRows) {
               var3.refresh();
            }
      }

      this.ensureScoreboardActive();
   }

   private void initRows() {
      List<Team> var1 = this.playerData.getSortedTeams();
      int var2 = this.layoutVariant.getRowCount() + var1.size();
      this.allRows = new ArrayList<>(var2);
      this.frequentRows = new ArrayList<>(0);
      this.dynamicRows = new ArrayList<>(0);
      int var3 = Math.min(var2, 15);
      int var4 = this.layoutVariant.getTotalRows();

      for (RowLazy var8 : this.layoutVariant.getTopRows()) {
         this.addRow(var8, var3--);
      }

      for (Team var11 : var1) {
         this.addTeamRow(var11, var4++, var3--);
      }

      for (RowLazy var14 : this.layoutVariant.getBottomRows()) {
         this.addRow(var14, var3--);
      }
   }

   private void addTeamRow(Team var1, int var2, int var3) {
      this.addRow(RowLazy.create(this.playerData.getLayout().getEachTeamLine(), var2, this.playerData.getRenderVariant(), var1), var3);
   }

   private void addRow(RowLazy var1, int var2) {
      if (var2 >= 1) {
         this.registerRow(new RowGame(this.playerData, this.objective, this.scoreboard.registerNewTeam("line." + var2), var2, RowGame.getUniqueEntry(var2), var1));
      }
   }

   private void registerRow(RowGame var1) {
      RowLazy var2 = var1.getRowLazy();
      var1.init();
      var1.refresh();
      this.allRows.add(var1);
      if (var2.hasFrequentPlaceholders()) {
         this.frequentRows.add(var1);
      }

      if (var2.hasArenaPlaceholders() || var2.hasFrequentPlaceholders()) {
         this.dynamicRows.add(var1);
      }
   }

   private void ensureScoreboardActive() {
      if (!this.scoreboardApplied || this.playerData.getPlayer().getScoreboard() != this.scoreboard) {
         this.playerData.getPlayer().setScoreboard(this.scoreboard);
         this.scoreboardApplied = true;
         if (this.interferenceCount++ == 10) {
            Message.ofString(ChatColor.RED + "Detected plugin interference with a MBedwars arena scoreboard. Please report this to an admin!")
               .send(this.playerData.getPlayer());
         }
      }
   }
}
