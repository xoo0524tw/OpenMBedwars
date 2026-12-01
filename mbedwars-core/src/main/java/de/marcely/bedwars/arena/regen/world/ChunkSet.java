package de.marcely.bedwars.arena.regen.world;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.BitSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import lombok.Generated;
import de.marcely.bedwars.util.FastUtil;

public final class ChunkSet {
   private static final int REGION_SHIFT = 6;
   private static final int REGION_MASK = 63;
   private static final int CHUNKS_PER_REGION = 4096;
   private final Map<Long, ChunkSet.RegionStorage> regions = FastUtil.newLongMap();
   private final long[] rawChunks;

   public ChunkSet(long[] var1) {
      this.rawChunks = var1;
      this.addAll(var1);
   }

   public ChunkSet() {
      this.rawChunks = null;
   }

   @Nullable
   public ChunkSet.RegionStorage getRegion(int var1, int var2) {
      return this.regions.get(packCoords(var1, var2));
   }

   public void addAll(long[] var1) {
      for (long var5 : var1) {
         long var7 = chunkToRegionKey(var5);
         this.modifyRegion(var7, var2 -> var2.addChunk(var5));
      }
   }

   public void unionWith(ChunkSet var1) {
      for (Entry var3 : var1.regions.entrySet()) {
         long var4 = (Long)var3.getKey();
         ChunkSet.RegionStorage var6 = (ChunkSet.RegionStorage)var3.getValue();
         if (var6.isFull()) {
            this.regions.put(var4, ChunkSet.FullRegion.INSTANCE);
         } else {
            this.modifyRegion(var4, var1x -> var1x.orWith(var6));
         }
      }
   }

   private void modifyRegion(long var1, Consumer<ChunkSet.RegionStorage> var3) {
      this.regions.compute(var1, (var1x, var2) -> {
         if (var2 == null) {
            var2 = new ChunkSet.BitSetRegion();
         }

         if (var2.isImmutableFull()) {
            return (ChunkSet.RegionStorage)var2;
         }

         var3.accept(var2);
         return (ChunkSet.RegionStorage)(var2.isFull() ? ChunkSet.FullRegion.INSTANCE : var2);
      });
   }

   public void subtract(ChunkSet var1) {
      for (Entry var3 : var1.regions.entrySet()) {
         long var4 = (Long)var3.getKey();
         ChunkSet.RegionStorage var6 = (ChunkSet.RegionStorage)var3.getValue();
         if (var6.isFull()) {
            this.regions.remove(var4);
         } else {
            this.regions.computeIfPresent(var4, (var1x, var2) -> {
               if (var2.isImmutableFull()) {
                  var2 = ChunkSet.BitSetRegion.createFull();
               }

               var2.andNotWith(var6);
               return (ChunkSet.RegionStorage)(var2.size() == 0 ? null : var2);
            });
         }
      }
   }

   private static int chunkToLocalIndex(long var0) {
      int var2 = (int)var0;
      int var3 = (int)(var0 >> 32);
      return (var3 & 63) << 6 | var2 & 63;
   }

   private static long chunkToRegionKey(long var0) {
      int var2 = (int)var0;
      int var3 = (int)(var0 >> 32);
      int var4 = var2 >> 6;
      int var5 = var3 >> 6;
      return packCoords(var4, var5);
   }

   public static long packCoords(int var0, int var1) {
      return (long)var1 << 32 | var0 & 4294967295L;
   }

   @Generated
   public long[] getRawChunks() {
      return this.rawChunks;
   }

   public static final class FullRegion implements ChunkSet.RegionStorage {
      public static final ChunkSet.FullRegion INSTANCE = new ChunkSet.FullRegion();

      private FullRegion() {
      }

      @Override
      public int size() {
         return 4096;
      }

      @Override
      public boolean isImmutableFull() {
         return true;
      }

      @Override
      public boolean isFull() {
         return true;
      }

      @Override
      public boolean containsIndex(int var1) {
         return true;
      }

      @Override
      public void addIndex(int var1) {
         throw new UnsupportedOperationException();
      }

      @Override
      public void removeIndex(int var1) {
         throw new UnsupportedOperationException();
      }

      @Override
      public void orWith(ChunkSet.RegionStorage var1) {
         throw new UnsupportedOperationException();
      }

      @Override
      public void andNotWith(ChunkSet.RegionStorage var1) {
         throw new UnsupportedOperationException();
      }
   }

   public static final class BitSetRegion implements ChunkSet.RegionStorage {
      private final BitSet chunks;
      private int size = 0;

      public BitSetRegion() {
         this.chunks = new BitSet();
      }

      @Override
      public int size() {
         return this.size;
      }

      @Override
      public boolean isImmutableFull() {
         return false;
      }

      @Override
      public boolean isFull() {
         return this.size == 4096;
      }

      @Override
      public boolean containsIndex(int var1) {
         return this.chunks.get(var1);
      }

      @Override
      public void addIndex(int var1) {
         if (!this.chunks.get(var1)) {
            this.chunks.set(var1);
            this.size++;
         }
      }

      @Override
      public void removeIndex(int var1) {
         if (this.chunks.get(var1)) {
            this.chunks.clear(var1);
            this.size--;
         }
      }

      @Override
      public void orWith(ChunkSet.RegionStorage var1) {
         ChunkSet.BitSetRegion var2 = (ChunkSet.BitSetRegion)var1;
         this.chunks.or(var2.chunks);
         this.size = this.chunks.cardinality();
      }

      @Override
      public void andNotWith(ChunkSet.RegionStorage var1) {
         ChunkSet.BitSetRegion var2 = (ChunkSet.BitSetRegion)var1;
         this.chunks.andNot(var2.chunks);
         this.size = this.chunks.cardinality();
      }

      public static ChunkSet.BitSetRegion createFull() {
         ChunkSet.BitSetRegion var0 = new ChunkSet.BitSetRegion();
         var0.chunks.set(0, 4096);
         var0.size = 4096;
         return var0;
      }
   }

   public interface RegionStorage {
      int size();

      boolean isImmutableFull();

      boolean isFull();

      boolean containsIndex(int var1);

      default boolean containsChunk(long var1) {
         return this.containsIndex(ChunkSet.chunkToLocalIndex(var1));
      }

      void addIndex(int var1);

      default void addChunk(long var1) {
         this.addIndex(ChunkSet.chunkToLocalIndex(var1));
      }

      void removeIndex(int var1);

      void orWith(ChunkSet.RegionStorage var1);

      void andNotWith(ChunkSet.RegionStorage var1);
   }
}
