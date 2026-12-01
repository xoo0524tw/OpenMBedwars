package de.marcely.bedwars.config.scoreboard;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.exception.ArenaConditionParseException;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.YamlConfigurationDescriptor;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import de.marcely.bedwars.arena.picker.ArenaConditionParser;
import de.marcely.bedwars.config.legacy.OldScoreboardConfigs;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;

public final class ScoreboardConfigs {
   private static final Map<ScoreboardType, ScoreboardConfigs.ScoreboardConfigEntry> CONFIGS = new EnumMap<>(ScoreboardType.class);

   public static void loadAll() {
      initDefaults();

      for (ScoreboardType var3 : ScoreboardType.values()) {
         loadConfig(var3);
      }
   }

   private static void loadConfig(ScoreboardType var0) {
      String var1 = var0.name().replace('_', '-').toLowerCase();
      File var2 = new File(Files.scoreboardLayoutsDir, var1 + ".yml");
      if (!var2.exists()) {
         saveDefaultConfig(var2, var0);
      } else {
         YamlConfiguration var3 = new YamlConfiguration();

         try {
            BufferedReader var4 = java.nio.file.Files.newBufferedReader(var2.toPath(), StandardCharsets.UTF_8);

            try {
               var3.load(var4);
            } catch (Throwable var13) {
               if (var4 != null) {
                  try {
                     var4.close();
                  } catch (Throwable var12) {
                     var13.addSuppressed(var12);
                  }
               }

               throw var13;
            }

            if (var4 != null) {
               var4.close();
            }
         } catch (Exception var14) {
            var14.printStackTrace();
            return;
         }

         boolean var15 = var3.getBoolean("enabled");
         ScoreboardLayout var5 = parseLayoutSection(var1, var3.getConfigurationSection("default"), null);
         if (var5 == null) {
            Console.warnConfig("Failed to load the default scoreboard! Check your yml syntax!", var1);
         } else {
            ConfigurationSection var6 = var3.getConfigurationSection("overriding-boards");
            ArrayList var7 = new ArrayList();
            if (var6 != null) {
               for (String var9 : var6.getKeys(false)) {
                  ConfigurationSection var10 = var6.getConfigurationSection(var9);
                  if (var10 == null) {
                     Console.warnConfig("The overriding scoreboard with the condition '" + var9 + "' is not a valid configuration section.", var1);
                  } else {
                     ScoreboardLayout var11 = parseLayoutSection(var1, var10, var9);
                     if (var11 != null) {
                        var7.add(var11);
                     }
                  }
               }
            }

            CONFIGS.put(var0, new ScoreboardConfigs.ScoreboardConfigEntry(var15, var5, var7));
         }
      }
   }

   private static void saveDefaultConfig(File var0, ScoreboardType var1) {
      YamlConfigurationDescriptor var2 = new YamlConfigurationDescriptor();
      var2.addComment("======= " + var1.name().replace('_', '-') + " SCOREBOARD =======");
      var2.addComment("");
      var2.addComment("Placeholders for every config:");
      var2.addComment("     {arena}, {players}, {maxplayers}, {teams}, {maxplayersinteam}, {date},");
      var2.addComment("     {bedstate}, {team}, {teamcolor}, {ip}, {teamsleft}, {stats:rank}, {stats:wins},");
      var2.addComment("     {stats:bedsdestroyed}, {stats:roundsplayed}, {stats:playtime}, {stats:kd},");
      var2.addComment("     {stats:wl}, {stats:loses}, {stats:kills}, {stats:deaths}, {server:onlineplayers},");
      var2.addComment("      {plugin:version}");
      var2.addComment("     INGAME BOARD ONLY:");
      var2.addComment("     {gstats:kills}, {gstats:deaths}, {gstats:bedsdestroyed} {gstats:kd}, {countdown}, {running-time}");
      var2.addComment("");
      var2.addComment("Extra placeholders for eachteam config:");
      var2.addComment("     {color}, {name}, {playersinteam}, {heart}, {firstletter}, {team-indicator}");
      var2.addEmptyLine();
      var2.addEmptyLine();
      var2.addComment("Set if this scoreboard should be displayed or not");
      var2.set("enabled", CONFIGS.get(var1).isEnabled());
      var2.addEmptyLine();
      var2.addComment("The default scoreboard layout for this scoreboard type");
      writeLayoutSection(var2.createSection("default"), getDefaultLayout(var1));
      var2.addEmptyLine();
      var2.addEmptyLine();
      var2.addComment("Here you can add scoreboards that may override the default board in certain arenas");
      ConfigurationSection var3 = var2.createSection("overriding-boards");

      for (ScoreboardLayout var5 : getOverridingLayouts(var1)) {
         writeLayoutSection(var3.createSection(var5.getConditionString()), var5);
         var2.addEmptyLine();
      }

      try {
         BufferedWriter var10 = java.nio.file.Files.newBufferedWriter(var0.toPath(), StandardCharsets.UTF_8);

         try {
            var10.write(var2.saveToString());
         } catch (Throwable var8) {
            if (var10 != null) {
               try {
                  var10.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }
            }

            throw var8;
         }

         if (var10 != null) {
            var10.close();
         }
      } catch (IOException var9) {
         var9.printStackTrace();
      }
   }

