package de.marcely.bedwars.tools.location;

import java.util.HashMap;
import java.util.Map;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.util.NumberConversions;
import org.bukkit.util.Vector;

public class IntXYZ implements Cloneable, ConfigurationSerializable {
   protected int x;
   protected int y;
   protected int z;

   public IntXYZ() {
      this(0, 0, 0);
   }

   public IntXYZ(Location var1) {
      this(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ());
   }

   public IntXYZ(Vector var1) {
      this(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ());
   }

   public IntXYZ(XYZ var1) {
      this(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ());
   }

   public IntXYZ(Block var1) {
      this(var1.getX(), var1.getY(), var1.getZ());
   }

   public IntXYZ(int var1, int var2, int var3) {
      this.x = var1;
      this.y = var2;
      this.z = var3;
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public int getZ() {
      return this.z;
   }

   public IntXYZ setX(int var1) {
      this.x = var1;
      return this;
   }

   public IntXYZ setY(int var1) {
      this.y = var1;
      return this;
   }

   public IntXYZ setZ(int var1) {
      this.z = var1;
      return this;
   }

   public IntXYZ set(int var1, int var2, int var3) {
      this.x = var1;
      this.y = var2;
      this.z = var3;
      return this;
   }

   public IntXYZ set(XYZ var1) {
      this.x = var1.getBlockX();
      this.y = var1.getBlockY();
      this.z = var1.getBlockZ();
      return this;
   }

   public IntXYZ set(Location var1) {
      this.x = var1.getBlockX();
      this.y = var1.getBlockY();
      this.z = var1.getBlockZ();
      return this;
   }

   public IntXYZ set(Block var1) {
      this.x = var1.getX();
      this.y = var1.getY();
      this.z = var1.getZ();
      return this;
   }

   public IntXYZ add(int var1, int var2, int var3) {
      this.x += var1;
      this.y += var2;
      this.z += var3;
      return this;
   }

   public IntXYZ add(IntXYZ var1) {
      this.x = this.x + var1.x;
      this.y = this.y + var1.y;
      this.z = this.z + var1.z;
      return this;
   }

   public IntXYZ subtract(int var1, int var2, int var3) {
      this.x -= var1;
      this.y -= var2;
      this.z -= var3;
      return this;
   }

   public IntXYZ subtract(IntXYZ var1) {
      this.x = this.x - var1.x;
      this.y = this.y - var1.y;
      this.z = this.z - var1.z;
      return this;
   }

   public IntXYZ multiply(int var1) {
      this.x *= var1;
      this.y *= var1;
      this.z *= var1;
      return this;
   }

   public IntXYZ multiply(int var1, int var2, int var3) {
      this.x *= var1;
      this.y *= var2;
      this.z *= var3;
      return this;
   }

   public IntXYZ zero() {
      this.x = 0;
      this.y = 0;
      this.z = 0;
      return this;
   }

   public boolean isZero() {
      return this.x == 0 && this.y == 0 && this.z == 0;
   }

   public double distance(IntXYZ var1) {
      return Math.sqrt(this.distanceSquared(var1));
   }

   public double distanceSquared(IntXYZ var1) {
      return NumberConversions.square(this.x - var1.x) + NumberConversions.square(this.y - var1.y) + NumberConversions.square(this.z - var1.z);
   }

   public Location toLocation(World var1) {
      return new Location(var1, this.x, this.y, this.z);
   }

   public Vector toVector() {
      return new Vector(this.x, this.y, this.z);
   }

   public Block getBlock(World var1) {
      return var1.getBlockAt(this.x, this.y, this.z);
   }

   public boolean equalsBlockCoords(XYZ var1) {
      return this.x == var1.getBlockX() && this.y == var1.getBlockY() && this.z == var1.getBlockZ();
   }

   public boolean equalsBlockCoords(Location var1) {
      return this.x == var1.getBlockX() && this.y == var1.getBlockY() && this.z == var1.getBlockZ();
   }

   public boolean equalsBlockCoords(Block var1) {
      return this.x == var1.getX() && this.y == var1.getY() && this.z == var1.getZ();
   }

   public IntXYZ clone() {
      return new IntXYZ(this.x, this.y, this.z);
   }

   public Map<String, Object> serialize() {
      HashMap var1 = new HashMap();
      var1.put("x", this.x);
      var1.put("y", this.y);
      var1.put("z", this.z);
      return var1;
   }

   public static IntXYZ deserialize(Map<String, Object> var0) {
      return new IntXYZ(NumberConversions.toInt(var0.get("x")), NumberConversions.toInt(var0.get("y")), NumberConversions.toInt(var0.get("z")));
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof IntXYZ)) {
         return false;
      } else {
         IntXYZ var2 = (IntXYZ)var1;
         if (!var2.canEqual(this)) {
            return false;
         } else if (this.getX() != var2.getX()) {
            return false;
         } else {
            return this.getY() != var2.getY() ? false : this.getZ() == var2.getZ();
         }
      }
   }

   @Generated
   protected boolean canEqual(Object var1) {
      return var1 instanceof IntXYZ;
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getX();
      var2 = var2 * 59 + this.getY();
      return var2 * 59 + this.getZ();
   }

   @Generated
   @Override
   public String toString() {
      return "IntXYZ(x=" + this.getX() + ", y=" + this.getY() + ", z=" + this.getZ() + ")";
   }
}
