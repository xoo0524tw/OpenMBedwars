package de.marcely.bedwars.arena;

import de.marcely.bedwars.tools.VarParticle;
import de.marcely.bedwars.tools.location.XYZ;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import de.marcely.bedwars.config.ConfigValue;

public final class Border {
   public static void renderForPlayer(Player var0, XYZ var1, XYZ var2) {
      if (ConfigValue.border_efficent_alternative) {
         Border.EfficientRenderer.render(var0, var1, var2);
      } else {
         Border.GridRenderer.render(var0, var1, var2);
      }
   }

   public static final class EfficientRenderer {
      private static final float MAX_SPREAD = 20.0F;
      private static final float MIN_SPREAD = 7.0F;
      private static final float MAX_DISTANCE = 40.0F;
      private static final float EDGE_PADDING = 2.0F;
      private static final VarParticle PRIMARY_PARTICLE = VarParticle.newInstanceByName("WITCH_MAGIC");
      private static final float PRIMARY_DENSITY = 1.0F;
      private static final VarParticle SECONDARY_PARTICLE = VarParticle.newInstanceByName("WITCH_MAGIC");
      private static final float SECONDARY_DENSITY = 3.0F;

      private EfficientRenderer() {
      }

      public static void render(Player var0, XYZ var1, XYZ var2) {
         Location var3 = var0.getLocation();
         renderFace(var0, var3, var1, var2, var1.getX(), var3.getY(), var3.getZ(), 0.0F, 1.0F, 1.0F);
         renderFace(var0, var3, var1, var2, var2.getX(), var3.getY(), var3.getZ(), 0.0F, 1.0F, 1.0F);
         renderFace(var0, var3, var1, var2, var3.getX(), var1.getY(), var3.getZ(), 1.0F, 0.0F, 1.0F);
         renderFace(var0, var3, var1, var2, var3.getX(), var2.getY(), var3.getZ(), 1.0F, 0.0F, 1.0F);
         renderFace(var0, var3, var1, var2, var3.getX(), var3.getY(), var1.getZ(), 1.0F, 1.0F, 0.0F);
         renderFace(var0, var3, var1, var2, var3.getX(), var3.getY(), var2.getZ(), 1.0F, 1.0F, 0.0F);
      }

      private static void renderFace(Player var0, Location var1, XYZ var2, XYZ var3, double var4, double var6, double var8, float var10, float var11, float var12) {
         double var13 = 0.0;
         if (var10 == 0.0F) {
            var13 = Math.abs(var4 - var1.getX());
         } else if (var11 == 0.0F) {
            var13 = Math.abs(var6 - var1.getY());
         } else if (var12 == 0.0F) {
            var13 = Math.abs(var8 - var1.getZ());
         }

         Location var15 = new Location(var1.getWorld(), var4, var6, var8);
         if (!(var13 > 40.0)) {
            float var16 = (float)(1.0 - var13 / 40.0) * 13.0F + 7.0F;
            float var17 = (float)Math.abs(var3.getX() - var2.getX());
            float var18 = (float)Math.abs(var3.getY() - var2.getY());
            float var19 = (float)Math.abs(var3.getZ() - var2.getZ());
            float var20 = Math.min(var17 / 2.0F, var16) * var10;
            float var21 = Math.min(var18 / 2.0F, var16) * var11;
            float var22 = Math.min(var19 / 2.0F, var16) * var12;
            int var23 = (int)((var20 + var21 + var22) * 1.0F);
            int var24 = (int)((var20 + var21 + var22) * 3.0F);
            var15.setX(clampCoord(var4, var2.getX() + var20 - 2.0, var3.getX() - var20 + 2.0));
            var15.setY(clampCoord(var6, var2.getY() + var21 - 2.0, var3.getY() - var21 + 2.0));
            var15.setZ(clampCoord(var8, var2.getZ() + var22 - 2.0, var3.getZ() - var22 + 2.0));
            VarParticle var25 = PRIMARY_PARTICLE;
            var25.setOffset(var20 / 4.0F, var21 / 4.0F, var22 / 4.0F);
            var25.setCount(var23);
            var25.play(var15, var0);
            var25 = SECONDARY_PARTICLE;
            var25.setOffset(var20 / 4.0F, var21 / 4.0F, var22 / 4.0F);
            var25.setCount(var24);
            var25.play(var15, var0);
         }
      }

      public static double clampCoord(double var0, double var2, double var4) {
         if (var0 < var2 && var0 > var4) {
            return (var4 - var2) / 2.0 + var2;
         } else if (var0 < var2) {
            return var2;
         } else {
            return var0 > var4 ? var4 : var0;
         }
      }
   }

