package de.marcely.bedwars.arena.regen;

import de.marcely.bedwars.arena.regen.processor.RegionRegenerationProcessor.CompletionCallback;
import de.marcely.bedwars.arena.regen.SaveBlocksOperation.SaveResult;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.util.function.Consumer;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.threading.MThread;
import de.marcely.bedwars.arena.regen.processor.ClearSafelyRegenerationProcessor;
import de.marcely.bedwars.arena.regen.processor.ClearSpontaneousRegenerationProcessor;
import de.marcely.bedwars.arena.regen.processor.RegionRegenerationProcessor;
import de.marcely.bedwars.arena.regen.region.RegionContainerFile;
import de.marcely.bedwars.arena.regen.region.RegionContainerFileThreaded;
import de.marcely.bedwars.arena.regen.region.RegionContainerReadData;
import de.marcely.bedwars.arena.regen.region.RegionContainerReadResult;

public final class RegeneratorRegion extends Regenerator {
   private final Object processorLock = new Object();
   private volatile RegionRegenerationProcessor processor;
   private volatile RegionContainerReadData readData;

   public RegeneratorRegion(Arena var1, @Nullable Consumer<RegenerationResult> var2) {
      super(var1, var2);
   }

   @Override
   protected void saveBlocksToFile(File var1, SaveBlocksOperation var2) {
      RegionContainerFile var3 = RegionContainerFile.createForCurrentVersion(
         var1,
         (int)(this.arena.getMaxCorner().getX() - this.arena.getMinCorner().getX()),
         (int)(this.arena.getMaxCorner().getY() - this.arena.getMinCorner().getY()),
         (int)(this.arena.getMaxCorner().getZ() - this.arena.getMinCorner().getZ())
      );

      try {
         var3.writeFromLocation(this.arena.getMinCorner().toLocation(this.arena.getGameWorld()), () -> var2.complete(SaveResult.SUCCESS), var1x -> var2.notifyEstimatedTime(var1x));
      } catch (Exception var5) {
         var2.complete(SaveResult.UNKNOWN);
      }
   }

   @Override
   protected void startRegeneration(File var1, Runnable var2) {
      int[] var3 = new int[2];
      if (this.arena.getCloneInfo().isClone()) {
         Arena var4 = this.arena.getCloneInfo().getParentArena();
         var3[0] = this.arena.getMinCorner().getBlockX() - var4.getMinCorner().getBlockX();
         var3[1] = this.arena.getMinCorner().getBlockZ() - var4.getMinCorner().getBlockZ();
      }

      RegionContainerFileThreaded var5 = new RegionContainerFileThreaded(
         var1, var3[0], var3[1], var1x -> new MThread(de.marcely.bedwars.core.threading.MThread.ThreadType.ARENA_REGION_REGENERATION, this.arena.getName(), var1x).start(), var1x -> {
            var1x.printStackTrace();
            this.cancelWithReason("A big error occurred while loading the file");
         }
      );
      var5.readAsync(var3x -> {
         synchronized (this.processorLock) {
            if (var3x.getResult() != RegionContainerReadResult.SUCCESS) {
               if (var3x.getResult() == RegionContainerReadResult.ERROR_INVALID_MAGIC) {
                  this.cancelWithReason("An error occurred while loading the file (invalid/corrupted file?): " + var3x.getResult());
               } else if (var3x.getResult() == RegionContainerReadResult.ERROR_MINECRAFT_VERSION_UNSUPPORTED) {
                  this.cancelWithReason("An error occurred while loading the file (MCVersion: " + var3x.getMinecraftVersion() + "): " + var3x.getResult());
               } else {
                  this.cancelWithReason("An error occurred while loading the file: " + var3x.getResult());
               }
            } else {
               this.readData = var3x;
               this.processor = this.createProcessor(var3, var2);
               this.processor.run();
            }
         }
      });
   }

   private RegionRegenerationProcessor createProcessor(int[] var1, Runnable var2) {
      CompletionCallback var3 = (var2x, var3x) -> {
         if (var2x) {
            var2.run();
         } else {
            this.cancelWithReason(var3x);
         }
      };
      if (this.arena.getCloneInfo().isClone()) {
         return new ClearSafelyRegenerationProcessor(this.arena, this.readData, var3, true);
      }

      if (!ConfigValue.regeneration_region_efficient || !ClearSpontaneousRegenerationProcessor.supports(var1[0], var1[1])) {
         return new ClearSafelyRegenerationProcessor(this.arena, this.readData, var3, false);
      }

      if (this.readData.getFormatVersion() >= 4) {
         return new ClearSpontaneousRegenerationProcessor(this.arena, this.readData, var3);
      }

      Console.warnArena(
         "\"regeneration-region-efficient\" is enabled in config.yml. However, the regeneration file of the arena hasn't been updated to a newer file format. To update, use \"/bw arena saveblocks "
            + this.arena.getName()
            + "\". Using a legacy, slower regeneration method instead.",
         this.arena
      );
      return new ClearSafelyRegenerationProcessor(this.arena, this.readData, var3, false);
   }

   @Override
   protected void onCancel() {
      synchronized (this.processorLock) {
         if (this.processor != null) {
            this.processor.stop();
            this.processor = null;
            if (this.readData != null) {
               this.readData.close();
            }
         }
      }
   }
}
