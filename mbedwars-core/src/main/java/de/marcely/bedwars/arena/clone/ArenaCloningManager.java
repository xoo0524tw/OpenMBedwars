package de.marcely.bedwars.arena.clone;

import de.marcely.bedwars.core.threading.MThread.ThreadType;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.QueuedCloningArena;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.event.arena.AsyncArenaCloneQueueEvent;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.location.XYZ;
import de.marcely.bedwars.tools.location.XYZD;
import de.marcely.bedwars.tools.location.XYZYP;
import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.picker.CachedArenaCondition;
import de.marcely.bedwars.arena.regen.Regenerator;
import de.marcely.bedwars.arena.regen.region.RegionFitResult;
import de.marcely.bedwars.arena.regen.region.RegionWorldsContainer;
import de.marcely.bedwars.arena.regen.world.WorldFormatHook;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.core.threading.MThread;
import de.marcely.bedwars.event.world.WorldInit;
import de.marcely.bedwars.hologram.packet.PacketHologramSkin;
import de.marcely.bedwars.util.io.IOUtil;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.arena.ArenaData;
import de.marcely.bedwars.arena.spawner.Spawner;

public final class ArenaCloningManager implements de.marcely.bedwars.api.arena.ArenaCloningManager {
   private static final String CLONE_WORLD_PREFIX = "mbedwars-do-not-touch";
   private volatile byte state;
   private Thread workerThread = null;
   private final Map<CachedArenaCondition, List<Integer>> autoCloneTargets = new HashMap<>();
   private final Queue<NativeQueuedCloningArena> queue = new ConcurrentLinkedDeque<>();
   private final RegionWorldsContainer regionWorlds = new RegionWorldsContainer(this::deleteCloneWorld);

   public boolean isActive() {
      return this.state == 1;
   }

   public Collection<Arena> getClonedArenas() {
      return Service.arenasContainer.getAll().stream().filter(var0 -> var0.getCloneInfo().isClone()).<Arena>map(de.marcely.bedwars.arena.Arena::getApiArena).collect(Collectors.toList());
   }

   public Collection<World> getClonePurposeWorlds() {
      return Service.arenasContainer.getAll().stream().filter(var0 -> var0.getCloneInfo().isClone() && var0.getGameWorld() != null).map(var0 -> var0.getGameWorld()).distinct().collect(Collectors.toList());
   }

   public Collection<Arena> getQueue() {
      return !this.isActive() ? Collections.emptyList() : this.queue.stream().map(var0 -> var0.arena.getApiArena()).collect(Collectors.toList());
   }

   public Collection<QueuedCloningArena> getQueueEntries() {
      return !this.isActive() ? Collections.emptyList() : Collections.unmodifiableCollection(this.queue);
   }

   public boolean addToQueue(QueuedCloningArena var1) {
      Validate.notNull(var1, "entry");
      de.marcely.bedwars.arena.Arena var2 = (de.marcely.bedwars.arena.Arena)var1.getArena().getNative();
      if (this.isActive() && this.canCloneArena(var2, var1.isIgnoringLimits())) {
         this.queue.add(new NativeQueuedCloningArena(var1));
         return true;
      }

      for (Consumer var4 : var1.getCallbacks()) {
         var4.accept(Optional.empty());
      }

      return false;
   }

   public boolean removeFromQueue(Arena var1) {
      Validate.notNull(var1, "arena");
      if (!this.isActive()) {
         return false;
      }

      Iterator var2 = this.queue.iterator();

      while (var2.hasNext()) {
         if (((NativeQueuedCloningArena)var2.next()).arena.getApiArena() == var1) {
            var2.remove();
            return true;
         }
      }

      return false;
   }

