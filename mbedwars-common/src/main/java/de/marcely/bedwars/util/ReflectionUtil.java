package de.marcely.bedwars.util;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.util.concurrent.ThreadLocalRandom;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class ReflectionUtil {
   public static final String TEMP_JAR_SUFFIX = ".tmp.jar";

   public static Class<?> loadClassFromJar(File var0, String var1, String[] var2, File var3) {
      try {
         try {
            return Class.forName(var1);
         } catch (ClassNotFoundException var21) {
            Object var4 = null;
            if (Helper.get().getJavaVersion() <= 8) {
               var4 = BedwarsAPILayer.INSTANCE.getOriginalClassLoader();

               try {
                  Method var24 = URLClassLoader.class.getDeclaredMethod("addURL", URL.class);
                  var24.setAccessible(true);
                  var24.invoke(var4, var0.toURI().toURL());
               } catch (Exception var18) {
                  var18.printStackTrace();
               }
            } else {
               URL[] var5 = null;
               if (var2.length == 0) {
                  var5 = new URL[]{var0.toURI().toURL()};
               } else {
                  File var6 = null;

                  do {
                     var6 = new File(var3, ThreadLocalRandom.current().nextInt() + ".tmp.jar");
                  } while (var6.exists());

                  try (ZipOutputStream var7 = new ZipOutputStream(Files.newOutputStream(var6.toPath()))) {
                     for (String var11 : var2) {
                        String var12 = var11.replace('.', '/') + ".class";
                        var7.putNextEntry(new ZipEntry(var12));
                        try (InputStream var13 = BedwarsAPI.getPlugin().getResource(var12)) {
                           byte[] var14 = new byte[1024];

                           int var15;
                           while ((var15 = var13.read(var14)) != -1) {
                              var7.write(var14, 0, var15);
                           }
                        }
                        var7.closeEntry();
                     }
                  }
                  var5 = new URL[]{var0.toURI().toURL(), var6.toURI().toURL()};
               }

               var4 = new ChildFirstURLClassLoader(var5, BedwarsAPI.getPlugin().getClass().getClassLoader());
            }

            return Class.forName(var1, true, (ClassLoader)var4);
         }
      } catch (Throwable var22) {
         throw sneakyThrow(var22);
      }
   }

   @Nullable
   public static <Out> Out invokeStatic(Class<?> var0, String var1) {
      try {
         Method var2 = var0.getMethod(var1);
         return (Out)var2.invoke(null);
      } catch (Exception var3) {
         throw new RuntimeException(var3);
      }
   }

   @Nullable
   public static <Out, Param1> Out invokeStatic(Class<?> var0, String var1, Class<Param1> var2, Param1 var3) {
      try {
         Method var4 = var0.getMethod(var1, var2);
         return (Out)var4.invoke(null, var3);
      } catch (Exception var5) {
         throw new RuntimeException(var5);
      }
   }

   public static <Obj, Param1> void invokeMethod(Obj var0, String var1, Class<Param1> var2, Param1 var3) {
      try {
         Method var4 = var0.getClass().getMethod(var1, var2);
         var4.invoke(var0, var3);
      } catch (Exception var5) {
         throw new RuntimeException(var5);
      }
   }

   public static boolean setField(Field var0, Object var1, Object var2) {
      try {
         var0.setAccessible(true);
         var0.set(var1, var2);
         return true;
      } catch (Exception var4) {
         var4.printStackTrace();
         return false;
      }
   }

   public static <T> T getFieldValue(Field var0, @Nullable Object var1) {
      try {
         return (T)var0.get(var1);
      } catch (Exception var3) {
         throw new RuntimeException(var3);
      }
   }

   public static <T> T getDeclaredFieldValue(Class<?> var0, String var1, @Nullable Object var2) {
      try {
         Field var3 = var0.getDeclaredField(var1);
         var3.setAccessible(true);
         return (T)var3.get(var2);
      } catch (Exception var4) {
         throw new RuntimeException(var4);
      }
   }

   @Nullable
   public static Field getDeclaredField(Class<?> var0, String var1) {
      try {
         Field var2 = var0.getDeclaredField(var1);
         var2.setAccessible(true);
         return var2;
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }

   @Nullable
   public static Method getDeclaredMethodOrNull(Class<?> var0, String var1, Class<?>... var2) {
      try {
         Method var3 = var0.getDeclaredMethod(var1, var2);
         var3.setAccessible(true);
         return var3;
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   public static Method getDeclaredMethod(Class<?> var0, String var1, Class<?>... var2) {
      try {
         Method var3 = var0.getDeclaredMethod(var1, var2);
         var3.setAccessible(true);
         return var3;
      } catch (Throwable var4) {
         throw sneakyThrow(var4);
      }
   }

   public static Constructor<?> getDeclaredConstructor(Class<?> var0, Class<?>... var1) {
      try {
         Constructor var2 = var0.getDeclaredConstructor(var1);
         var2.setAccessible(true);
         return var2;
      } catch (Throwable var3) {
         throw sneakyThrow(var3);
      }
   }

   public static Method getDeclaredMethodByParamCount(Class<?> var0, String var1, int var2) {
      try {
         for (Method var6 : var0.getDeclaredMethods()) {
            if (var6.getName().equals(var1) && var6.getParameterCount() == var2) {
               var6.setAccessible(true);
               return var6;
            }
         }

         throw new NoSuchMethodException(var1 + " in " + var0);
      } catch (Throwable var7) {
         throw sneakyThrow(var7);
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneakyThrow(Throwable e) throws E {
      throw (E)e;
   }

   public static boolean classExists(String var0) {
      try {
         Class.forName(var0);
         return true;
      } catch (ClassNotFoundException var2) {
         return false;
      }
   }

   public static boolean methodExists(Class<?> var0, String var1, Class<?>... var2) {
      try {
         var0.getDeclaredMethod(var1, var2);
         return true;
      } catch (NoSuchMethodException var4) {
         return false;
      }
   }
}
