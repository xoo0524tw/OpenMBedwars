package de.marcely.bedwars.libraries.com.zaxxer.hikari;

import de.marcely.bedwars.libraries.com.zaxxer.hikari.metrics.MetricsTrackerFactory;
import de.marcely.bedwars.libraries.com.zaxxer.hikari.pool.HikariPool;
import de.marcely.bedwars.libraries.com.zaxxer.hikari.pool.HikariPool.PoolInitializationException;
import de.marcely.bedwars.libraries.org.slf4j.Logger;
import de.marcely.bedwars.libraries.org.slf4j.LoggerFactory;
import java.io.Closeable;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.sql.DataSource;

public class HikariDataSource extends HikariConfig implements Closeable, DataSource {
   private static final Logger LOGGER = LoggerFactory.getLogger(HikariDataSource.class);
   private final AtomicBoolean isShutdown = new AtomicBoolean();
   private final HikariPool fastPathPool;
   private volatile HikariPool pool;

   public HikariDataSource() {
      this.fastPathPool = null;
   }

   public HikariDataSource(HikariConfig var1) {
      var1.validate();
      var1.copyStateTo(this);
      LOGGER.info("{} - Starting...", var1.getPoolName());
      this.pool = this.fastPathPool = new HikariPool(this);
      LOGGER.info("{} - Start completed.", var1.getPoolName());
      this.seal();
   }

   @Override
   public Connection getConnection() {
      try {
         if (this.isClosed()) {
            throw new SQLException("HikariDataSource " + this + " has been closed.");
         }

         if (this.fastPathPool != null) {
            return this.fastPathPool.getConnection();
         }

         HikariPool var1 = this.pool;
         if (var1 == null) {
            synchronized (this) {
               var1 = this.pool;
               if (var1 == null) {
                  this.validate();
                  LOGGER.info("{} - Starting...", this.getPoolName());

                  try {
                     this.pool = var1 = new HikariPool(this);
                     this.seal();
                  } catch (PoolInitializationException var5) {
                     if (var5.getCause() instanceof SQLException) {
                        throw (SQLException)var5.getCause();
                     }

                     throw var5;
                  }

                  LOGGER.info("{} - Start completed.", this.getPoolName());
               }
            }
         }

         return var1.getConnection();
      } catch (Throwable _st) {
         throw HikariDataSource._sneakyThrow(_st);
      }
   }

   @Override
   public Connection getConnection(String var1, String var2) {
      try {
         throw new SQLFeatureNotSupportedException();
      } catch (Throwable _st) {
         throw HikariDataSource._sneakyThrow(_st);
      }
   }

   @Override
   public PrintWriter getLogWriter() {
      try {
         HikariPool var1 = this.pool;
         return var1 != null ? var1.getUnwrappedDataSource().getLogWriter() : null;
      } catch (Throwable _st) {
         throw HikariDataSource._sneakyThrow(_st);
      }
   }

   @Override
   public void setLogWriter(PrintWriter var1) {
      try {
         HikariPool var2 = this.pool;
         if (var2 != null) {
            var2.getUnwrappedDataSource().setLogWriter(var1);
         }
      } catch (Throwable _st) {
         throw HikariDataSource._sneakyThrow(_st);
      }
   }

   @Override
   public void setLoginTimeout(int var1) {
      try {
         HikariPool var2 = this.pool;
         if (var2 != null) {
            var2.getUnwrappedDataSource().setLoginTimeout(var1);
         }
      } catch (Throwable _st) {
         throw HikariDataSource._sneakyThrow(_st);
      }
   }

   @Override
   public int getLoginTimeout() {
      try {
         HikariPool var1 = this.pool;
         return var1 != null ? var1.getUnwrappedDataSource().getLoginTimeout() : 0;
      } catch (Throwable _st) {
         throw HikariDataSource._sneakyThrow(_st);
      }
   }