   public String[] getDebugInfo() {
      return new String[]{
         "Active: " + this.isActive(),
         "State: " + this.state,
         "Thread: " + this.workerThread,
         "Enqueued: " + this.queue.size(),
         "Cloned Worlds: " + this.getClonePurposeWorlds().size(),
         "Regen Env States: " + this.regionWorlds.getEnvironmentCount(),
         "Regen Env Worlds: " + this.regionWorlds.getWorldCount(),
         "Regen Env Arenas: " + this.regionWorlds.getArenaCount()
      };
   }

   public void run() {
      if (!this.isActive()) {
         this.state = 1;
         this.cleanupOrphanedWorldFolders();
         this.autoCloneTargets.clear();

         for (Entry var2 : ConfigValue.auto_clone_mode_types.entrySet()) {
            this.autoCloneTargets
               .put(
                  new CachedArenaCondition(
                     (String)var2.getKey(), var0 -> Console.warnConfig("Failed to parse ArenaCondition for arena auto cloning! Please check your formatting.", "Main")
                  ),
                  (List<Integer>)var2.getValue()
               );
         }

         this.workerThread = new MThread(ThreadType.ARENA_AUTO_CLONING, () -> {
            try {
               NativeQueuedCloningArena var1 = null;

               while (this.state == 1) {
                  try {
                     while ((var1 = this.queue.poll()) != null) {
                        this.processQueueEntry(var1);
                        Thread.sleep(500L);
                     }

                     var1 = null;
                     this.queue.addAll(this.collectAutoCloneEntries());
                     Thread.sleep(5000L);
                  } catch (InterruptedException var7) {
                     return;
                  } catch (Exception var8) {
                     var8.printStackTrace();
                     if (var1 != null) {
                        var1.completeCallbacks(null);
                     }

                     Util.sleepQuietly(5000L);
                  }
               }
            } finally {
               this.state = -2;
            }
         });
         this.workerThread.start();
      }
   }

   public synchronized void stop() {
      if (this.isActive()) {
         this.state = -1;
         this.workerThread.interrupt();

         while (this.state == -1) {
            Util.sleepQuietly(1L);
         }

         try { if (false) throw (InterruptedException)null;
            Service.synchronizer.runOnMainThreadAndWait(this::shutdownCleanup);
         } catch (InterruptedException var2) {
         }

         this.state = 0;
         this.workerThread = null;
      }
   }

   public void cleanupOrphanedWorldFolders() {
      for (File var4 : Bukkit.getWorldContainer().listFiles()) {
         if (var4.isDirectory()) {
            File var5 = new File(var4, "mbedwars-do-not-touch");
            File var6 = new File(var4, "uid.dat");
            if (var5.exists() && var6.exists()) {
               World var7 = BukkitUtil.getWorldByFolder(var4);
               if (var7 == null || evacuateAndUnloadWorld(var7)) {
                  IOUtil.deleteRecursively(var4);
               }
            }
         }
      }
   }

   private void shutdownCleanup() {
      for (de.marcely.bedwars.arena.Arena var2 : new ArrayList<>(Service.arenasContainer.getAll())) {
         if (var2.getCloneInfo().isClone()) {
            var2.delete((CommandSenderWrapper)null, true);
         }
      }

      for (World var4 : this.getClonePurposeWorlds()) {
         this.deleteCloneWorld(var4);
      }

      this.regionWorlds.clear();
      this.queue.forEach(var0 -> var0.completeCallbacks(null));
      this.queue.clear();
   }

   private void processQueueEntry(NativeQueuedCloningArena var1) {
      boolean var2 = false;

      try {
         de.marcely.bedwars.arena.Arena var3 = var1.arena;
         if (this.canCloneArena(var3, true)) {
            String var4 = null;
            int var5 = 1;

            while (var4 == null || Service.arenasContainer.getArenaByExactName(var4) != null) {
               var4 = var3.getName() + "#" + var5++;
            }

            de.marcely.bedwars.arena.Arena var9 = ArenaData.cloneArena(var3, var4, true, var2x -> {
               if (!var2x.hasCustomName()) {
                  var2x.setCustomName(var3.getDisplayName());
                  var2x.setHasCustomName(true);
               }

               if (var1.getApplyingPlayersPerTeam() != null) {
                  var2x.setPlayersPerTeam(var1.getApplyingPlayersPerTeam());
               }

               if (var2x.getMinPlayers() > var2x.getMaxPlayers()) {
                  var2x.setMinPlayers(var2x.getMaxPlayers());
               }
            });
            Service.synchronizer.runOnMainThread(() -> this.prepareClonedArena(var9, var1));
            var2 = true;
            return;
         }
      } finally {
         if (!var2) {
            var1.completeCallbacks(null);
         }
      }
   }

