package de.marcely.bedwars.config.game;

import de.marcely.bedwars.tools.YamlConfigurationDescriptor;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import de.marcely.bedwars.config.legacy.OldHologramConfig;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.util.io.IOUtil;

public final class HologramLinesConfig {
   public static final List<Message> STATS_HOLOGRAM_LINES = new ArrayList<>();
   public static final List<Message> RANKING_HOLOGRAM_LINES = new ArrayList<>();

   public static void load() {
      if (!Files.hologramLinesFile.exists()) {
         if (Files.legacyStatsHologramLinesFile.exists() || Files.legacyRankingLinesFile.exists()) {
            OldHologramConfig.migrate();
            save();
            return;
         }

         IOUtil.saveResource("defaults/configs/hologram-lines.yml", Files.hologramLinesFile);
      }

      YamlConfiguration var0 = new YamlConfiguration();

      try {
         BufferedReader var1 = java.nio.file.Files.newBufferedReader(Files.hologramLinesFile.toPath(), StandardCharsets.UTF_8);

         try {
            var0.load(var1);
         } catch (Throwable var5) {
            if (var1 != null) {
               try {
                  var1.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }
            }

            throw var5;
         }

         if (var1 != null) {
            var1.close();
         }
      } catch (Exception var6) {
         var6.printStackTrace();
         return;
      }

      loadLines("stats-hologram-lines", var0, STATS_HOLOGRAM_LINES);
      loadLines("ranking-hologram-lines", var0, RANKING_HOLOGRAM_LINES);
   }

   private static void loadLines(String var0, FileConfiguration var1, List<Message> var2) {
      List<String> var3 = var1.getStringList(var0);
      if (var3 != null) {
         var2.clear();

         for (String var5 : var3) {
            var2.add(Message.ofString(var5));
         }
      } else {
         Console.warnConfig("Missing Config '" + var0 + "'", "Hologram-Lines");
      }
   }

   public static void save() {
      YamlConfigurationDescriptor var0 = new YamlConfigurationDescriptor();
      var0.addComment("########################");
      var0.addComment("# Visit the wiki page for further info: https://s.marcely.de/mbww9");
      var0.addComment("########################");
      var0.addEmptyLine();
      var0.addEmptyLine();
      var0.addComment("The hologram lines that will appear with the Stats Hologram");
      var0.addComment("They are per player and display the stats of the person looking at it");
      var0.addComment("You may create one using the command: /bw spawn statsholo");
      var0.set("stats-hologram-lines", serializeLines(STATS_HOLOGRAM_LINES));
      var0.addEmptyLine();
      var0.addComment("The hologram lines that will appear with the Ranking Statue");
      var0.addComment("They will display an armor stand of a player that sits at a given position of the leaderboard");
      var0.addComment("You may create one using the command: /bw spawn rankingstatue");
      var0.set("ranking-hologram-lines", serializeLines(RANKING_HOLOGRAM_LINES));

      try {
         BufferedWriter var1 = java.nio.file.Files.newBufferedWriter(Files.hologramLinesFile.toPath(), StandardCharsets.UTF_8);

         try {
            var1.write(var0.saveToString());
         } catch (Throwable var5) {
            if (var1 != null) {
               try {
                  var1.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }
            }

            throw var5;
         }

         if (var1 != null) {
            var1.close();
         }
      } catch (IOException var6) {
         var6.printStackTrace();
      }
   }

   private static List<String> serializeLines(List<Message> var0) {
      return var0.stream().<String>map(Message::getInputString).collect(Collectors.toList());
   }
}