   private static void writeLayoutSection(ConfigurationSection var0, ScoreboardLayout var1) {
      var0.set("title", var1.getTitle());
      if (!var1.getBottomLines().isEmpty()) {
         var0.set("top-lines", var1.getTopLines());
      }

      var0.set("each-team", var1.getEachTeamLine());
      if (!var1.getBottomLines().isEmpty()) {
         var0.set("bottom-lines", var1.getBottomLines());
      }
   }

   @Nullable
   private static ScoreboardLayout parseLayoutSection(String var0, ConfigurationSection var1, String var2) {
      String var3 = var1.getString("title", "");
      List var4 = var1.getStringList("top-lines");
      String var5 = var1.getString("each-team");
      List var6 = var1.getStringList("bottom-lines");
      if (var4 == null) {
         var4 = Collections.emptyList();
      }

      if (var5 != null && var5.trim().isEmpty()) {
         var5 = null;
      }

      if (var6 == null) {
         var6 = Collections.emptyList();
      }

      ArenaConditionGroup var7 = null;
      if (var2 != null) {
         try { if (false) throw (ArenaConditionParseException)null;
            var7 = new ArenaConditionParser().parse(var2);
         } catch (ArenaConditionParseException var9) {
            Console.warnConfig("Failed to parse overriding scoreboard condition '" + var2 + "': " + var9.getMessage(), var0);
            return null;
         }
      }

      return new ScoreboardLayout(var3, var4, var5, var6, var2, var7);
   }

   @Nullable
   public static ScoreboardLayout getLayout(Arena var0, ScoreboardType var1) {
      ScoreboardConfigs.ScoreboardConfigEntry var2 = CONFIGS.get(var1);
      if (var2 != null && var2.isEnabled()) {
         for (ScoreboardLayout var4 : getOverridingLayouts(var1)) {
            if (var4.matchesArena(var0)) {
               return var4;
            }
         }

         return getDefaultLayout(var1);
      } else {
         return null;
      }
   }

   private static ScoreboardLayout getDefaultLayout(ScoreboardType var0) {
      ScoreboardLayout var1 = CONFIGS.get(var0).getDefaultLayout();
      if (var1 == null) {
         throw new NullPointerException("THIS IS AN MBEDWARS BUG, please report it! Default layout for scoreboard type '" + var0.name() + "' is null.");
      } else {
         return var1;
      }
   }

   private static List<ScoreboardLayout> getOverridingLayouts(ScoreboardType var0) {
      List var1 = CONFIGS.get(var0).getOverridingLayouts();
      if (var1 == null) {
         throw new NullPointerException("THIS IS AN MBEDWARS BUG, please report it! Overriding layouts LIST for scoreboard type '" + var0.name() + "' is null.");
      } else {
         return var1;
      }
   }