   private void prepareClonedArena(de.marcely.bedwars.arena.Arena var1, NativeQueuedCloningArena var2) {
      var1.setStatus(ArenaStatus.STOPPED, false, true, false);
      switch (var1.getRegenerationType()) {
         case WORLD:
            this.setupWorldClone(var1, var2);
            break;
         case REGION:
            this.setupRegionClone(var1, var2);
            break;
         default:
            var1.delete((CommandSenderWrapper)null, true);
            var2.completeCallbacks(null);
      }
   }

   private void setupWorldClone(de.marcely.bedwars.arena.Arena var1, NativeQueuedCloningArena var2) {
      de.marcely.bedwars.arena.Arena var3 = var2.arena;
      if (var3.usesCustomWorldFormat()) {
         WorldFormatHook var6 = Service.hookManager.getWorldFormatHook(var3.getCustomWorldFormat());
         if (var6 == null) {
            var1.delete((CommandSenderWrapper)null, true);
            var2.completeCallbacks(null);
         } else {
            String var5 = this.nextCloneWorldName();
            var1.setGameWorldName(var5);
            var6.ensureWorldLoaded(var5, Regenerator.getSaveFile(var3), var1.getCustomWorldProperties(), var4x -> {
               if (var4x.isPresent()) {
                  ((Exception)var4x.get()).printStackTrace();
                  var1.delete((CommandSenderWrapper)null, true);
                  var2.completeCallbacks(null);
               } else {
                  World var5x = Bukkit.getWorld(var5);
                  if (var5x == null) {
                     var1.delete((CommandSenderWrapper)null, true);
                     var2.completeCallbacks(null);
                  } else {
                     var1.setWorld(var5x);
                     this.finalizeWorldClone(var1, var2);
                  }
               }
            });
         }
      } else {
         World var4 = this.createCloneWorld(var1.getGameWorldEnvironment());
         if (var4 == null) {
            var1.delete((CommandSenderWrapper)null, true);
            var2.completeCallbacks(null);
         } else {
            var1.setWorld(var4);
            this.finalizeWorldClone(var1, var2);
         }
      }
   }

   private void finalizeWorldClone(de.marcely.bedwars.arena.Arena var1, NativeQueuedCloningArena var2) {
      de.marcely.bedwars.arena.Arena var3 = var2.arena;
      var1.regenerate(var4 -> {
         if (!var4.isSuccess()) {
            var1.delete((CommandSenderWrapper)null, true);
            var2.completeCallbacks(null);
         } else {
            World var5 = var3.getGameWorld();
            World var6 = var1.getGameWorld();
            this.copyHolograms(var1, var5, var6, var0 -> true, var0 -> var0.getLocation());
            if (var3.getLobbyLocation().getWorldName() != null && var5.getName().equals(var3.getLobbyLocation().getWorldName())) {
               var1.getLobbyLocation().setWorldName(var6.getName());
            }

            BukkitUtil.copyWorldProperties(var5, var6);
            var2.completeCallbacks(var1);
         }
      }, null);
   }

