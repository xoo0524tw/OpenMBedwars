package de.marcely.bedwars.util;

import java.awt.geom.Line2D;

public final class MathUtil {
   public static boolean linesIntersect3D(
      double var0,
      double var2,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      double var16,
      double var18,
      double var20,
      double var22
   ) {
      return Line2D.linesIntersect(var0, var2, var6, var8, var12, var14, var18, var20)
         && Line2D.linesIntersect(var4, var2, var10, var8, var16, var14, var22, var20)
         && Line2D.linesIntersect(var0, var4, var6, var10, var12, var16, var18, var22);
   }

   public static boolean boxesOverlap3D(
      double var0,
      double var2,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      double var16,
      double var18,
      double var20,
      double var22
   ) {
      return var0 + var6 >= var12 && var0 <= var12 + var18 && var2 + var8 >= var14 && var2 <= var14 + var20 && var4 + var10 >= var16 && var4 <= var16 + var22;
   }

   public static boolean isPointInRect(double var0, double var2, double var4, double var6, double var8, double var10) {
      return var8 >= var0 && var8 <= var4 && var10 >= var2 && var10 <= var6;
   }

   public static double square(double var0) {
      return var0 * var0;
   }

   public static double absDiff(double var0, double var2) {
      return var0 > var2 ? var0 - var2 : var2 - var0;
   }

   public static double distance2D(double var0, double var2, double var4, double var6) {
      return Math.sqrt(square(var0 - var4) + square(var2 - var6));
   }

   public static double distance3D(double var0, double var2, double var4, double var6, double var8, double var10) {
      return Math.sqrt(square(var0 - var8) + square(var2 - var8) + square(var4 - var10));
   }

   public static int clamp(int var0, int var1, int var2) {
      if (var0 < var1) {
         return var1;
      } else {
         return var0 > var2 ? var2 : var0;
      }
   }

   public static float clamp(float var0, float var1, float var2) {
      if (var0 < var1) {
         return var1;
      } else {
         return var0 > var2 ? var2 : var0;
      }
   }
}