   private static void initDefaults() {
      ScoreboardLayout var0 = null;
      ScoreboardLayout var1 = null;
      if (Files.legacyScoreboardIngameFile.exists()) {
         var0 = OldScoreboardConfigs.migrate(Files.legacyScoreboardIngameFile);
      }

      if (Files.legacyScoreboardLobbyFile.exists()) {
         var1 = OldScoreboardConfigs.migrate(Files.legacyScoreboardLobbyFile);
      }

      if (var0 == null) {
         var0 = new ScoreboardLayout(
            "&3Bedwars &7- &a{countdown}",
            Arrays.asList(
               "",
               "&7» &3%Scoreboard_Arena%",
               "&a %Scoreboard_ArenaName% &b{arena}",
               "&a %Scoreboard_Players% &b{players}/{maxplayers}",
               "&a %Scoreboard_YourTeam% &b{team} &7({bedstate}&7)",
               "",
               "&7» &3%Scoreboard_Teams%"
            ),
            "&r {color}{name} {heart} &7({playersinteam}&7)",
            Arrays.asList(
               "",
               "&7» &3%Scoreboard_GameStats%",
               "&a %Stat_Default_Kills% &b{gstats:kills}",
               "&a %Stat_Default_BedsDestroyed% &b{gstats:bedsdestroyed}",
               "",
               "&7{ip}"
            ),
            null,
            null
         );
      }

      if (var1 == null) {
         var1 = new ScoreboardLayout(
            "&3   Bedwars &7- &a&lLobby   &r",
            Arrays.asList(
               "",
               "&7» &3%Scoreboard_Arena%",
               "&a %Scoreboard_ArenaName% &b{arena}",
               "&a %Scoreboard_ArenaMode% &b{teams}x{maxplayersinteam}",
               "&a %Scoreboard_Players% &b{players}/{maxplayers}"
            ),
            null,
            Arrays.asList(
               "",
               "&7» &3%Scoreboard_Stats%",
               "&a %Stat_Default_Rank% &b#{stats:rank}",
               "&a %Stat_Default_Kills% &b{stats:kills}",
               "&a %Stat_Default_Deaths% &b{stats:deaths}",
               "",
               "&7{ip}"
            ),
            null,
            null
         );
      }

      for (ScoreboardType var5 : ScoreboardType.values()) {
         String var6 = "[teams=100]";
         ScoreboardLayout var7 = var5 == ScoreboardType.LOBBY ? var1 : var0;

         try { if (false) throw (ArenaConditionParseException)null;
            CONFIGS.put(
               var5,
               new ScoreboardConfigs.ScoreboardConfigEntry(
                  true,
                  var7,
                  Collections.singletonList(
                     new ScoreboardLayout(
                        "ExampleOverrideLayout",
                        Collections.singletonList("Top Lines"),
                        "",
                        Collections.singletonList("Bottom Lines"),
                        "[teams=100]",
                        new ArenaConditionParser().parse("[teams=100]")
                     )
                  )
               )
            );
         } catch (ArenaConditionParseException var9) {
            Console.warnConfig("Failed to load default ScoreboardLayout! This is a bug!", "Scoreboard-Layout");
         }
      }
   }

   public static final class ScoreboardConfigEntry {
      private final boolean enabled;
      private final List<ScoreboardLayout> overridingLayouts;
      private final ScoreboardLayout defaultLayout;

      private ScoreboardConfigEntry(boolean var1, ScoreboardLayout var2, List<ScoreboardLayout> var3) {
         this.enabled = var1;
         this.defaultLayout = var2;
         this.overridingLayouts = var3;
      }

      @Generated
      public boolean isEnabled() {
         return this.enabled;
      }

      @Generated
      public List<ScoreboardLayout> getOverridingLayouts() {
         return this.overridingLayouts;
      }

      @Generated
      public ScoreboardLayout getDefaultLayout() {
         return this.defaultLayout;
      }
   }
}
