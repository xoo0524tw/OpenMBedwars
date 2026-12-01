package de.marcely.bedwars.storage.migration;

import de.marcely.bedwars.core.threading.MThread.ThreadType;
import de.marcely.bedwars.api.MigrationProcess;
import de.marcely.bedwars.api.MigrationProcess.Callback;
import de.marcely.bedwars.api.MigrationProcess.Origin;
import de.marcely.bedwars.api.event.MigrationProcessRunEvent;
import de.marcely.bedwars.api.player.PlayerDataAPI;
import de.marcely.bedwars.tools.Validate;
import java.time.Duration;
import java.util.Collection;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.core.threading.MThread;
import de.marcely.bedwars.storage.StorageMigration;
import de.marcely.bedwars.util.Util;

public abstract class AbstractMigrationProcess implements MigrationProcess {
   private boolean started = false;
   private long startTimeMillis = -1L;
   private Logger logger;
   private Thread workerThread;
   private final Queue<Callback> callbacks = new ConcurrentLinkedQueue<>();

   public abstract void migrate();

   public boolean run() {
      if (this.started) {
         return false;
      }

      Validate.isTrue(Bukkit.isPrimaryThread(), "Must be run on the main thread");
      MigrationProcessRunEvent var1 = new MigrationProcessRunEvent(this);
      Bukkit.getPluginManager().callEvent(var1);
      if (var1.isCancelled()) {
         return false;
      }

      this.started = true;
      this.startTimeMillis = System.currentTimeMillis();
      this.logger = Console.createPrefixedLogger("Migration-" + this.getOrigin().name().toLowerCase());
      Util.ACTIVE_MIGRATIONS.add(this);
      this.workerThread = new MThread(ThreadType.MIGRATION, "Origin: " + this.getOrigin().name(), () -> {
         try {
            if (!var1.getHaltLatches().isEmpty()) {
               this.logger.info("Waiting for player synchronization with other servers before we continue...");

               for (CountDownLatch var13 : var1.getHaltLatches()) {
                  var13.await();
               }
            }

            if (this.isModifyingPlayerData()) {
               this.logger.info("Flushing local player cache...");
               CountDownLatch var11 = new CountDownLatch(1);
               PlayerDataAPI.get().unloadAllCachedPlayers(var11::countDown);
               var11.await();
            }

            this.migrate();
            if (this.startTimeMillis != -1L) {
               Duration var12 = Duration.ofMillis(System.currentTimeMillis() - this.startTimeMillis);
               Service.synchronizer.runOnMainThread(() -> {
                  for (Callback var3x : this.callbacks) {
                     try {
                        var3x.onSuccess(var12);
                     } catch (Throwable var5) {
                        var5.printStackTrace();
                     }
                  }
               });
               return;
            }

            return;
         } catch (InterruptedException var8) {
            return;
         } catch (Throwable var9) {
            var9.printStackTrace();
            if (this.startTimeMillis != -1L) {
               Duration var3 = Duration.ofMillis(System.currentTimeMillis() - this.startTimeMillis);
               Service.synchronizer.runOnMainThread(() -> {
                  for (Callback var4 : this.callbacks) {
                     try {
                        var4.onFail(var3, "An error has occurred: " + var9.getClass().getName() + " (" + var9.getMessage() + ")");
                     } catch (Throwable var6) {
                        var6.printStackTrace();
                     }
                  }
               });
               return;
            }
         } finally {
            this.workerThread = null;
            this.startTimeMillis = -1L;
            Util.ACTIVE_MIGRATIONS.remove(this);
         }
      });
      this.workerThread.setPriority(2);
      this.workerThread.start();
      return true;
   }

   public boolean cancel() {
      if (!this.isRunning()) {
         return false;
      }

      try {
         this.workerThread.interrupt();
      } catch (Exception var2) {
      }

      Duration var1 = Duration.ofMillis(System.currentTimeMillis() - this.startTimeMillis);
      this.startTimeMillis = -1L;
      Service.synchronizer.runOnMainThread(() -> {
         for (Callback var3 : this.callbacks) {
            try {
               var3.onFail(var1, "It got cancelled");
            } catch (Throwable var5) {
               var5.printStackTrace();
            }
         }
      });
      return true;
   }

   public boolean isRunning() {
      return this.startTimeMillis != -1L;
   }

   public void addCallback(Callback var1) {
      this.callbacks.add(var1);
   }

   public boolean removeCallback(Callback var1) {
      return this.callbacks.remove(var1);
   }

   public Collection<Callback> getCallbacks() {
      return this.callbacks;
   }

   protected void fail(String var1) {
      if (this.isRunning()) {
         this.getLogger().warning("Failed. " + var1);
         Duration var2 = Duration.ofMillis(System.currentTimeMillis() - this.startTimeMillis);
         this.startTimeMillis = -1L;
         Service.synchronizer.runOnMainThread(() -> {
            for (Callback var4 : this.callbacks) {
               try {
                  var4.onFail(var2, var1);
               } catch (Throwable var6) {
                  var6.printStackTrace();
               }
            }
         });
      }
   }

   protected Logger getLogger() {
      return this.logger;
   }

   public static AbstractMigrationProcess create(Origin var0) {
      switch (var0) {
         case BEDWARS1058:
            return new Bedwars1058Migration();
         case LOCAL:
         case SQL:
         case MONGO_DB:
            return new StorageMigration(var0);
         default:
            throw new SecurityException("Didn't add migration type properly " + var0);
      }
   }
}
