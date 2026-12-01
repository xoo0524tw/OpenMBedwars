package de.marcely.bedwars.util.collection;

import com.google.common.collect.Sets;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import lombok.Generated;
import org.apache.commons.lang.RandomStringUtils;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;

public abstract class ObjectLockageController<T> {
   private static final int MAX_DELAY_ATTEMPTS = 4;
   private static final int CHECK_INTERVAL_TICKS = 50;
   private final Consumer<Runnable> executor;
   private final Set<T> lockedObjects = Sets.newConcurrentHashSet();
   private final Map<T, ObjectLockageController.PendingLock> pendingLocks = new ConcurrentHashMap<>();
   private String reason;

   public ObjectLockageController(Consumer<Runnable> var1, String var2) {
      this.executor = var1;
      this.reason = var2;
   }

   protected abstract boolean shouldDelayLock(T var1);

   protected abstract void onLockStateChange(T var1, boolean var2);

   protected abstract boolean isValid(T var1);

   public void setReason(String var1) {
      if (!this.reason.equals(var1)) {
         this.reason = var1;
         if (!this.lockedObjects.isEmpty()) {
            this.executor.accept(() -> {
               synchronized (this.lockedObjects) {
                  for (Object var3 : this.lockedObjects) {
                     this.onLockStateChange((T)var3, true);
                  }
               }
            });
         }
      }
   }

   public boolean isLocked(T var1) {
      return this.lockedObjects.contains(var1);
   }

   public boolean lock(T var1, Runnable var2) {
      if (this.lockedObjects.contains(var1)) {
         var2.run();
         return false;
      } else {
         ObjectLockageController.PendingLock var3 = this.pendingLocks.get(var1);
         if (var3 != null) {
            var3.callbacks.add(var2);
            return false;
         } else {
            final ObjectLockageController.PendingLock var3f = new ObjectLockageController.PendingLock();
            var3f.callbacks.add(var2);
            var3f.task = Bukkit.getScheduler().runTaskTimer(MBedwars.instance, () -> {
               var3f.attempts++;
               this.executor.accept(() -> {
                  if (!this.isValid((T)var1)) {
                     var3f.task.cancel();
                     this.pendingLocks.remove(var1);
                     var3f.runCallbacks();
                  } else {
                     if (var3f.attempts >= 4 || !this.shouldDelayLock((T)var1)) {
                        synchronized (this.lockedObjects) {
                           this.onLockStateChange((T)var1, true);
                        }

                        var3f.task.cancel();
                        this.lockedObjects.add((T)var1);
                        this.pendingLocks.remove(var1);
                        var3f.runCallbacks();
                     }
                  }
               });
            }, 1L, 50L);
            this.pendingLocks.put((T)var1, var3f);
            return true;
         }
      }
   }

   public boolean unlock(T var1) {
      if (this.lockedObjects.remove(var1)) {
         this.executor.accept(() -> {
            synchronized (this.lockedObjects) {
               this.onLockStateChange((T)var1, false);
            }
         });
         return true;
      } else {
         ObjectLockageController.PendingLock var2 = this.pendingLocks.remove(var1);
         if (var2 != null) {
            var2.task.cancel();
            this.executor.accept(() -> {
               synchronized (this.lockedObjects) {
                  this.onLockStateChange((T)var1, false);
               }

               var2.runCallbacks();
            });
            return true;
         } else {
            return false;
         }
      }
   }

   public static String generateLockId() {
      return RandomStringUtils.random(8, true, true);
   }

   @Generated
   public String getReason() {
      return this.reason;
   }

   public static final class PendingLock {
      public int attempts = 0;
      public BukkitTask task;
      public final Queue<Runnable> callbacks = new ConcurrentLinkedQueue<>();

      private PendingLock() {
      }

      private void runCallbacks() {
         if (!this.callbacks.isEmpty()) {
            synchronized (this.callbacks) {
               for (Runnable var3 : this.callbacks) {
                  try {
                     var3.run();
                  } catch (Throwable var6) {
                     var6.printStackTrace();
                  }
               }

               this.callbacks.clear();
            }
         }
      }
   }
}
