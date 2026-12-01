package de.marcely.bedwars.arena;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.ArenaTimeType;
import de.marcely.bedwars.api.arena.ArenaWeatherType;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaIssuesCheckEvent.Issue;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.location.XYZ;
import de.marcely.bedwars.tools.location.XYZD;
import de.marcely.bedwars.tools.location.XYZYP;
import java.io.File;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.rmi.UnexpectedException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.World.Environment;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.regen.world.CustomWorldFormat;
import de.marcely.bedwars.arena.regen.Regenerator;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.arena.clone.ArenaCloneInfo;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.arena.spawner.Spawner;

public final class ArenaData {
   private static final List<String> loadingArenas = Collections.synchronizedList(new ArrayList<>());

   public static boolean isAnyLoading() {
      return !loadingArenas.isEmpty();
   }

   public static boolean isLoading(String var0) {
      return loadingArenas.stream().anyMatch(var0::equalsIgnoreCase);
   }

   public static File getDataFile(String var0, boolean var1) {
      return new File(Arena.getArenaFolder(var0), "data.json");
   }

   public static synchronized void loadAllAsync(Runnable var0) {
      Service.parallelFileIO.execute(() -> loadAll(var0));
   }

   private static synchronized void loadAll(Runnable var0) {
      OldArenaData.migrateLegacyArenas((var0x, var1x) -> {
         if (getDataFile(var0x, false).exists()) {
            return null;
         }

         Arena var2 = fromDataModel(var0x, var1x);

         try { if (false) throw (InterruptedException)null;
            registerAndInitialize(var2, (Arena)null, true, null);
         } catch (InterruptedException var4) {
         }

         return var2;
      });
      if (Files.arenasDir.exists() && Files.arenasDir.isDirectory()) {
         ArrayList<String> var1 = new ArrayList<>();

         for (File var5 : Files.arenasDir.listFiles()) {
            if (var5.isDirectory() && Arena.isValidName(var5.getName())) {
               String var6 = var5.getName();
               File var7 = getDataFile(var6, false);
               if (var7.exists() && var7.isFile() && !loadingArenas.contains(var6)) {
                  var1.add(var6);
               }
            }
         }

         if (var1.isEmpty()) {
            var0.run();
         } else {
            AtomicInteger var8 = new AtomicInteger(var1.size());
            loadingArenas.addAll(var1);

            for (String var10 : var1) {
               Service.parallelFileIO.execute(() -> {
                  File var3 = getDataFile(var10, false);

                  try { if (false) throw (InterruptedException)null;
                     loadFromFile(var3, var10, true);
                  } catch (InterruptedException var9) {
                  } catch (Exception var10x) {
                     Console.warnArena("Failed to load " + var3.getName(), var10);
                     var10x.printStackTrace();
                  } finally {
                     loadingArenas.remove(var10);
                     if (var8.decrementAndGet() == 0) {
                        var0.run();
                     }
                  }
               });
            }
         }
      }
   }

   public static Arena loadFromFile(File var0, String var1, boolean var2) {
      AtomicReference var3 = new AtomicReference();
      Service.parallelFileIO.read(var0, var2x -> {
         Arena var3x = readJson(var1, var2x);
         registerAndInitialize(var3x, (Arena)null, var2, null);
      });
      return (Arena)var3.get();
   }

   private static Arena readJson(String var0, Reader var1) {
      return fromDataModel(var0, (ArenaData.ArenaDataModel)Util.GSON.fromJson(var1, ArenaData.ArenaDataModel.class));
   }

