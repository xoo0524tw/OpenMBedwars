package de.marcely.bedwars.storage.local;

import java.io.File;
import java.io.OutputStream;
import lombok.Generated;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.storage.StorageConnector;

public final class LocalStorage extends StorageConnector {
   private final LocalHandlerGeneric Zp = new LocalHandlerGeneric(this);
   private final LocalHandlerStats Zq = new LocalHandlerStats(this);
   private final LocalHandlerAchievements Zr = new LocalHandlerAchievements(this);
   private final LocalHandlerProperties Zs = new LocalHandlerProperties(this);
   public final LocalStorageIndexing Zt = new LocalStorageIndexing(this, new File(Files.playersDir, "indices.db"));

   public LocalStorage() {
      super(Service.parallelFileIO::execute);
   }

   @Override
   public StorageConnector.Category getCategory() {
      return StorageConnector.Category.LOCAL;
   }

   @Override
   public boolean connect(boolean var1) { try {
      File var2 = new File(Files.playersDir, ".test.tmp");
      Files.playersDir.mkdirs();
      OutputStream var3 = java.nio.file.Files.newOutputStream(var2.toPath());

      try {
         for (int var4 = 0; var4 < 16; var4++) {
            var3.write(var4);
         }
      } catch (Throwable var7) {
         if (var3 != null) {
            try {
               var3.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (var3 != null) {
         var3.close();
      }

      var2.delete();
      if (var1) {
         return true;
      }

      this.Zp.migrateLegacyStats();
      this.Zt.open();
      return true;
    } catch (Throwable _st) { throw LocalStorage._sneakyThrow(_st); } }

   @Override
   public boolean closeConnection() {
      this.Zt.close();
      return true;
   }

   @Override
   public boolean isConnected() {
      return this.Zt.isOpen();
   }

   @Override
   public AbstractStorageHandler.StatsHandler getStatsHandler() {
      return this.getLocalStatsHandler();
   }

   @Override
   public AbstractStorageHandler.AchievementsHandler getAchievementsHandler() {
      return this.getLocalAchievementsHandler();
   }

   @Override
   public AbstractStorageHandler.PropertiesHandler getPropertiesHandler() {
      return this.getLocalPropertiesHandler();
   }

   @Override
   public AbstractStorageHandler.GenericHandler getGenericHandler() {
      return this.getLocalGenericHandler();
   }

   @Generated
   public LocalHandlerGeneric getLocalGenericHandler() {
      return this.Zp;
   }

   @Generated
   public LocalHandlerStats getLocalStatsHandler() {
      return this.Zq;
   }

   @Generated
   public LocalHandlerAchievements getLocalAchievementsHandler() {
      return this.Zr;
   }

   @Generated
   public LocalHandlerProperties getLocalPropertiesHandler() {
      return this.Zs;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
