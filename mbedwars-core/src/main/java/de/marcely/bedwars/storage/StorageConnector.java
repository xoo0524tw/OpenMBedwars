package de.marcely.bedwars.storage;

import de.marcely.bedwars.storage.AbstractStorageHandler.PropertiesHandler;
import de.marcely.bedwars.storage.AbstractStorageHandler.StatsHandler;
import de.marcely.bedwars.core.threading.MThread.ThreadType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Method;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;
import java.util.logging.Logger;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.core.module.Module;
import de.marcely.bedwars.core.threading.VirtualableExecutor;
import de.marcely.bedwars.storage.local.LocalStorage;
import de.marcely.bedwars.storage.sql.SQLStorage;
import de.marcely.bedwars.util.io.IOUtil;

public abstract class StorageConnector {
   private final Consumer<Runnable> asyncExecutor;
   private final ExecutorService executorService;
   private boolean isRunning = true;

   public StorageConnector() {
      this(null);
   }

   public StorageConnector(@Nullable Consumer<Runnable> var1) {
      if (var1 != null) {
         this.asyncExecutor = var1;
         this.executorService = null;
      } else {
         this.asyncExecutor = null;
         this.executorService = VirtualableExecutor.builder().legacyPoolSize(1).threadType(ThreadType.STORAGE).threadInfo(this.getCategory().name()).threadPriority(4).build().createExecutor();
      }
   }

   public abstract StorageConnector.Category getCategory();

   public abstract boolean connect(boolean var1);

   public abstract boolean closeConnection();

   public abstract boolean isConnected();

   public abstract StatsHandler getStatsHandler();

   public abstract de.marcely.bedwars.storage.AbstractStorageHandler.AchievementsHandler getAchievementsHandler();

   public abstract PropertiesHandler getPropertiesHandler();

   public abstract de.marcely.bedwars.storage.AbstractStorageHandler.GenericHandler getGenericHandler();

   public boolean executeAsync(Runnable var1) {
      if (!this.isRunning) {
         return false;
      }

      if (this.executorService != null && !this.executorService.isShutdown()) {
         this.executorService.execute(var1);
      } else {
         this.asyncExecutor.accept(var1);
      }

      return true;
   }

   public synchronized void shutdown() {
      if (this.isRunning) {
         this.getLogger().info("Gracefully shutting down the connection...");

         try {
            this.getGenericHandler().releaseAllLocks();
            if (this.executorService != null) {
               IOUtil.awaitAndShutdown(this.executorService);
            }
         } finally {
            this.isRunning = false;
         }
      }
   }

   public Logger getLogger() {
      return Console.createPrefixedLogger("Storage-" + this.getCategory().getDisplayName());
   }

   @Nullable
   public static StorageConnector createFromConfig() {
      try {
         return create(StorageInfo.fromConfig());
      } catch (Throwable var1) {
         var1.printStackTrace();
         return null;
      }
   }

   @Nullable
   public static StorageConnector create(StorageType var0) {
      try {
         return create(StorageInfo.fromConfig(var0));
      } catch (Throwable var2) {
         var2.printStackTrace();
         return null;
      }
   }

   @Nullable
   public static StorageConnector create(StorageInfo var0) {
      return create(var0, Service.bungeecordManager.getServerName());
   }

   @Nullable
   public static StorageConnector create(StorageInfo var0, @Nullable String var1) { try {
      StorageType var2 = var0.getType();

      try {
         Module var3 = var2.getDriverModule();
         if (var3 != null && !Service.moduleStoreHandler.loadModule(var3)) {
            Console.warnBoxed(
               "FAILED TO CONNECT TO STORAGE ("
                  + var2
                  + "): Failed to download/read needed drivers.\nMake sure that you have a working internet connection or try to wait a bit and restart your server"
            );
            return null;
         }
      } catch (Exception var5) {
         Console.warnBoxed(
            "FAILED TO CONNECT TO STORAGE ("
               + var2
               + "): Failed to download/read needed drivers.\nMake sure that you have a working internet connection or try to wait a bit and restart your server"
         );
         throw var5;
      }

      switch (var2) {
         case LOCAL:
            return new LocalStorage();
         case MYSQL:
         case MARIADB:
         case MICROSOFT_SQL:
            return SQLStorage.connect(var0, var1);
         case MONGODB:
            ClassLoader var6 = var2.getDriverModule().getLoadedClass().getClassLoader();
            Method var4 = Class.forName("de.marcely.bedwars.storage.mongodb.MongoDBStorage", true, var6)
               .getDeclaredMethod("construct", StorageInfo.class, String.class);
            var4.setAccessible(true);
            return (StorageConnector)var4.invoke(null, var0, var1);
         default:
            throw new IllegalArgumentException("Origin not a service");
      }
    } catch (Throwable _st) { throw StorageConnector._sneakyThrow(_st); } }

   public enum Category {
      LOCAL,
      SQL,
      MONGO_DB;

      public String getDisplayName() {
         switch (this) {
            case LOCAL:
               return "Local";
            case SQL:
               return "SQL";
            case MONGO_DB:
               return "MongoDB";
            default:
               throw new RuntimeException("Missing implementation of " + this);
         }
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
