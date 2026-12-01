package de.marcely.bedwars.core.threading;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public final class MThread extends Thread {
   public MThread(MThread.ThreadType var1, Runnable var2) {
      this(var1, null, var2);
   }

   public MThread(MThread.ThreadType var1, String var2, Runnable var3) {
      super(() -> {
         try {
            MThread.InterruptibleRunnable.wrap(var3).run();
         } catch (InterruptedException var2x) {
         }
      }, formatThreadName(var1, var2));
      if (var1.requiresInfo && var2 == null) {
         throw new IllegalArgumentException(var1.name() + " requires info parameter");
      }

      this.setPriority(3);
   }

   public static String formatThreadName(MThread.ThreadType var0, @Nullable String var1) {
      return "MBedwars: " + var0.name() + (var1 != null ? " - " + var1 : "");
   }

   public interface InterruptibleRunnable {
      void run() throws InterruptedException;

      static MThread.InterruptibleRunnable wrap(Runnable var0) {
         return () -> var0.run();
      }
   }

   public enum ThreadType {
      ARENA_REGION_REGENERATION(true),
      ARENA_AUTO_CLONING(false),
      ARENA_TICKER(false),
      STORAGE(true),
      STORAGE_FS(false),
      WEB_SERVICE(false),
      MIGRATION(true),
      SPONTANEOUS_PROCESSOR(false);

      private final boolean requiresInfo;

      ThreadType(boolean var3) {
         this.requiresInfo = var3;
      }
   }
}
