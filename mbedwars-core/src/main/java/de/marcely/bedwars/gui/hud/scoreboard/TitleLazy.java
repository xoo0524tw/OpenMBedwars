package de.marcely.bedwars.gui.hud.scoreboard;

import de.marcely.bedwars.gui.hud.scoreboard.BaseLazy.ParseResult;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;
import de.marcely.bedwars.gui.arenas.RenderVariant;

public abstract class TitleLazy implements BaseLazy<String> {
   public static TitleLazy create(String var0, RenderVariant var1) {
      ParseResult var2 = BaseLazy.parse(var0, var1);
      return var2.isStatic() ? new TitleLazy.StaticTitle(truncateTitle(var2.getText(), var1)) : new TitleLazy.DynamicTitle(var2.getText(), var2.hasPapiPlaceholders(), var2.hasFrequentPlaceholders(), var2.hasArenaPlaceholders());
   }

   private static String truncateTitle(String var0, RenderVariant var1) {
      de.marcely.bedwars.gui.arenas.RenderVariant.LineLimitMode var2 = var1.getLineLimitMode();
      if (var2 != de.marcely.bedwars.gui.arenas.RenderVariant.LineLimitMode.MODERN && var2.measureLength(var0) > var2.getMaxLength() * 2) {
         var0 = var0.substring(0, var2.getMaxLength() * 2);
      }

      return var0;
   }

   public static final class DynamicTitle extends TitleLazy implements de.marcely.bedwars.gui.hud.scoreboard.BaseLazy.Dynamic<String> {
      private final String template;
      private final boolean hasPapiPlaceholders;
      private final boolean hasFrequentPlaceholders;
      private final boolean hasArenaPlaceholders;

      @Nullable
      public Team getTeam() {
         return null;
      }

      public String resolveTitle(PlayerScoreboardData var1) {
         return TitleLazy.truncateTitle(this.resolvePlaceholders(var1), var1.getRenderVariant());
      }

      @Override
      public String resolve(PlayerScoreboardData var1) {
         return this.resolveTitle(var1);
      }

      @Generated
      public DynamicTitle(String var1, boolean var2, boolean var3, boolean var4) {
         this.template = var1;
         this.hasPapiPlaceholders = var2;
         this.hasFrequentPlaceholders = var3;
         this.hasArenaPlaceholders = var4;
      }

      @Generated
      public String getTemplate() {
         return this.template;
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
   }

   public static final class StaticTitle extends TitleLazy implements de.marcely.bedwars.gui.hud.scoreboard.BaseLazy.Static<String> {
      private final String title;

      public String resolveTitle(PlayerScoreboardData var1) {
         return this.title;
      }

      @Override
      public String resolve(PlayerScoreboardData var1) {
         return this.resolveTitle(var1);
      }

      @Generated
      public StaticTitle(String var1) {
         this.title = var1;
      }
   }
}
