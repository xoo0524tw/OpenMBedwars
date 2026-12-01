package de.marcely.bedwars.arena;

import de.marcely.bedwars.arena.ArenaData.ArenaDataModel;
import de.marcely.bedwars.arena.ArenaData.SpawnerData;
import de.marcely.bedwars.arena.ArenaData.TeamData;
import de.marcely.bedwars.arena.ArenaData.WorldData;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.configmanager2.ConfigManager;
import de.marcely.bedwars.libraries.configmanager2.objects.Config;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.location.XYZ;
import de.marcely.bedwars.tools.location.XYZD;
import de.marcely.bedwars.tools.location.XYZYP;
import de.marcely.bedwars.tools.location.XYZD.Direction;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import org.bukkit.World.Environment;
import de.marcely.bedwars.arena.regen.Regenerator;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.io.IOUtil;
import de.marcely.bedwars.util.StringUtil;

@Deprecated
public final class OldArenaData {
   public static void migrateLegacyArenas(BiFunction<String, ArenaDataModel, Arena> var0) {
      if (Files.legacyArenaDataDir.exists() && Files.legacyArenaDataDir.isDirectory()) {
         IOUtil.deleteRecursively(Files.legacyArenaDataTmpDir);
         IOUtil.deleteRecursively(Files.legacyArenaBlocksTmpDir);

         for (File var4 : Files.legacyArenaDataDir.listFiles()) {
            if (var4.isFile() && var4.getName().endsWith(".cfg")) {
               String var5 = var4.getName().substring(0, var4.getName().length() - ".cfg".length());
               ArenaDataModel var6 = readLegacyConfig(var4);

               try {
                  Arena var7 = (Arena)var0.apply(var5, var6);
                  if (var7 != null) {
                     ArenaData.save(var7, false);
                     if (Files.legacyArenaBlocksDir.exists() && Files.legacyArenaBlocksDir.isDirectory()) {
                        ArrayList<File> var8 = new ArrayList<>();

                        for (File var12 : Files.legacyArenaBlocksDir.listFiles()) {
                           if (var12.isFile() && var12.getName().startsWith(var5 + ".")) {
                              var8.add(var12);
                           }
                        }

                        if (var7.getRegenerationType() != RegenerationType.VOTING) {
                           File var16 = Regenerator.getSaveFile(var7);
                           if (var8.size() == 1) {
                              java.nio.file.Files.move(((File)var8.get(0)).toPath(), var16.toPath());
                           } else if (var8.size() >= 2) {
                              String var17 = var16.getName().replaceAll("\\.\\w+", "");

                              for (File var19 : var8) {
                                 String var13 = var19.getName().substring(var5.lastIndexOf(46));
                                 java.nio.file.Files.move(var19.toPath(), new File(var16.getParentFile(), var17 + var13).toPath());
                              }
                           }
                        }

                        var4.delete();
                     }

                     Console.infoArena("Successfully converted arena to the new format", var5);
                  }
               } catch (Exception var14) {
                  Console.warnArena("We tried to convert it to the new format, but an error occurred", var5);
                  var14.printStackTrace();
               }
            }
         }

         Consumer<File> var15 = var0x -> {
            if (var0x.exists() && var0x.isDirectory() && var0x.listFiles().length == 0) {
               var0x.delete();
            }
         };
         var15.accept(Files.legacyArenaDataDir);
         var15.accept(Files.legacyArenaBlocksDir);
      }
   }

   public static File getLegacyConfigFile(Arena var0) {
      return getLegacyConfigFile(var0.getName(), null);
   }

   public static File getLegacyConfigFile(String var0, @Nullable Arena var1) {
      return new File(var1 != null ? Files.legacyArenaDataTmpDir : Files.legacyArenaDataDir, var0 + ".cfg");
   }

