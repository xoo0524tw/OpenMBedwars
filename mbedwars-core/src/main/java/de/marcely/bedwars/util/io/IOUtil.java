package de.marcely.bedwars.util.io;

import java.io.Closeable;
import java.io.EOFException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.core.Console;

public final class IOUtil {
   public static byte[] readNBytes(InputStream var0, int var1, boolean var2) { try {
      byte[] var3 = new byte[0];
      if (var1 == -1) {
         var1 = Integer.MAX_VALUE;
      }

      int var4 = 0;

      while (var4 < var1) {
         int var5;
         if (var4 >= var3.length) {
            var5 = Math.min(var1 - var4, var3.length + 1024);
            if (var3.length < var4 + var5) {
               var3 = Arrays.copyOf(var3, var4 + var5);
            }
         } else {
            var5 = var3.length - var4;
         }

         int var6 = var0.read(var3, var4, var5);
         if (var6 < 0) {
            if (var2 && var1 != Integer.MAX_VALUE) {
               throw new EOFException("Detect premature EOF");
            }

            if (var3.length != var4) {
               var3 = Arrays.copyOf(var3, var4);
            }
            break;
         }

         var4 += var6;
      }

      return var3;
    } catch (Throwable _st) { throw IOUtil._sneakyThrow(_st); } }

   public static int copy(InputStream var0, OutputStream var1) {
      long var2 = copyLarge(var0, var1);
      return var2 > 2147483647L ? -1 : (int)var2;
   }

   public static long copyLarge(InputStream var0, OutputStream var1) {
      return copyLarge(var0, var1, new byte[4096]);
   }

   public static long copyLarge(InputStream var0, OutputStream var1, byte[] var2) { try {
      long var3 = 0L;

      int var5;
      while (-1 != (var5 = var0.read(var2))) {
         var1.write(var2, 0, var5);
         var3 += var5;
      }

      return var3;
    } catch (Throwable _st) { throw IOUtil._sneakyThrow(_st); } }

   public static void closeQuietly(Closeable var0) {
      try {
         if (var0 != null) {
            var0.close();
         }
      } catch (IOException var2) {
      }
   }

   public static void deleteRecursively(File var0) {
      if (var0.exists()) {
         if (var0.isDirectory()) {
            for (File var4 : var0.listFiles()) {
               deleteRecursively(var4);
            }
         }

         var0.delete();
      }
   }

   public static boolean saveResource(String var0, File var1) {
      return saveResourceQuietly(var0, var1, false);
   }

   public static boolean saveResourceQuietly(String var0, File var1, boolean var2) {
      try {
         return saveResource(var0, var1, var2);
      } catch (Exception var4) {
         Console.createPrefixedLogger("IOUtil").log(Level.SEVERE, "Failed to copy to " + var1.getPath() + " (Possibly permission problems / out of storage?)", var4);
         return false;
      }
   }

   public static boolean saveResource(String var0, File var1, boolean var2) { try {
      if (!var2 && var1.exists() && var1.length() > 0L) {
         return false;
      }

      InputStream var3 = MBedwars.instance.getResource(var0);

      boolean var12;
      label66: {
         try {
            if (var3 == null) {
               Console.warn("Your plugin seems to be broken (Failed to find internal file " + var0 + ")");
               var12 = false;
               break label66;
            }

            var1.getParentFile().mkdirs();
            FileOutputStream var4 = new FileOutputStream(var1);

            try {
               copy(var3, var4);
            } catch (Throwable var9) {
               try {
                  var4.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }

               throw var9;
            }

            var4.close();
            var12 = true;
         } catch (Throwable var10) {
            if (var3 != null) {
               try {
                  var3.close();
               } catch (Throwable var7) {
                  var10.addSuppressed(var7);
               }
            }

            throw var10;
         }

         if (var3 != null) {
            var3.close();
         }

         return var12;
      }

      if (var3 != null) {
         var3.close();
      }

      return var12;
    } catch (Throwable _st) { throw IOUtil._sneakyThrow(_st); } }

   public static void awaitAndShutdown(ExecutorService var0) {
      try {
         if (!var0.awaitTermination(1L, TimeUnit.SECONDS)) {
            var0.shutdownNow();
            var0.awaitTermination(9L, TimeUnit.SECONDS);
         }
      } catch (InterruptedException var2) {
         var0.shutdownNow();
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