   private void setupRegionClone(de.marcely.bedwars.arena.Arena var1, NativeQueuedCloningArena var2) {
      de.marcely.bedwars.arena.Arena var3 = var2.arena;
      RegionFitResult var4 = this.regionWorlds.allocateRegion(var1, var1.getGameWorldEnvironment(), this::createCloneWorld);
      if (var4.getState() != 0) {
         if (var4.getState() == 2) {
            var1.delete((CommandSenderWrapper)null, true);
            var2.completeCallbacks(null);
         }

         throw new IllegalStateException("Arena is way too large! It wouldn't fit inside a bedrock world");
      } else {
         var1.setWorld(var4.getWorld());
         var1.setRegionCorners(new XYZ(var4.getMinX(), var1.getMinCorner().getY(), var4.getMinZ()), new XYZ(var4.getMaxX(), var1.getMaxCorner().getY(), var4.getMaxZ()));
         if (var3.getSpectatorLocation() != null) {
            var1.setSpectatorLocation(var3.getSpectatorLocation().clone().add(var4.getDeltaX(), 0.0, var4.getDeltaZ()));
         }

         Location var5 = var3.getLobbyLocation().getIfLoaded();
         if (var5 != null && var3.isInside(var5)) {
            var5 = var5.clone();
            var5.setWorld(var4.getWorld());
            var5.add(var4.getDeltaX(), 0.0, var4.getDeltaZ());
            var1.setLobbyLocation(var5);
         }

         for (Team var7 : var1.getTeamsHandler().getEnabledTeams()) {
            XYZYP var8 = var1.getTeamsHandler().getSpawnLocation(var7);
            XYZD var9 = var1.getTeamsHandler().getBedLocation(var7);
            if (var8 != null) {
               var1.getTeamsHandler().setSpawnLocation(var8.clone().add(var4.getDeltaX(), 0.0, var4.getDeltaZ()), var7);
            }

            if (var9 != null) {
               var1.getTeamsHandler().setBedLocation(var9.clone().add(var4.getDeltaX(), 0.0, var4.getDeltaZ()), var7);
            }
         }

         new ArrayList<>(var1.getSpawners()).forEach(Spawner::remove);

         for (Spawner var12 : var3.getSpawners()) {
            XYZ var13 = var12.getLocation();
            var1.getApiArena().addSpawner(var13.clone().add(var4.getDeltaX(), 0.0, var4.getDeltaZ()), var12.getInternalDropType());
         }

         this.copyHolograms(var1, var3.getGameWorld(), var1.getGameWorld(), var1x -> var3.isInside(var1x.getLocation()), var1x -> var1x.getLocation().add(var4.getDeltaX(), 0.0, var4.getDeltaZ()));
         var4.getOnCornersSet().run();
         var1.regenerate(var2x -> {
            if (!var2x.isSuccess()) {
               var1.delete((CommandSenderWrapper)null, true);
               var2.completeCallbacks(null);
            } else {
               var2.completeCallbacks(var1);
            }
         }, null);
      }
   }

   private Collection<NativeQueuedCloningArena> collectAutoCloneEntries() {
      ArrayDeque var1 = new ArrayDeque();

      for (de.marcely.bedwars.arena.Arena var3 : Service.arenasContainer.getAll()) {
         if (this.canCloneArena(var3, false)) {
            if (this.autoCloneTargets.isEmpty()) {
               var1.add(new NativeQueuedCloningArena(var3, null));
            } else {
               Integer var4 = null;
               int var5 = Integer.MAX_VALUE;

               for (Entry<CachedArenaCondition, List<Integer>> var7 : this.autoCloneTargets.entrySet()) {
                  ArenaConditionGroup var8 = var7.getKey().getConditionGroup();
                  if (var8 != null && var8.check((Arena)var3.getApiArena())) {
                     for (int var10 : var7.getValue()) {
                        int var11 = this.countActiveClonesForSize(var3, var10);
                        if (var11 < var5) {
                           var4 = var10;
                           var5 = var11;
                        }
                     }
                  }
               }

               var1.add(new NativeQueuedCloningArena(var3, var4));
            }
         }
      }

      if (BukkitUtil.hasRegisteredListeners(AsyncArenaCloneQueueEvent.getHandlerList())) {
         AsyncArenaCloneQueueEvent var12 = new AsyncArenaCloneQueueEvent(new ArrayDeque(var1));
         Bukkit.getPluginManager().callEvent(var12);
         return var12.isCancelled()
            ? Collections.emptyList()
            : var12.getAddingQueue()
               .stream()
               .map(var0 -> var0 instanceof NativeQueuedCloningArena ? (NativeQueuedCloningArena)var0 : new NativeQueuedCloningArena(var0))
               .collect(Collectors.toList());
      } else {
         return var1;
      }
   }