   public static final class GridRenderer {
      private static final double JITTER_RADIUS = 0.4;
      private static final float MAX_GRID_RADIUS = 20.0F;
      private static final float MIN_STEP = 0.7F;
      private static final float STEP_MULTIPLIER = 2.5F;
      private static final float RENDER_DISTANCE = 33.0F;
      private static final float COLOR_DISTANCE = 40.0F;

      private GridRenderer() {
      }

      public static void render(Player var0, XYZ var1, XYZ var2) {
         XYZ var3 = var2.clone().add(1.0, 1.0, 1.0);
         ThreadLocalRandom var4 = ThreadLocalRandom.current();
         Location var5 = var0.getLocation().add(var4.nextDouble() * 0.4 * 2.0 - 0.4, var4.nextDouble() * 0.4 * 2.0 - 0.4, var4.nextDouble() * 0.4 * 2.0 - 0.4);
         Location var6 = var5.clone();
         renderFaceGrid(
            Math.abs(var5.getX() - var1.getX()),
            var5.getY(),
            var5.getZ(),
            var1.getY(),
            var3.getY(),
            var1.getZ(),
            var3.getZ(),
            (var3x, var5x, var7) -> spawnParticleAt(var6, var1.getX(), var3x, var5x, var0, var7)
         );
         renderFaceGrid(
            Math.abs(var5.getX() - var3.getX()),
            var5.getY(),
            var5.getZ(),
            var1.getY(),
            var3.getY(),
            var1.getZ(),
            var3.getZ(),
            (var3x, var5x, var7) -> spawnParticleAt(var6, var3.getX(), var3x, var5x, var0, var7)
         );
         renderFaceGrid(
            Math.abs(var5.getY() - var1.getY()),
            var5.getX(),
            var5.getZ(),
            var1.getX(),
            var3.getX(),
            var1.getZ(),
            var3.getZ(),
            (var3x, var5x, var7) -> spawnParticleAt(var6, var3x, var1.getY(), var5x, var0, var7)
         );
         renderFaceGrid(
            Math.abs(var5.getY() - var3.getY()),
            var5.getX(),
            var5.getZ(),
            var1.getX(),
            var3.getX(),
            var1.getZ(),
            var3.getZ(),
            (var3x, var5x, var7) -> spawnParticleAt(var6, var3x, var3.getY(), var5x, var0, var7)
         );
         renderFaceGrid(
            Math.abs(var5.getZ() - var1.getZ()),
            var5.getX(),
            var5.getY(),
            var1.getX(),
            var3.getX(),
            var1.getY(),
            var3.getY(),
            (var3x, var5x, var7) -> spawnParticleAt(var6, var3x, var5x, var1.getZ(), var0, var7)
         );
         renderFaceGrid(
            Math.abs(var5.getZ() - var3.getZ()),
            var5.getX(),
            var5.getY(),
            var1.getX(),
            var3.getX(),
            var1.getY(),
            var3.getY(),
            (var3x, var5x, var7) -> spawnParticleAt(var6, var3x, var5x, var3.getZ(), var0, var7)
         );
      }

      private static void renderFaceGrid(double var0, double var2, double var4, double var6, double var8, double var10, double var12, Border.GridRenderer.ParticleConsumer var14) {
         if (!(var0 > 33.0)) {
            float var15 = 1.8F;
            float var16 = (float)(1.0 - var0 / 40.0) * 20.0F;
            VarParticle var17 = createDistanceParticle(var0, true);
            VarParticle var18 = createDistanceParticle(var0, false);
            double var19 = -var16;
            double var21 = -var16;
            boolean var23 = true;

            while (var19 <= var16) {
               for (; var21 <= var16; var21 += Math.max(0.7F, Math.abs(var21 / var16) * 1.8F)) {
                  double var24 = var2 + var19;
                  double var26 = var4 + var21;
                  if (var24 >= var6 && var24 <= var8 && var26 >= var10 && var26 <= var12) {
                     var14.accept(var24, var26, (var23 ^= true) ? var17 : var18);
                  }
               }

               var19 += Math.max(0.7F, Math.abs(var19 / var16) * 1.8F);
               var21 = -var16;
            }
         }
      }

      private static VarParticle createDistanceParticle(double var0, boolean var2) {
         float var3 = Math.min(1.0F, (float)var0 / 40.0F);
         float var4 = var3;
         float var5 = 1.0F - var3;
         Color var6 = Color.fromRGB((int)(var5 * 255.0F), 100, (int)(var4 * 255.0F));
         return var2 ? VarParticle.newDyedMobSpell(var6) : VarParticle.newDyedParticle(var6);
      }

      private static void spawnParticleAt(Location var0, double var1, double var3, double var5, Player var7, VarParticle var8) {
         var0.setX(var1);
         var0.setY(var3);
         var0.setZ(var5);
         var8.play(var0, var7);
      }

      public interface ParticleConsumer {
         void accept(double var1, double var3, VarParticle var5);
      }
   }
}
