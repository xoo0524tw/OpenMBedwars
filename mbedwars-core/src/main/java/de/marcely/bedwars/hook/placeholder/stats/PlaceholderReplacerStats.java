package de.marcely.bedwars.hook.placeholder.stats;

import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Locale;
import java.util.Optional;
import java.util.function.UnaryOperator;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;

public class PlaceholderReplacerStats {
   public static UnaryOperator<String> createReplacer(@Nullable PlayerStats var0) {
      return var1 -> resolveStat(var0, var1, var1);
   }

   public static UnaryOperator<String> createPrefixedReplacer(@Nullable PlayerStats var0) {
      return var1 -> {
         boolean var2 = false;
         if (!var1.startsWith("stats:")) {
            if (!var1.startsWith("gstats:")) {
               return var1;
            }

            var2 = true;
         }

         String var3 = var1;
         PlayerStats var4;
         if (var2) {
            var1 = StringUtil.replaceFirst(var1, "gstats:", "");
            var4 = var0 != null ? var0.getInternalGameStats() : null;
         } else {
            var1 = StringUtil.replaceFirst(var1, "stats:", "");
            var4 = var0;
         }

         return resolveStat(var4, var1, var3);
      };
   }

   private static String resolveStat(@Nullable PlayerStats var0, String var1, String var2) {
      Optional var3 = findStatSet(var1);
      if (!var3.isPresent()) {
         return PlaceholderReplacer.DEFAULT_FALLBACK.apply(var2);
      } else {
         return var0 == null ? "/" : ((PlayerStatSet)var3.get()).getDisplayedValue(var0);
      }
   }

   private static Optional<PlayerStatSet> findStatSet(String var0) {
      Optional var1 = Registry.PLAYER_STAT_SET.get(var0);
      if (var1.isPresent()) {
         return var1;
      }

      var1 = Registry.PLAYER_STAT_SET.get("bedwars:" + var0);
      if (var1.isPresent()) {
         return var1;
      }

      String var2 = var0.toLowerCase(Locale.ENGLISH);
      return Registry.PLAYER_STAT_SET.getValues().stream().filter(var1x -> {
         String var2x = StringUtil.remove(StringUtil.replaceFirst(var1x.getId(), "bedwars:", ""), '_');
         return var2x.equals(var2);
      }).findAny();
   }
}
