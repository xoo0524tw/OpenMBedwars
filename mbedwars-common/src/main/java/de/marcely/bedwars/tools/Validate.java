package de.marcely.bedwars.tools;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public final class Validate {
   private Validate() {
   }

   public static void notNull(@Nullable Object var0, String var1) {
      if (var0 == null) {
         throw new IllegalArgumentException("The passed parameter " + var1 + " is null");
      }
   }

   public static void notNullDeep(@Nullable Object[] var0, String var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         notNull(var0[var2], var1 + "[" + var2 + "]");
      }
   }

   public static void isTrue(boolean var0, String var1) {
      if (!var0) {
         throw new IllegalArgumentException(var1);
      }
   }
}
