package de.marcely.bedwars.config.legacy;

import java.util.List;
import de.marcely.bedwars.config.game.HologramLinesConfig;
import de.marcely.bedwars.config.LegacyConfigLoader;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.util.StringUtil;

@Deprecated
public final class OldHologramConfig {
   public static void migrate() {
      LegacyConfigLoader var0 = new LegacyConfigLoader(Files.legacyStatsHologramLinesFile);
      LegacyConfigLoader var1 = new LegacyConfigLoader(Files.legacyRankingLinesFile);
      migrateLines(var0, HologramLinesConfig.STATS_HOLOGRAM_LINES);
      migrateLines(var1, HologramLinesConfig.RANKING_HOLOGRAM_LINES);
   }

   private static void migrateLines(LegacyConfigLoader var0, List<Message> var1) {
      if (var0.exists()) {
         var0.load();
         var1.clear();

         for (String var3 : var0.values()) {
            if (!StringUtil.remove(var3, ' ').startsWith("#")) {
               var1.add(Message.ofString(!var3.isEmpty() ? var3 : " "));
            }
         }

         var0.deleteFile();
      }
   }
}
