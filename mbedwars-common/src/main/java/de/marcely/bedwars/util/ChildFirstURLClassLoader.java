package de.marcely.bedwars.util;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;

public final class ChildFirstURLClassLoader extends URLClassLoader {
   private final ChildFirstURLClassLoader.ParentClassLoader parentClassLoader;

   public ChildFirstURLClassLoader(URL[] var1, ClassLoader var2) {
      super(var1, null);
      this.parentClassLoader = new ChildFirstURLClassLoader.ParentClassLoader(var2);
   }

   public ChildFirstURLClassLoader(URL[] var1) {
      this(var1, ClassLoader.getSystemClassLoader());
   }

   @Override
   public Class<?> loadClass(String var1, boolean var2) {
      try {
         try {
            return super.loadClass(var1, var2);
         } catch (ClassNotFoundException var4) {
            return this.parentClassLoader.loadClass(var1, var2);
         }
      } catch (Throwable _st) {
         throw _sneakyThrow(_st);
      }
   }

   @Override
   public Enumeration<URL> getResources(String var1) {
      try {
         ArrayList var2 = Collections.list(super.getResources(var1));
         var2.addAll(Collections.list(this.parentClassLoader.getResources(var1)));
         return Collections.enumeration(var2);
      } catch (Throwable _st) {
         throw _sneakyThrow(_st);
      }
   }

   @Override
   public URL getResource(String var1) {
      URL var2 = super.getResource(var1);
      return var2 != null ? var2 : this.parentClassLoader.getResource(var1);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }

   public static final class ParentClassLoader extends ClassLoader {
      public ParentClassLoader(ClassLoader var1) {
         super(var1);
      }

      @Override
      public Class<?> loadClass(String var1, boolean var2) {
         try {
            return super.loadClass(var1, var2);
         } catch (Throwable _st) {
            throw ChildFirstURLClassLoader._sneakyThrow(_st);
         }
      }
   }
}
