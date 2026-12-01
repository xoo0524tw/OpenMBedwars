package de.marcely.bedwars.core.threading;

import de.marcely.bedwars.core.threading.MThread.ThreadType;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import lombok.Generated;
import de.marcely.bedwars.util.Util;

public final class VirtualableExecutor {
   private final int legacyPoolSize;
   private final ThreadType threadType;
   private final String threadInfo;
   private final boolean threadDaemon;
   private final int threadPriority;

   public ExecutorService createExecutor() {
      try {
         return Util.getJavaVersion() >= 24 ? this.createVirtualExecutor() : this.createLegacyExecutor();
      } catch (Exception var2) {
         throw new RuntimeException(var2);
      }
   }

   private ExecutorService createVirtualExecutor() { try {
      Object var1 = Thread.class.getMethod("ofVirtual").invoke(null);
      Class var2 = Thread.class.getMethod("ofVirtual").getReturnType();
      var2.getMethod("name", String.class).invoke(var1, MThread.formatThreadName(this.threadType, this.threadInfo));
      ThreadFactory var3 = (ThreadFactory)var2.getMethod("factory").invoke(var1);
      return (ExecutorService)Executors.class.getMethod("newThreadPerTaskExecutor", ThreadFactory.class).invoke(null, var3);
    } catch (Throwable _st) { throw VirtualableExecutor._sneakyThrow(_st); } }

   private ExecutorService createLegacyExecutor() {
      return this.newLegacyExecutor(var1 -> {
         MThread var2 = new MThread(this.threadType, this.threadInfo, var1);
         var2.setDaemon(this.threadDaemon);
         var2.setPriority(this.threadPriority);
         return var2;
      });
   }

   private ExecutorService newLegacyExecutor(ThreadFactory var1) {
      return this.legacyPoolSize == 1 ? Executors.newSingleThreadExecutor(var1) : Executors.newFixedThreadPool(this.legacyPoolSize, var1);
   }

   @Generated
   public VirtualableExecutor(int var1, ThreadType var2, String var3, boolean var4, int var5) {
      this.legacyPoolSize = var1;
      this.threadType = var2;
      this.threadInfo = var3;
      this.threadDaemon = var4;
      this.threadPriority = var5;
   }

   @Generated
   public static VirtualableExecutor.VirtualableExecutorBuilder builder() {
      return new VirtualableExecutor.VirtualableExecutorBuilder();
   }

   @Generated
   public static class VirtualableExecutorBuilder {
      @Generated
      private int legacyPoolSize;
      @Generated
      private ThreadType threadType;
      @Generated
      private String threadInfo;
      @Generated
      private boolean threadDaemon;
      @Generated
      private int threadPriority;

      @Generated
      public VirtualableExecutorBuilder() {
      }

      @Generated
      public VirtualableExecutor.VirtualableExecutorBuilder legacyPoolSize(int var1) {
         this.legacyPoolSize = var1;
         return this;
      }

      @Generated
      public VirtualableExecutor.VirtualableExecutorBuilder threadType(ThreadType var1) {
         this.threadType = var1;
         return this;
      }

      @Generated
      public VirtualableExecutor.VirtualableExecutorBuilder threadInfo(String var1) {
         this.threadInfo = var1;
         return this;
      }

      @Generated
      public VirtualableExecutor.VirtualableExecutorBuilder threadDaemon(boolean var1) {
         this.threadDaemon = var1;
         return this;
      }

      @Generated
      public VirtualableExecutor.VirtualableExecutorBuilder threadPriority(int var1) {
         this.threadPriority = var1;
         return this;
      }

      @Generated
      public VirtualableExecutor build() {
         return new VirtualableExecutor(this.legacyPoolSize, this.threadType, this.threadInfo, this.threadDaemon, this.threadPriority);
      }

      @Generated
      @Override
      public String toString() {
         return "VirtualableExecutor.VirtualableExecutorBuilder(legacyPoolSize="
            + this.legacyPoolSize
            + ", threadType="
            + this.threadType
            + ", threadInfo="
            + this.threadInfo
            + ", threadDaemon="
            + this.threadDaemon
            + ", threadPriority="
            + this.threadPriority
            + ")";
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
