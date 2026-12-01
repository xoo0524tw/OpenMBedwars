package de.marcely.bedwars.storage.sql;

import de.marcely.bedwars.api.MigrationProcess.Origin;
import de.marcely.bedwars.libraries.com.zaxxer.hikari.HikariConfig;
import de.marcely.bedwars.libraries.com.zaxxer.hikari.HikariDataSource;
import de.marcely.bedwars.libraries.com.zaxxer.hikari.pool.HikariPool;
import de.marcely.bedwars.libraries.com.zaxxer.hikari.util.ConcurrentBag;
import de.marcely.bedwars.libraries.com.zaxxer.hikari.util.DriverDataSource;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.libraries.org.slf4j.LoggerFactory;
import de.marcely.bedwars.tools.Validate;
import java.lang.reflect.InvocationTargetException;
import java.sql.Connection;
import java.sql.Driver;
import java.util.ArrayList;
import javax.sql.DataSource;
import lombok.Generated;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.module.Module;
import de.marcely.bedwars.storage.StorageConnector;
import de.marcely.bedwars.storage.StorageInfo;
import de.marcely.bedwars.storage.StorageType;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;

public final class SQLStorage extends StorageConnector {
   public final HikariDataSource dataSource;
   public final StorageType storageType;
   public boolean supportsBatchUpdates;
   private final SQLHandlerGeneric genericHandler;
   private final SQLHandlerStats statsHandler = new SQLHandlerStats(this);
   private final SQLHandlerAchievements achievementsHandler = new SQLHandlerAchievements(this);
   private final SQLHandlerProperties propertiesHandler = new SQLHandlerProperties(this);

   public SQLStorage(HikariDataSource var1, StorageType var2, @Nullable String var3) {
      Validate.isTrue(var2.toMigrationOrigin() == Origin.SQL, "Type is not SQL");
      this.dataSource = var1;
      this.storageType = var2;
      this.genericHandler = new SQLHandlerGeneric(this, var3);
   }

   @Override
   public StorageConnector.Category getCategory() {
      return StorageConnector.Category.SQL;
   }

   @Override
   public boolean connect(boolean var1) { try {
      try {
         Connection var2 = this.dataSource.getConnection();

         try {
            this.supportsBatchUpdates = var2.getMetaData().supportsBatchUpdates();
         } catch (Throwable var6) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (var2 != null) {
            var2.close();
         }
      } catch (Exception var7) {
         throw var7;
      }

      if (var1) {
         return true;
      }

      this.genericHandler.initTablesAndMigrate();
      return true;
    } catch (Throwable _st) { throw SQLStorage._sneakyThrow(_st); } }

   @Override
   public boolean closeConnection() {
      this.dataSource.close();
      return this.dataSource.isClosed();
   }

   @Override
   public boolean isConnected() {
      return this.dataSource.isRunning();
   }

