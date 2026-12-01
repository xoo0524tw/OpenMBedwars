package de.marcely.bedwars.arena.regen.region;

import java.io.File;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import lombok.Generated;
import de.marcely.bedwars.arena.regen.block.RBlock;
import de.marcely.bedwars.arena.regen.block.RBlockFetchedMemory;
import de.marcely.bedwars.arena.regen.block.RBlockFetcher;

public final class RegionContainerFileThreaded {
   private final File file;
   private final int offsetX;
   private final int offsetZ;
   private final Executor executor;
   private final Consumer<Exception> errorHandler;

   public void readAsync(Consumer<RegionContainerReadData> var1) {
      this.executor.execute(() -> {
         try { if (false) throw (InterruptedException)null;
            this.readAndStream(var1);
         } catch (InterruptedException var3) {
         } catch (Exception var4) {
            this.errorHandler.accept(var4);
         }
      });
   }

   private void readAndStream(Consumer<RegionContainerReadData> var1) {
      RegionContainerReadData var2 = RegionContainerFile.readFromFile(this.file, this.offsetX, this.offsetZ);
      if (var2.getFetcher() == null) {
         var1.accept(var2);
      } else {
         RBlockFetcher var3 = var2.getFetcher();
         RegionContainerFileThreaded.QueuedBlockFetcher var4 = new RegionContainerFileThreaded.QueuedBlockFetcher(var3, var2);
         var2.setFetcher(var4);
         var1.accept(var2);
         var4.pumpBlocks();
      }
   }

   @Generated
   public RegionContainerFileThreaded(File var1, int var2, int var3, Executor var4, Consumer<Exception> var5) {
      this.file = var1;
      this.offsetX = var2;
      this.offsetZ = var3;
      this.executor = var4;
      this.errorHandler = var5;
   }

   public static final class QueuedBlockFetcher implements RBlockFetcher {
      private final RBlockFetcher delegateFetcher;
      private final RegionContainerReadData readData;
      private final BlockingQueue<RBlock> blockQueue = new ArrayBlockingQueue<>(100);

      public boolean hasNextReady() {
         return !this.blockQueue.isEmpty();
      }

      public RBlock fetchNextBlock() { try {
         RBlock var1 = this.blockQueue.take();
         return var1.isSentinel() ? null : var1;
       } catch (Throwable _st) { throw RegionContainerFileThreaded._sneakyThrow(_st); } }

      public void pumpBlocks() { try {
         RBlockFetchedMemory var1 = this.readData.getFetchedMemory();

         while (true) {
            RBlock var2 = this.delegateFetcher.fetchNextBlock();
            if (var1 != null && (this.blockQueue.remainingCapacity() == 0 || !var1.isBufferReady())) {
               var1.fetchNext();
            }

            if (var2 == null) {
               this.blockQueue.put(RBlock.sentinel());
               if (var1 != null) {
                  var1.fetchNext();
               }

               return;
            }

            this.blockQueue.put(var2);
         }
       } catch (Throwable _st) { throw RegionContainerFileThreaded._sneakyThrow(_st); } }

      @Generated
      public QueuedBlockFetcher(RBlockFetcher var1, RegionContainerReadData var2) {
         this.delegateFetcher = var1;
         this.readData = var2;
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
