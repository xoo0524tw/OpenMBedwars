package de.marcely.bedwars.libraries.com.zaxxer.hikari.util;

import java.sql.SQLTransientException;
import java.util.concurrent.Semaphore;

public class SuspendResumeLock {
   public static final SuspendResumeLock FAUX_LOCK = new SuspendResumeLock(false) {
      @Override
      public void acquire() {
      }

      @Override
      public void release() {
      }

      @Override
      public void suspend() {
      }

      @Override
      public void resume() {
      }
   };
   private static final int MAX_PERMITS = 10000;
   private final Semaphore acquisitionSemaphore;

   public SuspendResumeLock() {
      this(true);
   }

   private SuspendResumeLock(boolean var1) {
      this.acquisitionSemaphore = var1 ? new Semaphore(10000, true) : null;
   }

   public void acquire() { try {
      if (!this.acquisitionSemaphore.tryAcquire()) {
         if (Boolean.getBoolean("de.marcely.bedwars.libraries.com.zaxxer.hikari.throwIfSuspended")) {
            throw new SQLTransientException("The pool is currently suspended and configured to throw exceptions upon acquisition");
         }

         this.acquisitionSemaphore.acquireUninterruptibly();
      }
    } catch (Throwable _st) { throw SuspendResumeLock._sneakyThrow(_st); } }

   public void release() {
      this.acquisitionSemaphore.release();
   }

   public void suspend() {
      this.acquisitionSemaphore.acquireUninterruptibly(10000);
   }

   public void resume() {
      this.acquisitionSemaphore.release(10000);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
