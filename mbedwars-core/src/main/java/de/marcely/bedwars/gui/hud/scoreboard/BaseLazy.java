package de.marcely.bedwars.gui.hud.scoreboard;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import java.util.regex.Pattern;
import lombok.Generated;
import de.marcely.bedwars.gui.arenas.RenderVariant;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.util.StringUtil;

public interface BaseLazy<R> {
   Pattern ARENA_PLACEHOLDER_PATTERN = Pattern.compile("\\{[a-z:-]+\\}");

   boolean hasFrequentPlaceholders();

   boolean hasArenaPlaceholders();

   R resolve(PlayerScoreboardData var1);

   static BaseLazy.ParseResult parse(String var0, RenderVariant var1) {
      var0 = Message.ofString(var0).done(var1.getLocale());
      String var2 = var0.toLowerCase();
      boolean var3 = ARENA_PLACEHOLDER_PATTERN.matcher(var0).find();
      boolean var4 = StringUtil.containsPlaceholder(var0);
      boolean var5 = var2.contains("{countdown}") || var2.contains("{running-time}");
      boolean var6 = var4 || var5;
      boolean var7;
      if (!var3 && !var6) {
         if (StringUtil.remove(var0, ' ').isEmpty()) {
            var0 = " ";
         }

         var7 = true;
      } else {
         var7 = false;
      }

      return new BaseLazy.ParseResult(var0, var7, var4, var6, var3);
   }

   interface Dynamic<R> extends BaseLazy<R> {
      String getTemplate();

      boolean hasPapiPlaceholders();

      @Override
      boolean hasArenaPlaceholders();

      @Nullable
      Team getTeam();

      default String resolvePlaceholders(PlayerScoreboardData var1) {
         String var2 = this.getTemplate();
         if (this.hasArenaPlaceholders()) {
            var2 = var1.replacePlaceholders(var2, this.getTeam());
         }

         if (this.hasPapiPlaceholders()) {
            var2 = Helper.get().replacePAPIPlaceholders(var2, var1.getPlayer());
         }

         return StringUtil.remove(var2, ' ').isEmpty() ? " " : var2;
      }
   }

   interface Static<R> extends BaseLazy<R> {
      @Override
      default boolean hasFrequentPlaceholders() {
         return false;
      }

      @Override
      default boolean hasArenaPlaceholders() {
         return false;
      }
   }

   final class ParseResult {
      private final String text;
      private final boolean isStatic;
      private final boolean hasPapiPlaceholders;
      private final boolean hasFrequentPlaceholders;
      private final boolean hasArenaPlaceholders;

      @Generated
      public String getText() {
         return this.text;
      }

      @Generated
      public boolean isStatic() {
         return this.isStatic;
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
      public ParseResult(String var1, boolean var2, boolean var3, boolean var4, boolean var5) {
         this.text = var1;
         this.isStatic = var2;
         this.hasPapiPlaceholders = var3;
         this.hasFrequentPlaceholders = var4;
         this.hasArenaPlaceholders = var5;
      }
   }
}
