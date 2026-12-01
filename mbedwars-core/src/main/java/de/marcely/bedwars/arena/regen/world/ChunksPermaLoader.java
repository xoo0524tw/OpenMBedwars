package de.marcely.bedwars.arena.regen.world;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import lombok.Generated;
import org.apache.commons.lang.mutable.MutableInt;
import org.bukkit.Chunk;
import org.bukkit.World;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.nms.handler.VersionHandler14;

public final class ChunksPermaLoader {
   private final Map<World, Map<ChunksPermaLoader.ChunkCoord, MutableInt>> retainedChunksByWorld = new IdentityHashMap<>();

   public void retainChunk(World var1, ChunksPermaLoader.ChunkCoord var2) {
      this.retainedChunksByWorld.compute(var1, (var3, var4) -> {
         if (var4 == null) {
            var4 = new HashMap<>();
         }

         MutableInt var5 = var4.computeIfAbsent(var2, var0 -> new MutableInt());
         if (var5.intValue() == 0) {
            this.forceLoadChunk(var1, var2);
         }

         var5.increment();
         return var4;
      });
   }

   public void releaseChunk(World var1, ChunksPermaLoader.ChunkCoord var2) {
      this.retainedChunksByWorld.computeIfPresent(var1, (var3, var4) -> {
         MutableInt var5 = var4.computeIfPresent(var2, (var0, var1xx) -> {
            var1xx.decrement();
            return (MutableInt)(var1xx.intValue() <= 0 ? null : var1xx);
         });
         if (var5 == null) {
            this.unforceLoadChunk(var1, var2);
         }

         return var4.isEmpty() ? null : var4;
      });
   }

   public void clearWorld(World var1) {
      this.retainedChunksByWorld.remove(var1);
   }

   public boolean isChunkLoaded(Chunk var1) {
      Map var2 = this.retainedChunksByWorld.get(var1.getWorld());
      return var2 != null ? var2.containsKey(new ChunksPermaLoader.ChunkCoord(var1)) : false;
   }

   private void forceLoadChunk(World var1, ChunksPermaLoader.ChunkCoord var2) {
      if (!this.isLegacyVersion()) {
         BukkitUtil.getChunkAsync(var1, var2.x, var2.z, var2x -> ((VersionHandler14)Version.getHandler()).addChunkTicket(var1, var2.x, var2.z, MBedwars.instance));
      }
   }

   private void unforceLoadChunk(World var1, ChunksPermaLoader.ChunkCoord var2) {
      if (!this.isLegacyVersion()) {
         ((VersionHandler14)Version.getHandler()).removeChunkTicket(var1, var2.x, var2.z, MBedwars.instance);
      }
   }

   public boolean isLegacyVersion() {
      return Version.getInfo().getMajorVersion() < 14;
   }

   public ChunksPermaLoader.ChunkTracker createTracker() {
      return new ChunksPermaLoader.ChunkTracker();
   }

   public Set<World> getTrackedWorlds() {
      return this.retainedChunksByWorld.keySet();
   }

   public static final class ChunkCoord {
      private final int x;
      private final int z;

      public ChunkCoord(Chunk var1) {
         this(var1.getX(), var1.getZ());
      }

      @Generated
      public ChunkCoord(int var1, int var2) {
         this.x = var1;
         this.z = var2;
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         }

         if (!(var1 instanceof ChunksPermaLoader.ChunkCoord)) {
            return false;
         }

         ChunksPermaLoader.ChunkCoord var2 = (ChunksPermaLoader.ChunkCoord)var1;
         return this.x != var2.x ? false : this.z == var2.z;
      }

      @Generated
      @Override
      public int hashCode() {
         byte var1 = 59;
         int var2 = 1;
         var2 = var2 * 59 + this.x;
         return var2 * 59 + this.z;
      }

      @Generated
      @Override
      public String toString() {
         return "ChunksPermaLoader.ChunkCoord(x=" + this.x + ", z=" + this.z + ")";
      }
   }

   public final class ChunkTracker {
      private Set<ChunksPermaLoader.ChunkCoord> chunks = Collections.emptySet();
      private World world;

      public void updateChunks(@Nullable World var1, Set<ChunksPermaLoader.ChunkCoord> var2) {
         if (var1 != this.world) {
            if (this.world != null) {
               this.chunks.forEach(var1x -> this.getParent().releaseChunk(this.world, var1x));
            }

            if (var1 != null) {
               var2.forEach(var2x -> this.getParent().retainChunk(var1, var2x));
            }

            this.world = var1;
            this.chunks = var2;
         } else if (var1 != null) {
            for (ChunksPermaLoader.ChunkCoord var4 : var2) {
               if (!this.chunks.contains(var4)) {
                  this.getParent().retainChunk(var1, var4);
               }
            }

            for (ChunksPermaLoader.ChunkCoord var6 : this.chunks) {
               if (!var2.contains(var6)) {
                  this.getParent().releaseChunk(var1, var6);
               }
            }

            this.chunks = var2;
         }
      }

      public Collection<ChunksPermaLoader.ChunkCoord> getChunks() {
         return this.chunks;
      }

      private ChunksPermaLoader getParent() {
         return ChunksPermaLoader.this;
      }
   }
}
