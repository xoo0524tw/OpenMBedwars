package de.marcely.bedwars.arena.regen.processor;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.nms.handler.VersionHandler14;
import de.marcely.bedwars.util.CryptoUtil;
import de.marcely.bedwars.arena.regen.region.RegionContainerReadData;

public abstract class RegionRegenerationProcessor {
   protected final int maxTickTimeMs = (int)(ConfigValue.regeneration_speed_percentage * 0.5);
   protected final Arena arena;
   protected final RegionContainerReadData readData;
   protected final RegionRegenerationProcessor.CompletionCallback callback;
   protected boolean ok;
   protected BukkitTask tickTask;
   protected Chunk[] preloadedChunks;

   public RegionRegenerationProcessor(Arena var1, RegionContainerReadData var2, RegionRegenerationProcessor.CompletionCallback var3) {
      this.arena = var1;
      this.readData = var2;
      this.callback = var3;
   }

   protected abstract void tick();

   public boolean run() {
      if (this.isRunning()) {
         return false;
      }

      this.ok = true;
      this.preloadChunks(this.arena, () -> this.startTickTask());
      return true;
   }

   public boolean stop() {
      if (!this.isRunning()) {
         return false;
      }

      this.ok = false;
      if (this.tickTask != null) {
         this.tickTask.cancel();
         this.tickTask = null;
      }

      if (this.preloadedChunks != null && Version.getInfo().getMajorVersion() >= 14) {
         for (Chunk var4 : this.preloadedChunks) {
            if (var4 != null) {
               ((VersionHandler14)Version.getHandler()).removeChunkTicket(var4.getWorld(), var4.getX(), var4.getZ(), MBedwars.instance);
            }
         }
      }

      return true;
   }

   private void startTickTask() {
      this.tickTask = (new BukkitRunnable() {
         public void run() {
            if (!RegionRegenerationProcessor.this.isRunning()) {
               this.cancel();
            } else {
               try {
                  RegionRegenerationProcessor.this.tick();
               } catch (Throwable var2) {
                  var2.printStackTrace();
                  RegionRegenerationProcessor.this.finishSuccess(false);
               }
            }
         }
      }).runTaskTimer(MBedwars.instance, 1L, 1L);
   }

   protected void preloadChunks(Arena var1, Runnable var2) {
      if (this.isRunning()) {
         if (!Bukkit.isPrimaryThread()) {
            Service.synchronizer.runOnMainThread(() -> this.preloadChunks(var1, var2));
         } else {
            World var3 = var1.getGameWorld();
            long[] var4 = var1.getRegionChunkKeys();
            AtomicInteger var5 = new AtomicInteger(0);
            this.preloadedChunks = new Chunk[var4.length];
            if (Version.getInfo().getMajorVersion() >= 14 && Version.getInfo().isPaper()) {
               for (long var9 : var4) {
                  BukkitUtil.getChunkAsync(var3, CryptoUtil.unpackLowInt(var9), CryptoUtil.unpackHighInt(var9), var4x -> {
                     if (this.isRunning()) {
                        int var5x = var5.getAndIncrement();
                        this.preloadedChunks[var5x] = var4x;
                        ((VersionHandler14)Version.getHandler()).addChunkTicket(var4x.getWorld(), var4x.getX(), var4x.getZ(), MBedwars.instance);
                        if (var5x + 1 == var4.length) {
                           var2.run();
                        }
                     }
                  });
               }
            } else {
               this.tickTask = Bukkit.getScheduler().runTaskTimer(MBedwars.instance, () -> {
                  long var5x = System.currentTimeMillis();

                  do {
                     int var7 = var5.getAndIncrement();
                     if (var7 >= var4.length) {
                        this.tickTask.cancel();
                        var2.run();
                        return;
                     }

                     Chunk var8 = var3.getChunkAt(CryptoUtil.unpackLowInt(var4[var7]), CryptoUtil.unpackHighInt(var4[var7]));
                     this.preloadedChunks[var7] = var8;
                     if (Version.getInfo().getMajorVersion() >= 14) {
                        ((VersionHandler14)Version.getHandler()).addChunkTicket(var8.getWorld(), var8.getX(), var8.getZ(), MBedwars.instance);
                     }
                  } while (System.currentTimeMillis() - var5x < this.maxTickTimeMs);
               }, 1L, 1L);
            }
         }
      }
   }

   protected void finishSuccess(boolean var1) {
      this.finish(var1, null);
   }

   protected void finish(boolean var1, String var2) {
      this.stop();
      Service.synchronizer.runOnMainThread(() -> this.callback.onFinish(var1, var2));
   }

   @Generated
   public boolean isRunning() {
      return this.ok;
   }

   public interface CompletionCallback {
      void onFinish(boolean var1, @Nullable String var2);
   }
}
