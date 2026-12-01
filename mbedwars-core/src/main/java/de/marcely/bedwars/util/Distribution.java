package de.marcely.bedwars.util;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum Distribution {
   TOP,
   BOTTOM,
   LEFT,
   RIGHT,
   CENTER;

   public boolean matchesAxis(boolean var1) {
      switch (this) {
         case TOP:
         case BOTTOM:
            return var1;
         case LEFT:
         case RIGHT:
            return !var1;
         case CENTER:
            return true;
         default:
            return false;
      }
   }

   @Nullable
   public static Distribution parse(String var0) {
      for (Distribution var4 : values()) {
         if (var4.name().equalsIgnoreCase(var0)) {
            return var4;
         }
      }

      return null;
   }
}
