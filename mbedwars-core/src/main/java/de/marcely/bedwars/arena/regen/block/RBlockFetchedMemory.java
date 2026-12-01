package de.marcely.bedwars.arena.regen.block;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.location.IntXYZ;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.Generated;

public final class RBlockFetchedMemory {
   private static final byte MAX_BUFFERED_SECTIONS = 5;
   private final RBlockFetcher fetcher;
   private final Map<IntXYZ, RBlockFetchedMemory.ChunkSection> sections = new ConcurrentHashMap<>();
   private final Object bufferLock = new Object();
   private final AtomicInteger bufferedSectionCount = new AtomicInteger();
   private volatile boolean finished = false;
   private volatile RBlockFetchedMemory.ChunkSection activeSection = null;

   public RBlockFetchedMemory(RBlockFetcher var1) {
      this.fetcher = var1;
   }

   public void fetchNext() { try {
      if (!this.finished) {
         if (this.bufferedSectionCount.get() >= 5) {
            synchronized (this.bufferLock) {
               this.bufferLock.wait();
            }
         }

         while (this.fetcher.hasNextReady()) {
            RBlock var7 = this.fetcher.fetchNextBlock();
            if (var7 == null) {
               this.finished = true;
               this.activeSection = null;
               return;
            }

            int var2 = var7.getRawX() >> 4;
            int var3 = var7.getRawZ() >> 4;
            byte var4 = (byte)(var7.getY() >> 4);
            RBlockFetchedMemory.ChunkSection var5 = this.sections.computeIfAbsent(new IntXYZ(var2, var4, var3), var3x -> new RBlockFetchedMemory.ChunkSection(var2, var4, var3));
            if (this.activeSection != var5) {
               this.bufferedSectionCount.incrementAndGet();
               this.activeSection = var5;
            }

            var5.putBlock(var7);
         }
      }
    } catch (Throwable _st) { throw RBlockFetchedMemory._sneakyThrow(_st); } }

   public int getBufferedSectionCount() {
      return this.bufferedSectionCount.get();
   }

   public boolean isBufferReady() {
      return this.bufferedSectionCount.get() >= 2 || this.finished;
   }

   @Nullable
   public RBlockFetchedMemory.ChunkSection pollSection(int var1, int var2, int var3) {
      if (this.activeSection != null && this.activeSection.matchesCoords(var1, var2, var3)) {
         return null;
      }

      RBlockFetchedMemory.ChunkSection var4 = this.sections.remove(new IntXYZ(var1, var3, var2));
      if (var4 == null) {
         return null;
      }

      this.bufferedSectionCount.decrementAndGet();
      synchronized (this.bufferLock) {
         this.bufferLock.notify();
         return var4;
      }
   }

   public boolean hasSection(int var1, int var2, int var3) {
      return this.sections.containsKey(new IntXYZ(var1, var3, var2));
   }

   public static final class ChunkSection {
      private final int sectionX;
      private final int sectionY;
      private final int sectionZ;
      private final RBlock[][][] blocks = new RBlock[16][16][16];

      @Nullable
      public RBlock getBlock(int var1, int var2, int var3) {
         return this.blocks[Math.floorMod(var1, 16)][Math.floorMod(var2, 16)][Math.floorMod(var3, 16)];
      }

      public void putBlock(RBlock var1) {
         this.blocks[Math.floorMod(var1.getX(), 16)][Math.floorMod(var1.getY(), 16)][Math.floorMod(var1.getZ(), 16)] = var1;
      }

      public boolean matchesCoords(int var1, int var2, int var3) {
         return this.sectionX == var1 && this.sectionZ == var2 && this.sectionY == var3;
      }

      @Generated
      public ChunkSection(int var1, int var2, int var3) {
         this.sectionX = var1;
         this.sectionY = var2;
         this.sectionZ = var3;
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