   @Nullable
   private static ArenaDataModel readLegacyConfig(File var0) {
      ArenaDataModel var1 = new ArenaDataModel();
      ConfigManager var2 = new ConfigManager(var0, false);
      if (!var2.exists()) {
         return null;
      }

      try {
         if (!Service.parallelFileIO.read(var2.getFile(), var1x -> var2.load(var1x))) {
            return null;
         }
      } catch (Exception var38) {
         var38.printStackTrace();
         return null;
      }

      String var3 = var2.getConfigString("world");
      String var4 = var2.getConfigString("worldEnv");
      String var5 = var2.getConfigString("icon");
      String var6 = var2.getConfigString("madeby");
      String var7 = var2.getConfigString("status");
      String var8 = var2.getConfigString("lobbyWorld");
      String var9 = var2.getConfigString("lobbyWorldEnv");
      Boolean var10 = var2.getConfigBoolean("world-is-slimeformat");
      String var11 = var2.getConfigString("slimeworld-properties");
      Double var12 = var2.getConfigDouble("lobbyX");
      Double var13 = var2.getConfigDouble("lobbyY");
      Double var14 = var2.getConfigDouble("lobbyZ");
      Double var15 = var2.getConfigDouble("lobbyYaw");
      Double var16 = var2.getConfigDouble("lobbyPitch");
      Double var17 = var2.getConfigDouble("minX");
      Double var18 = var2.getConfigDouble("minY");
      Double var19 = var2.getConfigDouble("minZ");
      Double var20 = var2.getConfigDouble("maxX");
      Double var21 = var2.getConfigDouble("maxY");
      Double var22 = var2.getConfigDouble("maxZ");
      String var23 = var2.getConfigString("rt");
      Integer var24 = var2.getConfigInt("playersinteam");
      String var25 = var2.getConfigString("spectator-point");
      Integer var26 = var2.getConfigInt("flag-MinPlayers");
      Boolean var27 = var2.getConfigBoolean("flag-HasCustomName");
      String var28 = var2.getConfigString("flag-CustomName");
      String var29 = var2.getConfigString("persistent-storage");
      String var30 = var2.getConfigString("regen-durations");
      if (var10 != null) {
         var1.isSwm = var10;
      }

      if (var23 != null) {
         RegenerationType var31 = RegenerationType.fromId(var23);
         if (var31 == null) {
            Console.warnArena("Failed to load arena: Unkown regeneration type", var0.getName());
            return null;
         }

         var1.type = var31;
      }

      var1.gameWorld = new WorldData();
      if (var4 != null) {
         Environment var39 = BukkitUtil.parseEnvironment(var4);
         if (var39 != null) {
            var1.gameWorld.environment = var39;
         }
      }

      if (var3 != null && !var3.equals("%notdefined")) {
         var1.gameWorld.name = var3;
      }

      if (var11 != null && !var11.isEmpty()) {
         var1.swmProperties = var11;
      }

      if (var5 != null) {
         var1.icon = Base64.getEncoder().encodeToString(var5.getBytes(StandardCharsets.UTF_8));
      }

      var1.authors = new String[0];
      if (var6 != null) {
         String[] var40 = var6.split(",");
         ArrayList<String> var32 = new ArrayList<>();

         for (String var36 : var40) {
            while (var36.startsWith(" ") || var36.startsWith("\t")) {
               var36 = var36.substring(1);
            }

            while (var36.endsWith(" ") || var36.endsWith("\t")) {
               var36 = var36.substring(0, var36.length() - 1);
            }

            if (!var36.isEmpty()) {
               var32.add(var36);
            }
         }

         var1.authors = var32.toArray(new String[0]);
      }

      if (var7 != null) {
         var1.status = ArenaStatus.values()[Integer.valueOf(var7) - 1];
      }

      var1.lobbyWorld = new WorldData();
      if (var9 != null) {
         Environment var41 = BukkitUtil.parseEnvironment(var9);
         if (var41 != null) {
            var1.lobbyWorld.environment = var41;
         }
      }

      if (var8 != null && !var8.equals("%notdefined")) {
         var1.lobbyWorld.name = var8;
      }

      var1.lobbyLocation = new XYZYP();
      if (var12 != null) {
         var1.lobbyLocation.setX(var12);
      }

      if (var13 != null) {
         var1.lobbyLocation.setY(var13);
      }

      if (var14 != null) {
         var1.lobbyLocation.setZ(var14);
      }

      if (var15 != null) {
         var1.lobbyLocation.setYaw((float)var15.doubleValue());
      }

      if (var16 != null) {
         var1.lobbyLocation.setPitch((float)var16.doubleValue());
      }

      if (var17 != null) {
         var1.minCorner = new XYZD();
         var1.minCorner.setX(var17);
      }

      if (var18 != null) {
         var1.minCorner.setY(var18);
      }

      if (var19 != null) {
         var1.minCorner.setZ(var19);
      }

      if (var20 != null) {
         var1.maxCorner = new XYZD();
         var1.maxCorner.setX(var20);
      }

      if (var21 != null) {
         var1.maxCorner.setY(var21);
      }

      if (var22 != null) {
         var1.maxCorner.setZ(var22);
      }

      if (var24 != null) {
         var1.playersPerTeam = var24;
      }

      if (var26 != null) {
         var1.minPlayers = var26;
      }

      if (var27 != null) {
         var1.hasCustomName = var27;
      }

      if (var28 != null) {
         var1.customName = var28;
      }

      HashMap<Team, TeamData> var42 = new HashMap<>();

      for (Config var47 : var2.getConfigsWhichEndWith("_enabled")) {
         if (var47.getValue().equalsIgnoreCase("true")) {
            Team var52 = Team.getByName(var47.getName().replace("_enabled", ""));
            if (var52 != null) {
               TeamData var56 = new TeamData();
               var56.name = var52;
               var42.put(var52, var56);
            }
         }
      }

      for (Config var48 : var2.getConfigsWhichEndWith("_bed")) {
         Team var53 = Team.getByName(var48.getName().replace("_bed", ""));
         if (var53 != null && var42.containsKey(var53)) {
            String[] var57 = var48.getValue().split("\\,");
            XYZD var60 = new XYZD(Double.valueOf(var57[0]), Double.valueOf(var57[1]), Double.valueOf(var57[2]));
            Direction var37 = StringUtil.isInt(var57[3]) ? Direction.fromLegacy(Integer.parseInt(var57[3])) : Direction.fromName(var57[3]);
            if (var37 != null) {
               var60.setDirection(var37);
            }

            ((TeamData)var42.get(var53)).bedLocation = var60;
         }
      }

      for (Config var49 : var2.getConfigsWhichEndWith("_spawn")) {
         Team var54 = Team.getByName(var49.getName().replace("_spawn", ""));
         if (var54 != null && var42.containsKey(var54)) {
            String[] var58 = var49.getValue().split("\\,");
            XYZYP var61 = new XYZYP(
               Double.valueOf(var58[0]),
               Double.valueOf(var58[1]),
               Double.valueOf(var58[2]),
               (float)Double.valueOf(var58[3]).doubleValue(),
               (float)Double.valueOf(var58[4]).doubleValue()
            );
            ((TeamData)var42.get(var54)).spawnLocation = var61;
         }
      }

      var1.teams = var42.values().toArray(new TeamData[0]);
      ArrayList<SpawnerData> var46 = new ArrayList<>();

      for (Config var55 : var2.getConfigs("itemspawner")) {
         String[] var59 = var55.getValue().split("\\,");
         XYZ var62 = new XYZ(Double.valueOf(var59[1]), Double.valueOf(var59[2]), Double.valueOf(var59[3]));
         var46.add(new SpawnerData(var59[0], var62));
      }

      var1.spawners = var46.toArray(new SpawnerData[0]);
      if (var25 != null) {
         String[] var51 = var25.split(",");
         if (var51.length == 5
            && StringUtil.isDouble(var51[0])
            && StringUtil.isDouble(var51[1])
            && StringUtil.isDouble(var51[2])
            && StringUtil.isDouble(var51[3])
            && StringUtil.isDouble(var51[4])) {
            var1.spectatorLocation = new XYZYP(
               Double.valueOf(var51[0]),
               Double.valueOf(var51[1]),
               Double.valueOf(var51[2]),
               (float)Double.valueOf(var51[3]).doubleValue(),
               (float)Double.valueOf(var51[4]).doubleValue()
            );
         }
      }

      if (var29 != null) {
         var1.persistentStorage = var29;
      }

      if (var30 != null && !var30.isEmpty()) {
         var1.regenDurationsHistory = Arrays.stream(var30.split(";")).mapToDouble(Double::parseDouble).toArray();
      }

      return var1;
   }
}