   private int countActiveClonesForSize(de.marcely.bedwars.arena.Arena var1, int var2) {
      int var3 = 0;
      if (var1.getPlayersPerTeam() == var2 && (var1.getStatus() == ArenaStatus.LOBBY || var1.getStatus() == ArenaStatus.RESETTING)) {
         var3++;
      }

      for (de.marcely.bedwars.arena.Arena var5 : var1.getCloneInfo().getClones()) {
         if (var5.getPlayersPerTeam() == var2 && (var5.getStatus() == ArenaStatus.LOBBY || var5.getStatus() == ArenaStatus.RESETTING)) {
            var3++;
         }
      }

      for (NativeQueuedCloningArena var7 : this.queue) {
         if (var7.arena == var1 && Integer.valueOf(var2).equals(var7.getApplyingPlayersPerTeam())) {
            var3++;
         }
      }

      return var3;
   }

   private boolean canCloneArena(de.marcely.bedwars.arena.Arena var1, boolean var2) {
      if (var1.getCloneInfo().isClone() || !var1.getRegenerationType().isNormal() || var1.getStatus() == ArenaStatus.STOPPED) {
         return false;
      }

      if (var1.getRegenerationType() == RegenerationType.WORLD && var1.usesCustomWorldFormat() && !Service.hookManager.hasWorldFormatHook(var1.getCustomWorldFormat())) {
         return false;
      }

      if (!var1.exists()) {
         return false;
      }

      if (ConfigValue.auto_cloning_excluded_arenas.contains(var1.getName().toLowerCase())) {
         return false;
      }

      if (!var2) {
         int var3 = (int)this.queue.stream().filter(var1x -> var1x.arena == var1).count();
         Collection<de.marcely.bedwars.arena.Arena> var4 = var1.getCloneInfo().getClones();
         if (ConfigValue.auto_cloning_max_per_arena >= 1 && var4.size() + var3 >= ConfigValue.auto_cloning_max_per_arena) {
            return false;
         }

         int var5 = (int)var4.stream().filter(var0 -> var0.getStatus() == ArenaStatus.LOBBY || var0.getStatus() == ArenaStatus.RESETTING).count();
         if (ConfigValue.auto_cloning_lobby_arenas_exclude_full) {
            var5 -= (int)var4.stream().filter(var0 -> var0.getStatus() == ArenaStatus.LOBBY).filter(var1x -> var1x.getMaxPlayers() == var1.getPlayersHandler().size()).count();
         }

         return var5 + var3 < ConfigValue.auto_cloning_lobby_arenas_count;
      } else {
         return true;
      }
   }

   private String nextCloneWorldName() {
      int var2 = 1;

      String var1;
      do {
         var1 = ConfigValue.auto_cloning_world_prefix + var2++;
      } while (Bukkit.getWorld(var1) != null);

      return var1;
   }

   public boolean isCloneWorldName(String var1) {
      return !var1.startsWith(ConfigValue.auto_cloning_world_prefix) ? false : StringUtil.isInt(var1.replace(ConfigValue.auto_cloning_world_prefix, ""));
   }

