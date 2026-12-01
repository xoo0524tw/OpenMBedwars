package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.URI;
import java.security.SecureRandom;
import java.util.Collection;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Misc {
   private static final SecureRandom sRandom = new SecureRandom();

   private Misc() {
   }

   public static byte[] getBytesUTF8(String var0) {
      if (var0 == null) {
         return null;
      }

      try {
         return var0.getBytes("UTF-8");
      } catch (UnsupportedEncodingException var2) {
         return null;
      }
   }

   public static String toStringUTF8(byte[] var0) {
      return var0 == null ? null : toStringUTF8(var0, 0, var0.length);
   }

   public static String toStringUTF8(byte[] var0, int var1, int var2) {
      if (var0 == null) {
         return null;
      }

      try {
         return new String(var0, var1, var2, "UTF-8");
      } catch (UnsupportedEncodingException var4) {
         return null;
      } catch (IndexOutOfBoundsException var5) {
         return null;
      }
   }

   public static byte[] nextBytes(byte[] var0) {
      sRandom.nextBytes(var0);
      return var0;
   }

   public static byte[] nextBytes(int var0) {
      byte[] var1 = new byte[var0];
      return nextBytes(var1);
   }

   public static String toOpcodeName(int var0) {
      switch (var0) {
         case 0:
            return "CONTINUATION";
         case 1:
            return "TEXT";
         case 2:
            return "BINARY";
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         default:
            if (1 <= var0 && var0 <= 7) {
               return String.format("DATA(0x%X)", var0);
            } else {
               if (8 <= var0 && var0 <= 15) {
                  return String.format("CONTROL(0x%X)", var0);
               }

               return String.format("0x%X", var0);
            }
         case 8:
            return "CLOSE";
         case 9:
            return "PING";
         case 10:
            return "PONG";
      }
   }

   public static String readLine(InputStream var0, String var1) { try {
      ByteArrayOutputStream var2 = new ByteArrayOutputStream();

      while (true) {
         int var3 = var0.read();
         if (var3 == -1) {
            if (var2.size() == 0) {
               return null;
            }
            break;
         }

         if (var3 == 10) {
            break;
         }

         if (var3 != 13) {
            var2.write(var3);
         } else {
            int var4 = var0.read();
            if (var4 == -1) {
               var2.write(var3);
               break;
            }

            if (var4 == 10) {
               break;
            }

            var2.write(var3);
            var2.write(var4);
         }
      }

      return var2.toString(var1);
    } catch (Throwable _st) { throw Misc._sneakyThrow(_st); } }

   public static int min(int[] var0) {
      int var1 = Integer.MAX_VALUE;

      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var0[var2] < var1) {
            var1 = var0[var2];
         }
      }

      return var1;
   }

   public static int max(int[] var0) {
      int var1 = Integer.MIN_VALUE;

      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1 < var0[var2]) {
            var1 = var0[var2];
         }
      }

      return var1;
   }

   public static String join(Collection<?> var0, String var1) {
      StringBuilder var2 = new StringBuilder();
      join(var2, var0, var1);
      return var2.toString();
   }

   private static void join(StringBuilder var0, Collection<?> var1, String var2) {
      boolean var3 = true;

      for (Object var5 : var1) {
         if (var3) {
            var3 = false;
         } else {
            var0.append(var2);
         }

         var0.append(var5.toString());
      }
   }

   public static String extractHost(URI var0) {
      String var1 = var0.getHost();
      if (var1 != null) {
         return var1;
      }

      var1 = extractHostFromAuthorityPart(var0.getRawAuthority());
      return var1 != null ? var1 : extractHostFromEntireUri(var0.toString());
   }

   static String extractHostFromAuthorityPart(String var0) {
      if (var0 == null) {
         return null;
      }

      Matcher var1 = Pattern.compile("^(.*@)?([^:]+)(:\\d+)?$").matcher(var0);
      return var1 != null && var1.matches() ? var1.group(2) : null;
   }

   static String extractHostFromEntireUri(String var0) {
      if (var0 == null) {
         return null;
      }

      Matcher var1 = Pattern.compile("^\\w+://([^@/]*@)?([^:/]+)(:\\d+)?(/.*)?$").matcher(var0);
      return var1 != null && var1.matches() ? var1.group(2) : null;
   }

   public static Constructor<?> getConstructor(String var0, Class<?>[] var1) {
      try {
         return Class.forName(var0).getConstructor(var1);
      } catch (Exception var3) {
         return null;
      }
   }

   public static Object newInstance(Constructor<?> var0, Object... var1) {
      if (var0 == null) {
         return null;
      }

      try {
         return var0.newInstance(var1);
      } catch (Exception var3) {
         return null;
      }
   }

   public static Method getMethod(String var0, String var1, Class<?>[] var2) {
      try {
         return Class.forName(var0).getMethod(var1, var2);
      } catch (Exception var4) {
         return null;
      }
   }

   public static Object invoke(Method var0, Object var1, Object... var2) {
      if (var0 == null) {
         return null;
      }

      try {
         return var0.invoke(var1, var2);
      } catch (Exception var4) {
         return null;
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
