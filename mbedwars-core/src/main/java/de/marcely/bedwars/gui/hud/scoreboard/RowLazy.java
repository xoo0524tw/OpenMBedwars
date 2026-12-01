package de.marcely.bedwars.gui.hud.scoreboard;

import de.marcely.bedwars.gui.hud.scoreboard.BaseLazy.ParseResult;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;
import de.marcely.bedwars.gui.arenas.RenderVariant;

public abstract class RowLazy implements BaseLazy<RowProcessed> {
   public static RowLazy create(String var0, int var1, RenderVariant var2, @Nullable Team var3) {
      ParseResult var4 = BaseLazy.parse(var0, var2);
      String var5 = RowProcessed.getResetPrefix(var1);
      return var4.isStatic() ? new RowLazy.StaticRow(RowProcessed.create(var4.getText(), var5, var2)) : new RowLazy.DynamicRow(var4.getText(), var5, var4.hasPapiPlaceholders(), var4.hasFrequentPlaceholders(), var4.hasArenaPlaceholders(), var3);
   }

   public static final class DynamicRow extends RowLazy implements de.marcely.bedwars.gui.hud.scoreboard.BaseLazy.Dynamic<RowProcessed> {
      private final String template;
      private final String resetColor;
      private final boolean hasPapiPlaceholders;
      private final boolean hasFrequentPlaceholders;
      private final boolean hasArenaPlaceholders;
      private final Team team;

      public RowProcessed resolveRow(PlayerScoreboardData var1) {
         return RowProcessed.create(this.resolvePlaceholders(var1), this.resetColor, var1.getRenderVariant());
      }

      @Override
      public RowProcessed resolve(PlayerScoreboardData var1) {
         return this.resolveRow(var1);
      }

      @Generated
      public DynamicRow(String var1, String var2, boolean var3, boolean var4, boolean var5, Team var6) {
         this.template = var1;
         this.resetColor = var2;
         this.hasPapiPlaceholders = var3;
         this.hasFrequentPlaceholders = var4;
         this.hasArenaPlaceholders = var5;
         this.team = var6;
      }

      @Generated
      public String getTemplate() {
         return this.template;
      }

      @Generated
      public String getResetColor() {
         return this.resetColor;
      }

      @Generated
      public boolean hasPapiPlaceholders() {
         return this.hasPapiPlaceholders;
      }

      @Generated
      public boolean hasFrequentPlaceholders() {
         return this.hasFrequentPlaceholders;
      }

      @Generated
      public boolean hasArenaPlaceholders() {
         return this.hasArenaPlaceholders;
      }

      @Generated
      public Team getTeam() {
         return this.team;
      }
   }

   public static final class StaticRow extends RowLazy implements de.marcely.bedwars.gui.hud.scoreboard.BaseLazy.Static<RowProcessed> {
      private final RowProcessed processed;

      public RowProcessed resolveRow(PlayerScoreboardData var1) {
         return this.processed;
      }

      @Override
      public RowProcessed resolve(PlayerScoreboardData var1) {
         return this.resolveRow(var1);
      }

      @Generated
      public StaticRow(RowProcessed var1) {
         this.processed = var1;
      }
   }
}
