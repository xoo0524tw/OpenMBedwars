package de.marcely.bedwars.core.threading;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import de.marcely.bedwars.MBedwars;

public final class Synchronizer {
   private static final long MAX_DRAIN_MILLIS = 40L;
   private final Queue<Runnable> pendingTasks = new ConcurrentLinkedQueue<>();
   private final Object lock = new Object();
   private boolean isRunning = false;

   public void runOnMainThread(Runnable var1) {
      if (Bukkit.isPrimaryThread()) {
         var1.run();
      } else if (MBedwars.getState().isTaskable()) {
         this.enqueueTask(var1);
      }
   }

   public void runOnMainThreadAndWait(Runnable var1) { try {
      if (Bukkit.isPrimaryThread()) {
         var1.run();
      } else if (MBedwars.getState().isTaskable()) {
         CountDownLatch var2 = new CountDownLatch(1);
         this.enqueueTask(() -> {
            try {
               var1.run();
            } finally {
               var2.countDown();
            }
         });
         var2.await();
      }
    } catch (Throwable _st) { throw Synchronizer._sneakyThrow(_st); } }

   public <T> Consumer<T> wrapConsumer(Consumer<T> var1) {
      return var2 -> this.runOnMainThread(() -> var1.accept(var2));
   }

   private void enqueueTask(Runnable var1) {
      synchronized (this.lock) {
         this.pendingTasks.add(var1);
         this.scheduleDrain();
      }
   }

   private void scheduleDrain() {
      synchronized (this.lock) {
         if (this.isRunning) {
            return;
         }

         this.isRunning = true;
      }

      Runnable var4 = () -> {
         long var1 = System.currentTimeMillis();
         int var3 = this.pendingTasks.size();

         Runnable var4x;
         while ((var4x = this.pendingTasks.poll()) != null) {
            try {
               var4x.run();
            } catch (Throwable var10) {
               var10.printStackTrace();
            }

            if (--var3 <= 0) {
               synchronized (this.lock) {
                  if (this.pendingTasks.isEmpty()) {
                     this.isRunning = false;
                     return;
                  }
               }
            }

            if (System.currentTimeMillis() - var1 >= 40L) {
               synchronized (this.lock) {
                  this.isRunning = false;
                  this.scheduleDrain();
                  return;
               }
            }
         }
      };
      if (Bukkit.isPrimaryThread()) {
         Bukkit.getScheduler().runTaskLater(MBedwars.instance, var4, 1L);
      } else {
         Bukkit.getScheduler().runTask(MBedwars.instance, var4);
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
