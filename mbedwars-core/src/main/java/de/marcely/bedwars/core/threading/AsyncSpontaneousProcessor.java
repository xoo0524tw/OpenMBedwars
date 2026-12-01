package de.marcely.bedwars.core.threading;

import de.marcely.bedwars.core.threading.MThread.ThreadType;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;
import de.marcely.bedwars.core.Service;

public final class AsyncSpontaneousProcessor {
   private ExecutorService executor;

   public void run() {
      if (this.executor == null) {
         this.executor = VirtualableExecutor.builder().legacyPoolSize(1).threadType(ThreadType.SPONTANEOUS_PROCESSOR).threadDaemon(true).threadPriority(2).build().createExecutor();
      }
   }

   public void stop() {
      if (this.executor != null) {
         try {
            this.executor.awaitTermination(1L, TimeUnit.SECONDS);
            this.executor.shutdownNow();
         } catch (InterruptedException var5) {
         } finally {
            this.executor = null;
         }
      }
   }

   public void execute(Runnable var1) {
      if (this.executor != null) {
         this.executor.execute(var1);
      }
   }

   public <T> void supplyAsync(Supplier<T> var1, Consumer<T> var2) {
      this.execute(() -> {
         try {
            AtomicReference<T> var2x = new AtomicReference<>();

            try {
               var2x.set(var1.get());
            } finally {
               Service.synchronizer.runOnMainThread(() -> var2.accept(var2x.get()));
            }
         } catch (Throwable var7) {
            var7.printStackTrace();
         }
      });
   }
}
