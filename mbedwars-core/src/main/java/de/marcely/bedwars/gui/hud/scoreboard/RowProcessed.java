package de.marcely.bedwars.gui.hud.scoreboard;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Generated;
import org.bukkit.ChatColor;
import org.bukkit.scoreboard.Team;
import de.marcely.bedwars.compat.wrapper.Wrappers;
import de.marcely.bedwars.gui.arenas.RenderVariant;
import de.marcely.bedwars.util.ColorUtil;

public abstract class RowProcessed {
   private static final Pattern COLOR_CODE_PATTERN = Pattern.compile("§[a-fA-F0-9k-orK-OR]|§x(§[0-9a-fA-F]){6}");

   public abstract void applyToTeam(Team var1);

   @Nullable
   public abstract String getEntryOverride();

   public static String getResetPrefix(int var0) {
      return ColorUtil.CHAT_COLORS[var0] + ChatColor.RESET.toString();
   }

   public static RowProcessed create(String var0, String var1, RenderVariant var2) {
      de.marcely.bedwars.gui.arenas.RenderVariant.LineLimitMode var3 = var2.getLineLimitMode();
      int var4 = var3.getMaxLength();
      if (var2.hasFlag(de.marcely.bedwars.gui.arenas.RenderVariant.Flag.PLAYER_NO_HEX)) {
         var0 = ColorUtil.stripHexCodes(var0);
      }

      if (var3 != de.marcely.bedwars.gui.arenas.RenderVariant.LineLimitMode.MODERN && var3.measureLength(var0) > var4) {
         int var5 = findSplitIndex(var0, var3);
         String var6 = var0.substring(0, var5);
         String var7 = carryColorPrefix(var6, var0.substring(var5));
         if (var3 != de.marcely.bedwars.gui.arenas.RenderVariant.LineLimitMode.RESTRICTED_IGNORE_COLOR && var3 != de.marcely.bedwars.gui.arenas.RenderVariant.LineLimitMode.RESTRICTED && var3.measureLength(var7) > var4) {
            var7 = var1 + var7;
            var5 = findSplitIndex(var7, var3);
            String var8 = var7.substring(0, var5);
            String var9 = carryColorPrefix(var8, var7.substring(var5));
            if (var3.measureLength(var9) > var4) {
               var9 = var9.substring(0, var4 - 1);
            }

            return new RowProcessed.SplitRow(var6, var9, var8);
         } else {
            if (var3.measureLength(var7) > var4) {
               var7 = var7.substring(0, findSplitIndex(var7, var3));
            }

            return new RowProcessed.SplitRow(var6, var7, var1);
         }
      } else {
         return new RowProcessed.SimpleRow(var0);
      }
   }

   private static int findSplitIndex(String var0, de.marcely.bedwars.gui.arenas.RenderVariant.LineLimitMode var1) {
      if (var1 == de.marcely.bedwars.gui.arenas.RenderVariant.LineLimitMode.RESTRICTED_IGNORE_COLOR) {
         Matcher var8 = COLOR_CODE_PATTERN.matcher(var0);
         int var9 = 0;
         int var4 = 0;

         while (var8.find()) {
            int var5 = var8.start();
            int var6 = var8.end();
            int var7 = var5 - var4;
            if (var9 + var7 > var1.getMaxLength()) {
               return var4 + var1.getMaxLength() - var9;
            }

            var9 += var7;
            var4 = var6;
         }

         return Math.min(var4 + var1.getMaxLength() - var9, var0.length());
      } else {
         short var2 = 167;
         int var3 = var1.getMaxLength() - 1;

         while (var3 > 0 && (var0.charAt(var3) == 167 || var0.charAt(var3 - 1) == 167)) {
            var3--;
         }

         return var3 == 0 ? var1.getMaxLength() - 1 : var3 + 1;
      }
   }

   private static String carryColorPrefix(String var0, String var1) {
      return ColorUtil.startsWithColorCode(var1) ? var1 : ColorUtil.getLastColors(var0) + var1;
   }

   public static final class SplitRow extends RowProcessed {
      private final String prefix;
      private final String suffix;
      private final String entryOverride;

      @Override
      public void applyToTeam(Team var1) {
         Wrappers.scoreboard().setPrefix(var1, this.prefix);
         Wrappers.scoreboard().setSuffix(var1, this.suffix);
      }

      @Generated
      public SplitRow(String var1, String var2, String var3) {
         this.prefix = var1;
         this.suffix = var2;
         this.entryOverride = var3;
      }

      @Generated
      @Override
      public String getEntryOverride() {
         return this.entryOverride;
      }
   }

   public static final class SimpleRow extends RowProcessed {
      private final String prefix;

      @Override
      public void applyToTeam(Team var1) {
         Wrappers.scoreboard().setPrefix(var1, this.prefix);
      }

      @Nullable
      @Override
      public String getEntryOverride() {
         return null;
      }

      @Generated
      public SimpleRow(String var1) {
         this.prefix = var1;
      }
   }
}
