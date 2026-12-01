package de.marcely.bedwars.config.scoreboard;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.picker.condition.ArenaCondition;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.List;
import lombok.Generated;

public final class ScoreboardLayout {
   private final String title;
   private final List<String> topLines;
   @Nullable
   private final String eachTeamLine;
   private final List<String> bottomLines;
   private final String conditionString;
   private final ArenaCondition condition;
   private final PreProcessScoreboardLayouts preProcessed = PreProcessScoreboardLayouts.of(this);

   public boolean matchesArena(Arena var1) {
      return this.condition == null ? true : this.condition.check(var1);
   }

   @Generated
   public ScoreboardLayout(String var1, List<String> var2, @Nullable String var3, List<String> var4, String var5, ArenaCondition var6) {
      this.title = var1;
      this.topLines = var2;
      this.eachTeamLine = var3;
      this.bottomLines = var4;
      this.conditionString = var5;
      this.condition = var6;
   }

   @Generated
   public String getTitle() {
      return this.title;
   }

   @Generated
   public List<String> getTopLines() {
      return this.topLines;
   }

   @Nullable
   @Generated
   public String getEachTeamLine() {
      return this.eachTeamLine;
   }

   @Generated
   public List<String> getBottomLines() {
      return this.bottomLines;
   }

   @Generated
   public String getConditionString() {
      return this.conditionString;
   }

   @Generated
   public ArenaCondition getCondition() {
      return this.condition;
   }

   @Generated
   public PreProcessScoreboardLayouts getPreProcessed() {
      return this.preProcessed;
   }
}
