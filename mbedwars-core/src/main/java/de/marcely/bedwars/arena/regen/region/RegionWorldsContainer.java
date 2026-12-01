package de.marcely.bedwars.arena.regen.region;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.World.Environment;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.clone.ArenaCloningManager;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.arena.regen.world.ChunkSet;

public final class RegionWorldsContainer {
   private static final int WORLD_BORDER_HALF_SIZE = 131000;
   private final Consumer<World> worldDeleteHandler;
   private final Map<Environment, RegionWorldsContainer.EnvironmentPool> environments = new EnumMap<>(Environment.class);

   public int getEnvironmentCount() {
      return this.environments.size();
   }

   public int getWorldCount() {
      return this.environments.values().stream().mapToInt(var0 -> var0.worlds.size()).sum();
   }

   public int getArenaCount() {
      return this.environments.values().stream().flatMap(var0 -> var0.worlds.stream()).mapToInt(var0 -> var0.arenas.size()).sum();
   }

   public RegionFitResult allocateRegion(Arena var1, Environment var2, Function<Environment, World> var3) {
      AtomicBoolean var4 = new AtomicBoolean();
      RegionWorldsContainer.EnvironmentPool var5 = this.environments.computeIfAbsent(var2, var1x -> new RegionWorldsContainer.EnvironmentPool(this));
      RegionFitResult var6 = var5.fitOrCreateWorld(var1, () -> {
         World var3x = (World)var3.apply(var2);
         if (var3x != null) {
            return new RegionWorldsContainer.AllocatedWorld(var3x);
         }

         var4.set(true);
         return null;
      });
      if (var4.get()) {
         return new RegionFitResult((byte)2);
      } else {
         return var6 == null ? new RegionFitResult((byte)1) : var6;
      }
   }

   public void clear() {
      this.environments.clear();
   }

   public void cleanupEnvironment(Environment var1) {
      RegionWorldsContainer.EnvironmentPool var2 = this.environments.get(var1);
      if (var2 != null) {
         var2.cleanupUnusedWorlds();
      }
   }

   @Generated
   public RegionWorldsContainer(Consumer<World> var1) {
      this.worldDeleteHandler = var1;
   }

   public static final class EnvironmentPool {
      public final RegionWorldsContainer container;
      public final List<RegionWorldsContainer.AllocatedWorld> worlds = new ArrayList<>(1);

      @Nullable
      public RegionFitResult fitOrCreateWorld(Arena var1, Supplier<RegionWorldsContainer.AllocatedWorld> var2) {
         for (RegionWorldsContainer.AllocatedWorld var5 : this.worlds) {
            RegionFitResult var3;
            if ((var3 = var5.tryFitArena(var1)) != null) {
               return var3;
            }

            if (var5.isAtOrigin() && var5.isWorldValid()) {
               return null;
            }
         }

         if (new RegionWorldsContainer.AllocatedWorld(null).tryFitArena(var1) == null) {
            return null;
         }

         RegionWorldsContainer.AllocatedWorld var6 = (RegionWorldsContainer.AllocatedWorld)var2.get();
         if (var6 == null) {
            return null;
         }

         this.worlds.add(var6);
         return var6.tryFitArena(var1);
      }

      public void cleanupUnusedWorlds() {
         if (!this.worlds.isEmpty()) {
            Iterator var1 = this.worlds.iterator();

            while (var1.hasNext()) {
               RegionWorldsContainer.AllocatedWorld var2 = (RegionWorldsContainer.AllocatedWorld)var1.next();
               var2.pruneDeletedArenas();
               if (var2.arenas.isEmpty() && var2.failedFitCount >= 3) {
                  var1.remove();
                  this.container.worldDeleteHandler.accept(var2.world);
               }
            }
         }
      }

      @Generated
      public EnvironmentPool(RegionWorldsContainer var1) {
         this.container = var1;
      }
   }

   public static final class AllocatedWorld {
      public static final byte MAX_FAILED_FITS = 3;
      public final World world;
      public final List<Arena> arenas = new ArrayList<>();
      public final ChunkSet usedChunks;
      public int cursorX;
      public int cursorZ;
      public int rowMaxDepth;
      public byte failedFitCount = 0;

      public AllocatedWorld(World var1) {
         this.world = var1;
         this.cursorX = this.cursorZ = -131000;
         this.usedChunks = shouldTrackChunks() ? new ChunkSet() : null;
      }

      private static boolean shouldTrackChunks() {
         return ArenaCloningManager.supportsModernPaperAutoSave() && ConfigValue.regeneration_disable_autosave_modern_paper;
      }

      public boolean isAtOrigin() {
         return this.cursorX == -131000 && this.cursorZ == -131000;
      }

      public boolean isWorldValid() {
         return this.world == null || BukkitUtil.isWorldLoaded(this.world);
      }

      @Nullable
      public RegionFitResult tryFitArena(Arena var1) {
         if (!this.isWorldValid()) {
            return null;
         }

         int var2 = Bukkit.getViewDistance() * 16;
         int var3 = var1.getMaxCorner().getBlockX() - var1.getMinCorner().getBlockX();
         int var4 = var1.getMaxCorner().getBlockZ() - var1.getMinCorner().getBlockZ();
         int var5 = var3 + var2;
         int var6 = var4 + var2;
         if (var5 <= 262000 && var6 <= 262000) {
            if (this.cursorX + var5 > 131000) {
               this.cursorX = -131000;
               this.cursorZ = this.cursorZ + this.rowMaxDepth;
               this.rowMaxDepth = 0;
            }

            if (this.cursorZ + var6 > 131000) {
               this.failedFitCount++;
               return null;
            }

            this.rowMaxDepth = Math.max(this.rowMaxDepth, var6);

            try {
               this.arenas.add(var1);
               return new RegionFitResult(
                  (byte)0,
                  this.world,
                  this.cursorX,
                  this.cursorZ,
                  this.cursorX + var3,
                  this.cursorZ + var4,
                  this.cursorX - var1.getMinCorner().getBlockX(),
                  this.cursorZ - var1.getMinCorner().getBlockZ(),
                  () -> this.registerArenaChunks(var1)
               );
            } finally {
               this.cursorX += var5;
            }
         } else {
            this.failedFitCount++;
            return null;
         }
      }

      public void pruneDeletedArenas() {
         Iterator var1 = this.arenas.iterator();
         ArrayList var2 = new ArrayList(4);

         while (var1.hasNext()) {
            Arena var3 = (Arena)var1.next();
            if (!var3.exists()) {
               var1.remove();
               if (this.usedChunks != null) {
                  ChunkSet var4 = var3.getCloneInfo().getChunks();
                  this.usedChunks.subtract(var4);
                  var2.add(var4);
               }
            }
         }

         this.unloadChunkSets(var2);
      }

      public void registerArenaChunks(Arena var1) {
         if (this.usedChunks != null) {
            long[] var2 = var1.getRegionChunkKeys();
            ChunkSet var3 = new ChunkSet(var2);
            var1.getCloneInfo().setChunks(var3);
            this.usedChunks.unionWith(var3);
         }
      }

      public void unloadChunkSets(Collection<ChunkSet> var1) {
         if (this.usedChunks != null) {
            ArrayList var2 = new ArrayList(var1.size());

            for (ChunkSet var4 : var1) {
               var2.add(var4.getRawChunks());
            }

            Version.getInfo().getPaperHandler().loadChunksAsync(this.world, (var1x, var2x) -> this.usedChunks.getRegion(var1x, var2x), (var0, var2x) -> var2x.containsChunk(var0), var2);
         }
      }
   }
}
