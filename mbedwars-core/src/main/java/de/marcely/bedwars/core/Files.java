package de.marcely.bedwars.core;

import java.io.File;
import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;
import de.marcely.bedwars.MBedwars;

public final class Files {
   public static File configFile;
   public static File hologramLinesFile;
   public static File achievementsFile;
   public static File spawnersFile;
   public static File lobbyHotbarFile;
   public static File shopFile;
   public static File upgradeShopFile;
   public static File soundsFile;
   public static File spectatorHotbarFile;
   public static File teamsFile;
   public static File shopLayoutsPropertiesFile;
   public static File baseJsonFile;
   public static File amCfgFile;
   public static File readMeFile;
   public static File pluginsDir;
   public static File pluginDir;
   public static File pluginCopyFile;
   public static File dataDir;
   public static File arenasDir;
   public static File backupsDir;
   public static File modulesCacheDir;
   public static File playersDir;
   public static File worldsDir;
   public static File languageDir;
   public static File addonsDir;
   public static File arenasGuiLayoutsDir;
   public static File scoreboardLayoutsDir;
   @Deprecated
   public static File legacyConfigFile;
   @Deprecated
   public static File legacyStatsHologramLinesFile;
   @Deprecated
   public static File legacyAchievementsFile;
   @Deprecated
   public static File legacyItemSpawnersFile;
   @Deprecated
   public static File legacyLobbyFile;
   @Deprecated
   public static File legacyRankingLinesFile;
   @Deprecated
   public static File legacyScoreboardIngameFile;
   @Deprecated
   public static File legacyScoreboardLobbyFile;
   @Deprecated
   public static File legacyShopFile;
   @Deprecated
   public static File legacyUpgradeShopFile;
   @Deprecated
   public static File legacySoundsFile;
   @Deprecated
   public static File legacySpectatorInventoryFile;
   @Deprecated
   public static File legacyDataFile;
   @Deprecated
   public static File legacyRankingFile;
   @Deprecated
   public static File legacyArenaBlocksDir;
   @Deprecated
   public static File legacyArenaBlocksTmpDir;
   @Deprecated
   public static File legacyArenaDataDir;
   @Deprecated
   public static File legacyArenaDataTmpDir;
   @Deprecated
   public static File legacyPlayerAchievementsDir;
   @Deprecated
   public static File legacyUnusedFile;
   @Deprecated
   public static File legacyPlayerStatsDir;

   public static void initPaths() {
      pluginsDir = MBedwars.instance.getDataFolder().getParentFile();
      pluginDir = MBedwars.instance.getDataFolder();
      pluginCopyFile = new File(pluginsDir, "MBedwars.copy");
      dataDir = new File(pluginDir, "data");
      arenasDir = new File(dataDir, "arenas");
      legacyArenaBlocksDir = new File(dataDir, "arenablocks");
      legacyArenaBlocksTmpDir = new File(legacyArenaBlocksDir, "tmp");
      legacyArenaDataDir = new File(dataDir, "arenadata");
      legacyArenaDataTmpDir = new File(legacyArenaDataDir, "tmp");
      legacyPlayerAchievementsDir = new File(dataDir, "playerachievements");
      legacyPlayerStatsDir = new File(dataDir, "playerstats");
      backupsDir = new File(dataDir, "backups");
      modulesCacheDir = new File(dataDir, "modulescache");
      playersDir = new File(dataDir, "players");
      worldsDir = new File(dataDir, "worlds");
      languageDir = new File(pluginDir, "language");
      addonsDir = new File(pluginDir, "add-ons");
      arenasGuiLayoutsDir = new File(pluginDir, "arenasgui-layouts");
      scoreboardLayoutsDir = new File(pluginDir, "scoreboard-layouts");
      configFile = new File(pluginDir, "config.yml");
      legacyConfigFile = new File(pluginDir, "config.cm2");
      hologramLinesFile = new File(pluginDir, "hologram-lines.yml");
      legacyStatsHologramLinesFile = new File(pluginDir, "stats-hologram-lines.cm2");
      achievementsFile = new File(pluginDir, "achievements.yml");
      legacyAchievementsFile = new File(pluginDir, "achievements.cm2");
      spawnersFile = new File(pluginDir, "spawners.yml");
      legacyItemSpawnersFile = new File(pluginDir, "itemspawners.cm2");
      lobbyHotbarFile = new File(pluginDir, "lobby-hotbar.yml");
      legacyLobbyFile = new File(pluginDir, "lobby.cm2");
      legacyRankingLinesFile = new File(pluginDir, "ranking-lines.cm2");
      legacyScoreboardIngameFile = new File(pluginDir, "scoreboard-ingame.cm2");
      legacyScoreboardLobbyFile = new File(pluginDir, "scoreboard-lobby.cm2");
      shopFile = new File(pluginDir, "shop.yml");
      legacyShopFile = new File(pluginDir, "shop.cm2");
      soundsFile = new File(pluginDir, "sounds.yml");
      legacySoundsFile = new File(pluginDir, "sounds.cm2");
      upgradeShopFile = new File(pluginDir, "upgrade-shop.yml");
      legacyUpgradeShopFile = new File(pluginDir, "upgrade-shop.cm2");
      spectatorHotbarFile = new File(pluginDir, "spectator-hotbar.yml");
      legacySpectatorInventoryFile = new File(pluginDir, "spectator-inventory.cm2");
      teamsFile = new File(pluginDir, "teams.yml");
      shopLayoutsPropertiesFile = new File(pluginDir, "shop-layouts-properties.yml");
      legacyDataFile = new File(dataDir, "data.cfg");
      baseJsonFile = new File(dataDir, "base.json");
      legacyRankingFile = new File(dataDir, "ranking.cfg");
      amCfgFile = new File(dataDir, "am.cfg");
      readMeFile = new File(pluginDir, "ReadMe.txt");
   }

   private static Collection<File> getRequiredDirectories() {
      return Arrays.stream(Files.class.getFields())
         .filter(var0 -> var0.getType() == File.class)
         .filter(var0 -> var0.getAnnotations().length == 0)
         .map(var0 -> {
            try {
               return (File)var0.get(null);
            } catch (IllegalAccessException var2) {
               throw new RuntimeException(var2);
            }
         })
         .filter(var0 -> !var0.getName().contains("."))
         .collect(Collectors.toList());
   }

   public static void createDirectories() {
      for (File var1 : getRequiredDirectories()) {
         if (!var1.exists()) {
            var1.mkdirs();
         }
      }
   }
}
