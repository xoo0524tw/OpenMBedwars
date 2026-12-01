package de.marcely.bedwars.libraries.com.zaxxer.hikari.pool;

import de.marcely.bedwars.libraries.org.slf4j.Logger;
import de.marcely.bedwars.libraries.org.slf4j.LoggerFactory;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

class ProxyLeakTask implements Runnable {
   private static final Logger LOGGER = LoggerFactory.getLogger(ProxyLeakTask.class);
   static final ProxyLeakTask NO_LEAK = new ProxyLeakTask() {
      @Override
      void schedule(ScheduledExecutorService var1, long var2) {
      }

      @Override
      public void run() {
      }

      @Override
      public void cancel() {
      }
   };
   private ScheduledFuture<?> scheduledFuture;
   private String connectionName;
   private Exception exception;
   private String threadName;
   private boolean isLeaked;

   ProxyLeakTask(PoolEntry var1) {
      this.exception = new Exception("Apparent connection leak detected");
      this.threadName = Thread.currentThread().getName();
      this.connectionName = var1.connection.toString();
   }

   private ProxyLeakTask() {
   }

   void schedule(ScheduledExecutorService var1, long var2) {
      this.scheduledFuture = var1.schedule(this, var2, TimeUnit.MILLISECONDS);
   }

   @Override
   public void run() {
      this.isLeaked = true;
      StackTraceElement[] var1 = this.exception.getStackTrace();
      StackTraceElement[] var2 = new StackTraceElement[var1.length - 5];
      System.arraycopy(var1, 5, var2, 0, var2.length);
      this.exception.setStackTrace(var2);
      LOGGER.warn(
         "Connection leak detection triggered for {} on thread {}, stack trace follows", new Object[]{this.connectionName, this.threadName, this.exception}
      );
   }

   void cancel() {
      this.scheduledFuture.cancel(false);
      if (this.isLeaked) {
         LOGGER.info("Previously reported leaked connection {} on thread {} was returned to the pool (unleaked)", this.connectionName, this.threadName);
      }
   }
}
