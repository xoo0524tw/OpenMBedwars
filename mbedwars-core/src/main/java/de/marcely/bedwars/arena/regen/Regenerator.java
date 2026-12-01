package de.marcely.bedwars.arena.regen;

import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import lombok.Generated;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;

public abstract class Regenerator {
   protected final Arena arena;
   private final Consumer<RegenerationResult> callback;
   private final Object stateLock = new Object();
   private boolean ok;
   private Instant startTime;
   private final List<Runnable> callbacks = new ArrayList<>();

   public Regenerator(Arena var1, @Nullable Consumer<RegenerationResult> var2) {
      this.arena = var1;
      this.callback = var2;
   }

   protected abstract void startRegeneration(File var1, Runnable var2);

   protected abstract void onCancel();

   protected abstract void saveBlocksToFile(File var1, SaveBlocksOperation var2);

   private void finish(boolean var1, @Nullable String var2) {
      synchronized (this.stateLock) {
         if (this.ok) {
            Duration var4 = Duration.between(this.startTime, Instant.now());
            this.ok = false;
            Service.synchronizer.runOnMainThread(() -> {
               if (var1) {
                  for (Team var5 : this.arena.getTeamsHandler().getEnabledTeams()) {
                     this.arena.getTeamsHandler().placeBedBlocks(var5);
                  }
               }

               if (this.callback != null) {
                  try {
                     this.callback.accept(new RegenerationResult(var1, var2, var4));
                  } catch (Throwable var6) {
                     var6.printStackTrace();
                  }
               }
            });
         }
      }
   }

   public boolean run() {
      synchronized (this.stateLock) {
         if (!this.ok && this.startTime == null) {
            this.ok = true;
            this.startTime = Instant.now();
            this.startRegeneration(this.getFile(), () -> this.finish(true, null));
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean cancel() {
      return this.cancelWithReason("Cancelled");
   }

   public boolean cancelWithReason(String var1) {
      synchronized (this.stateLock) {
         if (!this.ok) {
            return false;
         }

         this.onCancel();
         this.finish(false, var1);
         return true;
      }
   }

   public void saveBlocks(SaveBlocksOperation var1) {
      this.saveBlocksToFile(this.getFile(), var1);
   }

   public File getFile() {
      return getSaveFile(this.arena);
   }

   public static File getSaveFile(Arena var0) {
      String var1;
      if (var0.getRegenerationType() == RegenerationType.REGION) {
         var1 = "bin";
      } else {
         if (var0.getRegenerationType() != RegenerationType.WORLD) {
            throw new IllegalArgumentException("Regeneration-type does not have a file");
         }

         if (var0.usesCustomWorldFormat()) {
            var1 = var0.getCustomWorldFormat().getFileExtension();
         } else {
            var1 = "zip";
         }
      }

      return new File(var0.getFolder(), "match-blocks." + var1);
   }

   @Nullable
   public static Regenerator create(RegenerationType var0, Arena var1, @Nullable Consumer<RegenerationResult> var2) {
      switch (var0) {
         case REGION:
            return new RegeneratorRegion(var1, var2);
         case WORLD:
            return new RegeneratorWorld(var1, var2);
         default:
            return null;
      }
   }

   @Generated
   public Arena getArena() {
      return this.arena;
   }

   @Generated
   public List<Runnable> getCallbacks() {
      return this.callbacks;
   }
}
