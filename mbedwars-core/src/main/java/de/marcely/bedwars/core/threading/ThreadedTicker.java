package de.marcely.bedwars.core.threading;

import de.marcely.bedwars.core.threading.MThread.ThreadType;
import lombok.Generated;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.Util;

public final class ThreadedTicker {
   private static final short TICK_INTERVAL_MS = 50;
   private boolean ok = false;
   private Boolean lastActiveState = null;
   private long nextTickTime = -1L;
   private long lastIdleTickTime = -1L;
   private int tickCount = 0;
   private Thread tickerThread;

   public void run() {
      if (!this.ok) {
         this.ok = true;
         this.lastActiveState = null;
         MThread var1 = new MThread(ThreadType.ARENA_TICKER, () -> {
            while (this.ok) {
               try {
                  boolean var1x = !Service.arenasContainer.getActiveArenas().isEmpty();
                  boolean var2 = this.lastActiveState == null || this.lastActiveState != var1x;
                  this.lastActiveState = var1x;
                  if (var1x) {
                     this.tickActive(var2);
                  } else {
                     this.tickIdle(var2);
                  }
               } catch (Exception var3) {
                  var3.printStackTrace();
               }
            }
         });
         var1.setPriority(4);
         var1.setDaemon(true);
         var1.start();
         this.tickerThread = var1;
      }
   }

   public void stop() {
      this.ok = false;
      this.tickerThread = null;
   }

   private void tickActive(boolean var1) {
      long var2 = System.currentTimeMillis();
      if (!var1) {
         while (var2 - this.nextTickTime >= 50L) {
            this.nextTickTime += 50L;
            this.safeTick(true);
         }
      } else {
         this.nextTickTime = System.currentTimeMillis();
         this.safeTick(true);
      }

      long var4 = this.nextTickTime + 50L - System.currentTimeMillis();
      if (var4 >= 3L) {
         Util.sleepQuietly(Math.min(50L, var4 - 2L));
      }
   }

   private void tickIdle(boolean var1) {
      this.safeTick(false);
      Util.sleepQuietly(ConfigValue.performance.threadedTickerPassiveTime);
   }

   private void safeTick(boolean var1) {
      try {
         this.doTick(var1);
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   private void doTick(boolean var1) {
      if (Service.storageConnector != null) {
         this.tickCount++;

         for (Arena var3 : Service.arenasContainer.getActiveArenas()) {
            var3.getGameLoop().tickAsync(this.tickCount);
         }

         if (!var1 || System.currentTimeMillis() - this.lastIdleTickTime >= ConfigValue.performance.threadedTickerPassiveTime) {
            if (var1) {
               this.lastIdleTickTime = System.currentTimeMillis();
            }

            Service.packetHologramsContainer.tick();
            Service.bungeecordManager.getTransmitter().tick();
         }
      }
   }

   @Generated
   public Thread getTickerThread() {
      return this.tickerThread;
   }
}