   @Nullable
   private World createCloneWorld(Environment var1) {
      String var2 = this.nextCloneWorldName();
      WorldInit.disableSpawnInMemoryOnInit(var2);
      WorldCreator var3 = new WorldCreator(var2).environment(var1).generator(Version.getHandler().createVoidChunkGenerator());
      World var4 = BukkitUtil.createWorld(var3);
      if (!supportsModernPaperAutoSave() || ConfigValue.regeneration_disable_autosave_modern_paper) {
         var4.setAutoSave(false);
      }

      try {
         new File(var4.getWorldFolder(), "mbedwars-do-not-touch").createNewFile();
         return var4;
      } catch (Exception var6) {
         if (evacuateAndUnloadWorld(var4)) {
            IOUtil.deleteRecursively(var4.getWorldFolder());
         }

         var6.printStackTrace();
         return null;
      }
   }

   private void copyHolograms(de.marcely.bedwars.arena.Arena var1, World var2, World var3, Predicate<HologramEntity> var4, Function<HologramEntity, Location> var5) {
      ImplWorldStorage var6 = ImplWorldStorage.getOrLoad(var2);
      ArrayList<HologramEntity> var7 = new ArrayList<>();

      for (HologramEntity var9 : var6.getHolograms()) {
         if (var9.isPersistent() && var4.test(var9)) {
            Location var10 = (Location)var5.apply(var9);
            ImplWorldStorage var11 = ImplWorldStorage.getOrLoad(var3);
            var10.setWorld(var3);
            HologramEntity var12 = var11.spawnHologram(var9.getSkinType(), var10);
            JsonObject var13 = new JsonObject();
            var7.add(var12);
            var12.setPersistent(false);
            var12.setControllerType(var9.getControllerType());
            ((PacketHologramSkin)var12.getSkin()).copyFrom((PacketHologramSkin)var9.getSkin());

            try {
               var9.getController().serialize(var13);
               var12.getController().deserialize(var13);
            } catch (Exception var15) {
               var15.printStackTrace();
            }
         }
      }

      var1.getCloneInfo().setHolograms(var7.toArray(new HologramEntity[0]));
   }

   public void cleanupDeletedClone(de.marcely.bedwars.arena.Arena var1) {
      World var2 = var1.getGameWorld();
      RegenerationType var3 = var1.getRegenerationType();
      ArenaCloneInfo.detachClone(var1);
      if (var2 != null) {
         if (var3 == RegenerationType.WORLD) {
            this.deleteCloneWorld(var2);
         } else if (var3 == RegenerationType.REGION) {
            this.regionWorlds.cleanupEnvironment(var2.getEnvironment());
         }

         if (BukkitUtil.isWorldLoaded(var2)) {
            for (HologramEntity var7 : var1.getCloneInfo().getHolograms()) {
               var7.remove();
            }
         }
      }
   }

   private void deleteCloneWorld(World var1) {
      if (var1 != null && Bukkit.getWorld(var1.getUID()) == var1) {
         WorldFormatHook var2 = Service.hookManager.getHooks(WorldFormatHook.class).stream().filter(var1x -> var1x.isFormatWorld(var1)).findFirst().orElse(null);
         boolean var3 = var2 != null;
         if (!var3) {
            File var4 = var1.getWorldFolder();
            File var5 = new File(var4, "mbedwars-do-not-touch");
            File var6 = new File(var4, "region");
            if (!var5.exists() || !var6.exists()) {
               return;
            }
         } else if (!var2.isLoaded(var1)) {
            return;
         }

         if (evacuateAndUnloadWorld(var1)) {
            if (!var3) {
               IOUtil.deleteRecursively(var1.getWorldFolder());
            }
         }
      }
   }

   private static boolean evacuateAndUnloadWorld(World var0) {
      for (Player var2 : var0.getPlayers()) {
         var2.teleport(BukkitUtil.getMainWorld().getSpawnLocation());
      }

      return Bukkit.unloadWorld(var0, false);
   }

   public static boolean supportsModernPaperAutoSave() {
      return Version.getInfo().isPaper() && Version.getInfo().isAtLeast(Version.R3_19);
   }
}
