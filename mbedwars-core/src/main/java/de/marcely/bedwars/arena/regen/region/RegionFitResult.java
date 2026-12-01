package de.marcely.bedwars.arena.regen.region;

import lombok.Generated;
import org.bukkit.World;

public final class RegionFitResult {
   public static final byte STATE_SUCCESS = 0;
   public static final byte STATE_NO_SPACE = 1;
   public static final byte STATE_WORLD_CREATE_FAILED = 2;
   private final byte state;
   private final World world;
   private final int minX;
   private final int minZ;
   private final int maxX;
   private final int maxZ;
   private final int deltaX;
   private final int deltaZ;
   private final Runnable onCornersSet;

   public RegionFitResult(byte var1) {
      this(var1, null, 0, 0, 0, 0, 0, 0, null);
   }

   @Generated
   public RegionFitResult(byte var1, World var2, int var3, int var4, int var5, int var6, int var7, int var8, Runnable var9) {
      this.state = var1;
      this.world = var2;
      this.minX = var3;
      this.minZ = var4;
      this.maxX = var5;
      this.maxZ = var6;
      this.deltaX = var7;
      this.deltaZ = var8;
      this.onCornersSet = var9;
   }

   @Generated
   public byte getState() {
      return this.state;
   }

   @Generated
   public World getWorld() {
      return this.world;
   }

   @Generated
   public int getMinX() {
      return this.minX;
   }

   @Generated
   public int getMinZ() {
      return this.minZ;
   }

   @Generated
   public int getMaxX() {
      return this.maxX;
   }

   @Generated
   public int getMaxZ() {
      return this.maxZ;
   }

   @Generated
   public int getDeltaX() {
      return this.deltaX;
   }

   @Generated
   public int getDeltaZ() {
      return this.deltaZ;
   }

   @Generated
   public Runnable getOnCornersSet() {
      return this.onCornersSet;
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof RegionFitResult)) {
         return false;
      } else {
         RegionFitResult var2 = (RegionFitResult)var1;
         if (this.getState() != var2.getState()) {
            return false;
         } else if (this.getMinX() != var2.getMinX()) {
            return false;
         } else if (this.getMinZ() != var2.getMinZ()) {
            return false;
         } else if (this.getMaxX() != var2.getMaxX()) {
            return false;
         } else if (this.getMaxZ() != var2.getMaxZ()) {
            return false;
         } else if (this.getDeltaX() != var2.getDeltaX()) {
            return false;
         } else if (this.getDeltaZ() != var2.getDeltaZ()) {
            return false;
         } else {
            World var3 = this.getWorld();
            World var4 = var2.getWorld();
            if (var3 == null ? var4 == null : var3.equals(var4)) {
               Runnable var5 = this.getOnCornersSet();
               Runnable var6 = var2.getOnCornersSet();
               return var5 == null ? var6 == null : var5.equals(var6);
            } else {
               return false;
            }
         }
      }
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getState();
      var2 = var2 * 59 + this.getMinX();
      var2 = var2 * 59 + this.getMinZ();
      var2 = var2 * 59 + this.getMaxX();
      var2 = var2 * 59 + this.getMaxZ();
      var2 = var2 * 59 + this.getDeltaX();
      var2 = var2 * 59 + this.getDeltaZ();
      World var3 = this.getWorld();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Runnable var4 = this.getOnCornersSet();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "RegionFitResult(state="
         + this.getState()
         + ", world="
         + this.getWorld()
         + ", minX="
         + this.getMinX()
         + ", minZ="
         + this.getMinZ()
         + ", maxX="
         + this.getMaxX()
         + ", maxZ="
         + this.getMaxZ()
         + ", deltaX="
         + this.getDeltaX()
         + ", deltaZ="
         + this.getDeltaZ()
         + ", onCornersSet="
         + this.getOnCornersSet()
         + ")";
   }
}