   public static SQLStorage connect(StorageInfo var0, @Nullable String var1) { try {
      Module var2 = var0.getType().getDriverModule();
      if (!var2.isLoaded()) {
         throw new IllegalStateException("Drivers not loaded");
      }

      ReflectionUtil.getDeclaredField(LoggerFactory.class, "INITIALIZATION_STATE").set(null, ReflectionUtil.getDeclaredMethodOrNull(LoggerFactory.class, "NOP_FALLBACK_INITIALIZATION", null));
      String[] var3 = new String[]{"allowMultiQueries=true"};
      HikariConfig var4 = new HikariConfig();

      for (String var8 : var3) {
         if (!StringUtil.remove(var0.getParameters(), ' ').contains(var8)) {
            if (!var0.getParameters().startsWith("?")) {
               var0.setParameters("?" + var8);
            } else {
               var0.setParameters(var0.getParameters() + "&" + var8);
            }
         }
      }

      Object var16 = null;
      if (var0.getType() == StorageType.MICROSOFT_SQL) {
         var16 = "jdbc:"
            + var0.getType().getJdbcSubprotocol()
            + "://"
            + var0.getHost()
            + ":"
            + var0.getPort()
            + ";database="
            + var0.getDatabase()
            + ";encrypt="
            + var0.isMssqlEncrypt()
            + ";integratedSecurity="
            + var0.isMssqlIntegratedSecurity();
      } else {
         var16 = "jdbc:" + var0.getType().getJdbcSubprotocol() + "://" + var0.getHost() + ":" + var0.getPort() + "/" + var0.getDatabase() + var0.getParameters();
      }

      String var18 = (String)var16;
      boolean var19 = false;
      Driver var20 = null;
      var4.setUsername(var0.getUsername());
      var4.setPassword(var0.getPassword());
      var4.setConnectionTimeout(10000L);
      var4.addDataSourceProperty("cachePrepStmts", "true");
      var4.addDataSourceProperty("prepStmtCacheSize", "250");
      var4.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
      var4.setMinimumIdle(1);
      var4.setMaximumPoolSize(20);
      if (Util.getJavaVersion() < 9 || var2 == null) {
         var4.setDriverClassName(var0.getType().getDriverClassName());
      } else if (var2.isLoaded()) {
         Class.forName("com.mysql.jdbc.Driver");
         var20 = (Driver)var2.getLoadedClass().newInstance();
         var18 = "jdbc:mysql://12.34.56.78:1234/abc";
         var19 = true;
         var4.setInitializationFailTimeout(-1L);
      } else {
         Console.warn(
            "Module \"" + var2 + "\" wasn't loaded, enabling SQL might failed (check for errors). Please try to reload/restart the plugin if that's the case"
         );
      }

      var4.setJdbcUrl(var18);
      HikariDataSource var9 = new HikariDataSource(var4);
      if (var19) {
         HikariPool var10 = (HikariPool)ReflectionUtil.getDeclaredFieldValue(HikariDataSource.class, "pool", var9);
         ConcurrentBag var11 = (ConcurrentBag)ReflectionUtil.getDeclaredFieldValue(HikariPool.class, "connectionBag", var10);
         DataSource var12 = var10.getUnwrappedDataSource();
         if (var12 instanceof DriverDataSource) {
            ReflectionUtil.getDeclaredField(DriverDataSource.class, "driver").set(var12, var20);
            ReflectionUtil.getDeclaredField(DriverDataSource.class, "jdbcUrl").set(var12, var16);

            for (Object var14 : new ArrayList(var11.values())) {
               ReflectionUtil.getDeclaredMethodByParamCount(HikariPool.class, "softEvictConnection", 3).invoke(var10, var14, "Switching over", true);
            }

            try {
               var4.setInitializationFailTimeout(1L);
               ReflectionUtil.getDeclaredMethod(HikariPool.class, "checkFailFast", new Class[0]).invoke(var10);
            } catch (InvocationTargetException var15) {
               throw var15;
            }
         }
      }

      var9.getConnection().close();
      return new SQLStorage(var9, var0.getType(), var1);
    } catch (Throwable _st) { throw SQLStorage._sneakyThrow(_st); } }

   @Generated
   public HikariDataSource getDataSource() {
      return this.dataSource;
   }

   @Generated
   public SQLHandlerGeneric getSqlGenericHandler() {
      return this.genericHandler;
   }

   @Generated
   public SQLHandlerStats getSqlStatsHandler() {
      return this.statsHandler;
   }

   @Generated
   public SQLHandlerAchievements getSqlAchievementsHandler() {
      return this.achievementsHandler;
   }

   @Generated
   public SQLHandlerProperties getSqlPropertiesHandler() {
      return this.propertiesHandler;
   }

   @Override
   public de.marcely.bedwars.storage.AbstractStorageHandler.StatsHandler getStatsHandler() {
      return this.getSqlStatsHandler();
   }

   @Override
   public de.marcely.bedwars.storage.AbstractStorageHandler.AchievementsHandler getAchievementsHandler() {
      return this.getSqlAchievementsHandler();
   }

   @Override
   public de.marcely.bedwars.storage.AbstractStorageHandler.PropertiesHandler getPropertiesHandler() {
      return this.getSqlPropertiesHandler();
   }

   @Override
   public de.marcely.bedwars.storage.AbstractStorageHandler.GenericHandler getGenericHandler() {
      return this.getSqlGenericHandler();
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
