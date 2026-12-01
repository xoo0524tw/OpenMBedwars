package de.marcely.bedwars.nms.paper;

import ca.spottedleaf.moonrise.patches.chunk_system.queue.ChunkUnloadQueue;
import ca.spottedleaf.moonrise.patches.chunk_system.queue.ChunkUnloadQueue.SectionToUnload;
import ca.spottedleaf.moonrise.patches.chunk_system.queue.ChunkUnloadQueue.UnloadSection;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import de.marcely.bedwars.nms.PaperHandler;
import de.marcely.bedwars.util.ReflectionUtil;

public final class HardForkPaperHandler extends PaperHandler {
   @Nullable
   private final Field unloadQueueField;
   @Nullable
   private final Field autoSaveQueueField;

   public HardForkPaperHandler() {
      Field var1 = null;
      Field var2 = null;

      try {
         var1 = ReflectionUtil.getDeclaredField(ChunkHolderManager.class, "unloadQueue");
         var2 = ReflectionUtil.getDeclaredField(ChunkHolderManager.class, "autoSaveQueue");
      } catch (NoClassDefFoundError var4) {
      }

      this.unloadQueueField = var1;
      this.autoSaveQueueField = var2;
   }

   @Override
   public boolean isSupported() {
      return true;
   }

   @Override
   public void getChunkAtAsync(World var1, int var2, int var3, Consumer<Chunk> var4) {
      var1.getChunkAtAsync(var2, var3, true, var4);
   }

   @Override
   public void teleportAsync(Entity var1, Location var2, @Nullable Consumer<Boolean> var3) {
      CompletableFuture var4 = var1.teleportAsync(var2);
      if (var3 != null) {
         var4.thenAccept(var3);
      }
   }

   @Override
   public <T> void loadChunksAsync(World var1, PaperHandler.SectionDataSupplier<T> var2, PaperHandler.ChunkLoadPredicate<T> var3, Collection<long[]> var4) {
      if (!var1.isAutoSave()) {
         if (this.unloadQueueField != null && this.autoSaveQueueField != null) {
            try {
               ServerLevel var5 = (ServerLevel)var1.getClass().getMethod("getHandle").invoke(var1);
               ChunkHolderManager var6 = var5.moonrise$getChunkTaskScheduler().chunkHolderManager;
               ChunkUnloadQueue var7 = (ChunkUnloadQueue)this.unloadQueueField.get(var6);

               for (SectionToUnload var10 : var7.retrieveForAllRegions()) {
                  int var11 = var10.sectionX();
                  int var12 = var10.sectionZ();
                  UnloadSection var13 = var7.getSectionUnsynchronized(var11, var12);
                  if (var13 != null) {
                     T var14 = var2.test(var11, var12);
                     if (var14 == null) {
                        var7.removeSection(var11, var12);
                     } else {
                        var13.chunks.removeIf(var2x -> var3.test(var2x, var14));
                        if (var13.chunks.isEmpty()) {
                           var7.removeSection(var10.sectionX(), var10.sectionZ());
                        }
                     }
                  }
               }

               for (long[] var20 : var4) {
                  for (long var24 : var20) {
                     int var15 = (int)var24;
                     int var16 = (int)(var24 >> 32);
                     var7.addChunk(var15, var16);
                  }
               }

               var6.processUnloads();
               Collection var19 = (Collection)this.autoSaveQueueField.get(var6);
               var19.clear();
            } catch (Exception var17) {
               var17.printStackTrace();
            }
         }
      }
   }
}