   @Override
   public java.util.logging.Logger getParentLogger() {
      try {
         throw new SQLFeatureNotSupportedException();
      } catch (Throwable _st) {
         throw HikariDataSource._sneakyThrow(_st);
      }
   }

   @Override
   public <T> T unwrap(Class<T> var1) {
      try {
         if (var1.isInstance(this)) {
            return (T)this;
         }

         HikariPool var2 = this.pool;
         if (var2 != null) {
            DataSource var3 = var2.getUnwrappedDataSource();
            if (var1.isInstance(var3)) {
               return (T)var3;
            }

            if (var3 != null) {
               return var3.unwrap(var1);
            }
         }

         throw new SQLException("Wrapped DataSource is not an instance of " + var1);
      } catch (Throwable _st) {
         throw HikariDataSource._sneakyThrow(_st);
      }
   }

   @Override
   public boolean isWrapperFor(Class<?> var1) {
      try {
         if (var1.isInstance(this)) {
            return true;
         }

         HikariPool var2 = this.pool;
         if (var2 != null) {
            DataSource var3 = var2.getUnwrappedDataSource();
            if (var1.isInstance(var3)) {
               return true;
            }

            if (var3 != null) {
               return var3.isWrapperFor(var1);
            }
         }

         return false;
      } catch (Throwable _st) {
         throw HikariDataSource._sneakyThrow(_st);
      }
   }

   @Override
   public void setMetricRegistry(Object var1) {
      boolean var2 = this.getMetricRegistry() != null;
      super.setMetricRegistry(var1);
      HikariPool var3 = this.pool;
      if (var3 != null) {
         if (var2) {
            throw new IllegalStateException("MetricRegistry can only be set one time");
         }

         var3.setMetricRegistry(super.getMetricRegistry());
      }
   }

   @Override
   public void setMetricsTrackerFactory(MetricsTrackerFactory var1) {
      boolean var2 = this.getMetricsTrackerFactory() != null;
      super.setMetricsTrackerFactory(var1);
      HikariPool var3 = this.pool;
      if (var3 != null) {
         if (var2) {
            throw new IllegalStateException("MetricsTrackerFactory can only be set one time");
         }

         var3.setMetricsTrackerFactory(super.getMetricsTrackerFactory());
      }
   }

   @Override
   public void setHealthCheckRegistry(Object var1) {
      boolean var2 = this.getHealthCheckRegistry() != null;
      super.setHealthCheckRegistry(var1);
      HikariPool var3 = this.pool;
      if (var3 != null) {
         if (var2) {
            throw new IllegalStateException("HealthCheckRegistry can only be set one time");
         }

         var3.setHealthCheckRegistry(super.getHealthCheckRegistry());
      }
   }

   public boolean isRunning() {
      return this.pool != null && this.pool.poolState == 0;
   }

   public HikariPoolMXBean getHikariPoolMXBean() {
      return this.pool;
   }

   public HikariConfigMXBean getHikariConfigMXBean() {
      return this;
   }

   public void evictConnection(Connection var1) {
      if (!this.isClosed()) {
         HikariPool var2 = this.pool;
         if (this.pool != null && var1.getClass().getName().startsWith("de.marcely.bedwars.libraries.com.zaxxer.hikari")) {
            var2.evictConnection(var1);
         }
      }
   }

   @Override
   public void close() {
      if (!this.isShutdown.getAndSet(true)) {
         HikariPool var1 = this.pool;
         if (var1 != null) {
            try { if (false) throw (InterruptedException)null;
               LOGGER.info("{} - Shutdown initiated...", this.getPoolName());
               var1.shutdown();
               LOGGER.info("{} - Shutdown completed.", this.getPoolName());
            } catch (InterruptedException var3) {
               LOGGER.warn("{} - Interrupted during closing", this.getPoolName(), var3);
               Thread.currentThread().interrupt();
            }
         }
      }
   }

   public boolean isClosed() {
      return this.isShutdown.get();
   }

   @Override
   public String toString() {
      return "HikariDataSource (" + this.pool + ")";
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
