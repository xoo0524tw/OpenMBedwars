package de.marcely.bedwars.tools;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public class ExecutionChain {
   private final Plugin plugin;
   private final Queue<Runnable> tasks = new LinkedList<>();
   private Consumer<Exception> errorHandler;
   private volatile boolean isRunning;
   private volatile Runnable cancelListener;

   public ExecutionChain then(Runnable var1) {
      return this.chain(var1x -> {
         var1.run();
         var1x.run();
      });
   }

   public ExecutionChain thenThrowing(ThrowingRunnable var1) {
      return this.chain(var1x -> {
         var1.run();
         var1x.run();
      });
   }

   public <T> ExecutionChain thenConsumer(ThrowingConsumer<Consumer<T>> var1, ThrowingConsumer<T> var2) {
      return this.chain(var3 -> var1.accept((Consumer<T>)var3x -> {
         try {
            var2.accept(var3x);
            var3.run();
         } catch (Exception var5) {
            this.handle(var5);
         }
      }));
   }

   public ExecutionChain thenLoose(ThrowingBiConsumer<Runnable, Consumer<Exception>> var1) {
      AtomicBoolean var2 = new AtomicBoolean(false);
      return this.chain(var3 -> var1.accept((Runnable)() -> {
         if (!var2.getAndSet(true)) {
            var3.run();
         }
      }, (Consumer<Exception>)var2xx -> {
         if (!var2.getAndSet(true)) {
            this.handle(var2xx);
         }
      }));
   }

   public ExecutionChain sync() {
      return this.chain(var0 -> Helper.get().synchronize(var0));
   }

   public ExecutionChain syncLater(long var1) {
      return this.chain(var3 -> Bukkit.getScheduler().runTaskLater(this.plugin, var3, var1));
   }

   public ExecutionChain async() {
      return this.chain(var1 -> Bukkit.getScheduler().runTaskAsynchronously(this.plugin, var1));
   }

   public ExecutionChain asyncLater(long var1) {
      return this.chain(var3 -> Bukkit.getScheduler().runTaskLaterAsynchronously(this.plugin, var3, var1));
   }

   public ExecutionChain error(Consumer<Exception> var1) {
      if (this.errorHandler != null) {
         throw new IllegalStateException("Error handler already set");
      }

      this.errorHandler = var1;
      return this;
   }

   public ExecutionChain run() {
      if (this.isRunning) {
         throw new IllegalStateException("Chain is already running");
      } else {
         this.isRunning = true;
         Runnable var1 = this.tasks.poll();
         if (var1 != null) {
            var1.run();
            return this;
         } else {
            throw new IllegalStateException("No tasks added");
         }
      }
   }

   public void cancel() {
      this.isRunning = false;
   }

   public void cancel(Runnable var1) {
      this.cancelListener = var1;
      this.isRunning = false;
   }

   public boolean isRunning() {
      return this.isRunning;
   }

   protected ExecutionChain chain(ThrowingConsumer<Runnable> var1) {
      this.tasks.add(() -> {
         if (!this.isRunning) {
            this.onEnd();
         } else {
            try {
               var1.accept((Runnable)() -> {
                  Runnable var1xx = this.tasks.poll();
                  if (var1xx != null) {
                     var1xx.run();
                  } else {
                     this.onEnd();
                  }
               });
            } catch (Exception var3) {
               this.handle(var3);
            }
         }
      });
      return this;
   }

   private void onEnd() {
      this.isRunning = false;
      if (this.cancelListener != null) {
         this.cancelListener.run();
      }
   }

   protected void handle(Exception var1) {
      if (this.errorHandler != null) {
         this.errorHandler.accept(var1);
      } else {
         var1.printStackTrace();
      }
   }

   public static ExecutionChain init(Plugin var0) {
      return new ExecutionChain(var0);
   }

   @Generated
   private ExecutionChain(Plugin var1) {
      this.plugin = var1;
   }
}