   private static Arena fromDataModel(String var0, ArenaData.ArenaDataModel var1) {
      Arena var2 = new Arena();
      Validate.notNull(var1.status, "status");
      Validate.notNull(var1.type, "type");
      var2.setName(var0);
      var2.setHasCustomName(var1.hasCustomName);
      var2.setRegenerationType(var1.type);
      var2.setMinPlayers(Math.max(1, var1.minPlayers));
      var2.setPlayersPerTeam(Math.max(1, var1.playersPerTeam));
      if (var1.customWorldFormat == null && var1.isSwm) {
         var2.setCustomWorldFormat(CustomWorldFormat.SWM);
      } else {
         var2.setCustomWorldFormat(var1.customWorldFormat);
      }

      if (var1.authors != null) {
         var2.setAuthors(Arrays.asList(var1.authors));
      }

      if (var1.customName != null) {
         var2.setCustomName(var1.customName);
      }

      if (var1.spectatorLocation != null) {
         var2.setSpectatorLocation(var1.spectatorLocation);
      }

      if (var1.lobbyLocation != null) {
         var2.getLobbyLocation().set(var1.lobbyLocation.toLocation(null));
      }

      if (var1.icon != null) {
         ItemStack var3 = ItemStackUtil.parseItemStack(new String(Base64.getDecoder().decode(var1.icon.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8));
         if (var3 != null) {
            var2.setIcon(var3);
         }
      }

      if (var1.gameWorld != null) {
         if (var1.gameWorld.name != null) {
            var2.setGameWorldName(var1.gameWorld.name);
         }

         if (var1.gameWorld.environment != null) {
            var2.setGameWorldEnvironment(var1.gameWorld.environment);
         }
      }

      if (var1.timeType != null) {
         var2.setTimeType(var1.timeType);
      }

      if (var1.weatherType != null) {
         var2.setWeatherType(var1.weatherType);
      }

      if (var1.lobbyWorld != null) {
         if (var1.lobbyWorld.name != null) {
            var2.getLobbyLocation().setWorldName(var1.lobbyWorld.name);
         }

         if (var1.lobbyWorld.environment != null) {
            var2.setLobbyWorldEnvironment(var1.lobbyWorld.environment);
         }
      }

      if (var1.minCorner != null && var1.maxCorner != null) {
         var2.setRegionCorners(var1.minCorner, var1.maxCorner);
      }

      if (var1.teams != null) {
         for (ArenaData.TeamData var6 : var1.teams) {
            if (var6.name != null) {
               var2.getTeamsHandler().setTeamEnabled(var6.name, true);
               if (var6.spawnLocation != null) {
                  var2.getTeamsHandler().setSpawnLocation(var6.spawnLocation, var6.name);
               }

               if (var6.bedLocation != null) {
                  var2.getTeamsHandler().setBedLocation(var6.bedLocation, var6.name);
               }
            }
         }
      }

      if (var1.spawners != null) {
         for (ArenaData.SpawnerData var19 : var1.spawners) {
            if (var19.type != null && var19.location != null) {
               Optional var7 = Registry.DROP_TYPE.get(var19.type);
               if (var7.isPresent()) {
                  var2.addSpawner(Spawner.create((DropType)var7.get(), var2, var19.location));
               }
            }
         }
      }

      if (var1.regenDurationsHistory != null) {
         for (double var20 : var1.regenDurationsHistory) {
            var2.getRegenDurationsHistory().offer(var20);
         }
      }

      if (var1.swmProperties != null && !var1.swmProperties.isEmpty()) {
         try {
            byte[] var13 = Base64.getDecoder().decode(var1.swmProperties.getBytes(StandardCharsets.US_ASCII));
            var2.getCustomWorldProperties().deserialize(var13);
         } catch (Exception var9) {
            var9.printStackTrace();
            var2.getCustomWorldProperties().set(null);
         }
      }

      if (var1.persistentStorage != null) {
         try {
            String var14 = new String(Base64.getDecoder().decode(var1.persistentStorage), StandardCharsets.UTF_8);
            var2.getApiArena().getPersistentStorage().deserialize(new StringReader(var14));
         } catch (Exception var8) {
            var8.printStackTrace();
         }
      }

      var2.setStatus(var1.status, false, false, false);
      return var2;
   }

   private static void registerAndInitialize(Arena var0, @Nullable Arena var1, boolean var2, @Nullable Consumer<Arena> var3) {
      if (var2 && Bukkit.isPrimaryThread()) {
         throw new IllegalStateException("await may only be used async");
      }

      if (var0.getTeamsHandler().getEnabledTeams().isEmpty()) {
         var0.getTeamsHandler().setTeamEnabled(Team.RED, true);
         var0.getTeamsHandler().setTeamEnabled(Team.BLUE, true);
      }

      if (var1 == null) {
         if (!var0.getGameWorldName().equals("%notdefined")) {
            ensureWorldLoaded(var0.getGameWorldName(), var0.getGameWorldEnvironment(), var0, 0);
         }

         if (var0.getLobbyLocation().getWorldName() != null) {
            ensureWorldLoaded(var0.getLobbyLocation().getWorldName(), var0.getLobbyWorldEnvironment(), var0, 1);
         }
      }

      Runnable var4 = () -> {
         if (var1 != null) {
            ArenaCloneInfo.attachClone(var1, var0);
         }

         if (var3 != null) {
            var3.accept(var0);
         }

         boolean var3x = Service.arenasContainer.registerArena(var0);
         if (!var3x) {
            if (var1 != null) {
               ArenaCloneInfo.detachClone(var1);
            }
         } else {
            if (var1 == null && var0.getStatus() != ArenaStatus.STOPPED) {
               ArenaStatus var4x = var0.getStatus();
               Set<Issue> var6 = var0.checkIssues(true);
               ArenaStatus var5;
               if (!var6.isEmpty()) {
                  Console.warnArena(
                     "Stopped arena because it has issues: " + var6.stream().<CharSequence>map(Issue::getMessage).collect(Collectors.joining(", ")), var0
                  );
                  var5 = ArenaStatus.STOPPED;
               } else if (var0.getStatus() == ArenaStatus.LOBBY) {
                  var5 = ArenaStatus.LOBBY;
               } else {
                  var5 = ArenaStatus.RESETTING;
               }

               var0.setStatus(ArenaStatus.STOPPED, false, false, false);
               var0.setStatus(var5, true, false, var4x != var5);
            }
         }
      };
      if (var2) {
         Service.synchronizer.runOnMainThreadAndWait(var4);
      } else {
         Service.synchronizer.runOnMainThread(var4);
      }
   }

   private static void ensureWorldLoaded(String var0, Environment var1, Arena var2, int var3) { try {
      World var4 = Bukkit.getWorld(var0);
      if (var4 != null) {
         if (!var2.usesCustomWorldFormat()) {
            return;
         }
      } else {
         Console.infoArena("The world \"" + var0 + "\" doesn't exist, we are trying to load it manually.", var2);
      }

      AtomicReference var5 = new AtomicReference();
      Service.synchronizer.runOnMainThreadAndWait(() -> {
         Runnable var5x = () -> {
            switch (var3) {
               case 0:
                  World var3xx = Bukkit.getWorld(var0);
                  if (var3xx == null) {
                     throw new NullPointerException("world is null ?!");
                  }

                  var2.setWorld(var3xx, false);
               case 1:
                  break;
               default:
                  new UnexpectedException("type = " + var3).printStackTrace();
            }
         };
         if (var2.usesCustomWorldFormat()) {
            String var6 = var2.getCustomWorldFormat().getPluginName();
            if (!ConfigValue.slimeworldmanager_enabled) {
               Console.warnArena("Failed loading world \"" + var0 + "\" as " + var6 + ": \"slimeworldmanager-enabled\" config in config.yml is disabled", var2);
            } else if (!Service.hookManager.hasWorldFormatHook(var2.getCustomWorldFormat())) {
               Console.warnArena("Failed loading world \"" + var0 + "\" as " + var6 + ": The neccessary plugin or server fork is missing", var2);
            } else if (var3 == 0) {
               var5.set(new CountDownLatch(1));
               Service.hookManager.getWorldFormatHook(var2.getCustomWorldFormat()).ensureWorldLoaded(var0, Regenerator.getSaveFile(var2), var2.getCustomWorldProperties(), var5xx -> {
                  try {
                     if (!var5xx.isPresent()) {
                        Console.infoArena("Success loading world \"" + var0 + "\" as " + var6, var2);
                        var5x.run();
                        return;
                     }

                     Console.warnArena("Failed loading world \"" + var0 + "\" as " + var6, var2);
                     ((Exception)var5xx.get()).printStackTrace();
                  } finally {
                     ((CountDownLatch)var5.get()).countDown();
                  }
               });
            }
         } else if (Bukkit.getWorld(var0) != null) {
            var5x.run();
         } else {
            if (BukkitUtil.tryLoadWorld(new WorldCreator(var0).environment(var1).generator(Version.getHandler().createVoidChunkGenerator()))) {
               var5x.run();
               Console.infoArena("Success loading world \"" + var0 + "\"!", var2);
            } else {
               Console.warnArena("Failed loading world \"" + var0 + "\".", var2);
            }
         }
      });
      if (var5.get() != null) {
         ((CountDownLatch)var5.get()).await();
      }
    } catch (Throwable _st) { throw ArenaData._sneakyThrow(_st); } }

   private static ArenaData.ArenaDataModel toDataModel(Arena var0, boolean var1) {
      ArenaData.ArenaDataModel var2 = new ArenaData.ArenaDataModel(
         var0.hasCustomName(),
         var0.getCustomName(),
         null,
         var0.getAuthors().toArray(new String[0]),
         var0.getStatus(),
         var0.getRegenerationType(),
         new ArenaData.WorldData(var0.getGameWorldName().equals("%notdefined") ? null : var0.getGameWorldName(), var0.getGameWorldEnvironment()),
         var0.getLobbyLocation().getRaw() != null ? new XYZYP(var0.getLobbyLocation().getRaw()) : null,
         new ArenaData.WorldData(var0.getLobbyLocation().getWorldName(), var0.getLobbyWorldEnvironment()),
         var0.getSpectatorLocation(),
         var0.getMinCorner(),
         var0.getMaxCorner(),
         var0.getMinPlayers(),
         var0.getPlayersPerTeam(),
         var0.getTeamsHandler().getEnabledTeams().stream().map(var1x -> new ArenaData.TeamData(var1x, var0.getTeamsHandler().getSpawnLocation(var1x), var0.getTeamsHandler().getBedLocation(var1x))).toArray(ArenaData.TeamData[]::new),
         var0.getSpawners().stream().map(var0x -> new ArenaData.SpawnerData(var0x.getInternalDropType().getId(), var0x.getLocation())).toArray(ArenaData.SpawnerData[]::new),
         var0.getWeatherType(),
         var0.getTimeType(),
         var0.getRegenDurationsHistory().stream().mapToDouble(Double::doubleValue).toArray(),
         var0.getCustomWorldFormat() == CustomWorldFormat.SWM,
         var0.getCustomWorldFormat(),
         null,
         null
      );
      if (var1) {
         populateEncodedFields(var2, var0);
      }

      return var2;
   }

   private static void populateEncodedFields(ArenaData.ArenaDataModel var0, Arena var1) {
      var0.icon = Base64.getEncoder().encodeToString(ItemStackUtil.serializeItemStack(var1.getIcon()).getBytes(StandardCharsets.UTF_8));
      if (var1.getCustomWorldProperties().isPresent()) {
         try {
            var0.swmProperties = Base64.getEncoder().encodeToString(var1.getCustomWorldProperties().serialize());
         } catch (Exception var4) {
            Console.warnArena("Failed to serialize SWM properties", var1);
            var4.printStackTrace();
         }
      }

      StringWriter var2 = new StringWriter();
      var1.getApiArena().getPersistentStorage().serialize(var2);
      String var3 = var2.toString();
      if (!var3.isEmpty()) {
         var0.persistentStorage = Base64.getEncoder().encodeToString(var3.getBytes(StandardCharsets.UTF_8));
      }
   }

   private static void writeJson(ArenaData.ArenaDataModel var0, Writer var1) {
      Util.GSON_PRETTY.toJson(var0, var1);
   }

   public static void save(Arena var0, boolean var1) {
      saveWithModel(var0, var1, null);
   }

   private static void saveWithModel(Arena var0, boolean var1, @Nullable ArenaData.ArenaDataModel var2) {
      if (var2 == null) {
         var2 = toDataModel(var0, false);
      }

      if (var1) {
         ArenaData.ArenaDataModel var4 = var2;
         Service.parallelFileIO.execute(() -> saveWithModel(var0, false, var4));
      } else {
         populateEncodedFields(var2, var0);
         if (!var0.getCloneInfo().isClone()) {
            File var3 = getDataFile(var0.getName(), false);
            writeDataFile(var3, var2, var0.getName());
         }
      }
   }

   private static void writeDataFile(File var0, ArenaData.ArenaDataModel var1, String var2) {
      try {
         Service.parallelFileIO.writeAtomic(var0, var1x -> writeJson(var1, (Writer)var1x));
      } catch (Exception var4) {
         Console.warnArena("Failed to save " + var0.getName(), var2);
         var4.printStackTrace();
      }
   }

   public static Arena cloneArena(Arena var0, String var1, boolean var2, @Nullable Consumer<Arena> var3) {
      ArenaData.ArenaDataModel var4 = toDataModel(var0, true);
      Arena var5 = fromDataModel(var1, var4);
      registerAndInitialize(var5, var0, var2, var3);
      return var5;
   }

   @de.marcely.bedwars.annotation.DontObfuscate.a
   public static final class ArenaDataModel {
      public boolean hasCustomName;
      public String customName;
      public String icon;
      public String[] authors;
      public ArenaStatus status;
      public RegenerationType type;
      public ArenaData.WorldData gameWorld;
      public XYZYP lobbyLocation;
      public ArenaData.WorldData lobbyWorld;
      public XYZYP spectatorLocation;
      public XYZ minCorner;
      public XYZ maxCorner;
      public int minPlayers;
      public int playersPerTeam;
      public ArenaData.TeamData[] teams;
      public ArenaData.SpawnerData[] spawners;
      public ArenaWeatherType weatherType;
      public ArenaTimeType timeType;
      public double[] regenDurationsHistory;
      @Deprecated
      public boolean isSwm;
      public CustomWorldFormat customWorldFormat;
      public String swmProperties;
      public String persistentStorage;

      @Generated
      public ArenaDataModel(
         boolean var1,
         String var2,
         String var3,
         String[] var4,
         ArenaStatus var5,
         RegenerationType var6,
         ArenaData.WorldData var7,
         XYZYP var8,
         ArenaData.WorldData var9,
         XYZYP var10,
         XYZ var11,
         XYZ var12,
         int var13,
         int var14,
         ArenaData.TeamData[] var15,
         ArenaData.SpawnerData[] var16,
         ArenaWeatherType var17,
         ArenaTimeType var18,
         double[] var19,
         boolean var20,
         CustomWorldFormat var21,
         String var22,
         String var23
      ) {
         this.hasCustomName = var1;
         this.customName = var2;
         this.icon = var3;
         this.authors = var4;
         this.status = var5;
         this.type = var6;
         this.gameWorld = var7;
         this.lobbyLocation = var8;
         this.lobbyWorld = var9;
         this.spectatorLocation = var10;
         this.minCorner = var11;
         this.maxCorner = var12;
         this.minPlayers = var13;
         this.playersPerTeam = var14;
         this.teams = var15;
         this.spawners = var16;
         this.weatherType = var17;
         this.timeType = var18;
         this.regenDurationsHistory = var19;
         this.isSwm = var20;
         this.customWorldFormat = var21;
         this.swmProperties = var22;
         this.persistentStorage = var23;
      }

      @Generated
      public ArenaDataModel() {
      }
   }

   @de.marcely.bedwars.annotation.DontObfuscate.a
   public static final class SpawnerData {
      public String type;
      public XYZ location;

      @Generated
      public SpawnerData(String var1, XYZ var2) {
         this.type = var1;
         this.location = var2;
      }

      @Generated
      public SpawnerData() {
      }
   }

   @de.marcely.bedwars.annotation.DontObfuscate.a
   public static final class TeamData {
      public Team name;
      public XYZYP spawnLocation;
      public XYZD bedLocation;

      @Generated
      public TeamData(Team var1, XYZYP var2, XYZD var3) {
         this.name = var1;
         this.spawnLocation = var2;
         this.bedLocation = var3;
      }

      @Generated
      public TeamData() {
      }
   }

   @de.marcely.bedwars.annotation.DontObfuscate.a
   public static final class WorldData {
      public String name;
      public Environment environment;

      @Generated
      public WorldData(String var1, Environment var2) {
         this.name = var1;
         this.environment = var2;
      }

      @Generated
      public WorldData() {
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
