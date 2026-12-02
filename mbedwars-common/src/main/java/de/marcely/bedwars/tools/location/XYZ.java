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

public class XYZ implements Cloneable, ConfigurationSerializable {
   protected double x;
   protected double y;
   protected double z;

   public XYZ() {
      this(0.0, 0.0, 0.0);
   }

   public XYZ(Location var1) {
      this(var1.getX(), var1.getY(), var1.getZ());
   }

   public XYZ(Vector var1) {
      this(var1.getX(), var1.getY(), var1.getZ());
   }

   public XYZ(XYZ var1) {
      this(var1.x, var1.y, var1.z);
   }

   public XYZ(IntXYZ var1) {
      this(var1.x, var1.y, var1.z);
   }

   public XYZ(double var1, double var3, double var5) {
      this.x = var1;
      this.y = var3;
      this.z = var5;
   }

   public double getX() {
      return this.x;
   }

   public double getY() {
      return this.y;
   }

   public double getZ() {
      return this.z;
   }

   public int getBlockX() {
      return NumberConversions.floor(this.x);
   }

   public int getBlockY() {
      return NumberConversions.floor(this.y);
   }

   public int getBlockZ() {
      return NumberConversions.floor(this.z);
   }

   public XYZ setX(double var1) {
      this.x = var1;
      return this;
   }

   public XYZ setY(double var1) {
      this.y = var1;
      return this;
   }

   public XYZ setZ(double var1) {
      this.z = var1;
      return this;
   }

   public XYZ set(double var1, double var3, double var5) {
      this.x = var1;
      this.y = var3;
      this.z = var5;
      return this;
   }

   public XYZ set(XYZ var1) {
      this.x = var1.x;
      this.y = var1.y;
      this.z = var1.z;
      return this;
   }

   public XYZ set(IntXYZ var1) {
      this.x = var1.x;
      this.y = var1.y;
      this.z = var1.z;
      return this;
   }

   public XYZ set(Location var1) {
      this.x = var1.getX();
      this.y = var1.getY();
      this.z = var1.getZ();
      return this;
   }

   public XYZ add(double var1, double var3, double var5) {
      this.x += var1;
      this.y += var3;
      this.z += var5;
      return this;
   }

   public XYZ add(XYZ var1) {
      this.x = this.x + var1.x;
      this.y = this.y + var1.y;
      this.z = this.z + var1.z;
      return this;
   }

   public XYZ add(IntXYZ var1) {
      this.x = this.x + var1.x;
      this.y = this.y + var1.y;
      this.z = this.z + var1.z;
      return this;
   }

   public XYZ add(Location var1) {
      this.x = this.x + var1.getX();
      this.y = this.y + var1.getY();
      this.z = this.z + var1.getZ();
      return this;
   }

   public XYZ add(Vector var1) {
      this.x = this.x + var1.getX();
      this.y = this.y + var1.getY();
      this.z = this.z + var1.getZ();
      return this;
   }

   public XYZ subtract(double var1, double var3, double var5) {
      this.x -= var1;
      this.y -= var3;
      this.z -= var5;
      return this;
   }

   public XYZ subtract(XYZ var1) {
      this.x = this.x - var1.x;
      this.y = this.y - var1.y;
      this.z = this.z - var1.z;
      return this;
   }

   public XYZ subtract(IntXYZ var1) {
      this.x = this.x - var1.x;
      this.y = this.y - var1.y;
      this.z = this.z - var1.z;
      return this;
   }

   public XYZ subtract(Location var1) {
      this.x = this.x - var1.getX();
      this.y = this.y - var1.getY();
      this.z = this.z - var1.getZ();
      return this;
   }

   public XYZ subtract(Vector var1) {
      this.x = this.x - var1.getX();
      this.y = this.y - var1.getY();
      this.z = this.z - var1.getZ();
      return this;
   }

   public XYZ multiply(double var1) {
      this.x *= var1;
      this.y *= var1;
      this.z *= var1;
      return this;
   }

   public XYZ multiply(double var1, double var3, double var5) {
      this.x *= var1;
      this.y *= var3;
      this.z *= var5;
      return this;
   }

   public XYZ zero() {
      this.x = 0.0;
      this.y = 0.0;
      this.z = 0.0;
      return this;
   }

   public boolean isZero() {
      return this.x == 0.0 && this.y == 0.0 && this.z == 0.0;
   }

   public double distance(Location var1) {
      return Math.sqrt(this.distanceSquared(var1));
   }

   public double distanceSquared(Location var1) {
      return NumberConversions.square(this.x - var1.getX()) + NumberConversions.square(this.y - var1.getY()) + NumberConversions.square(this.z - var1.getZ());
   }

   public double distance(XYZ var1) {
      return Math.sqrt(this.distanceSquared(var1));
   }

   public double distanceSquared(XYZ var1) {
      return NumberConversions.square(this.x - var1.x) + NumberConversions.square(this.y - var1.y) + NumberConversions.square(this.z - var1.z);
   }

   public Location toLocation(World var1) {
      return new Location(var1, this.x, this.y, this.z);
   }

   public Vector toVector() {
      return new Vector(this.x, this.y, this.z);
   }

   public Block getBlock(World var1) {
      return var1.getBlockAt((int)this.x, (int)this.y, (int)this.z);
   }

   public boolean equalsBlockCoords(XYZ var1) {
      return this.getBlockX() == var1.getBlockX() && this.getBlockY() == var1.getBlockY() && this.getBlockZ() == var1.getBlockZ();
   }

   public boolean equalsBlockCoords(Location var1) {
      return this.getBlockX() == var1.getBlockX() && this.getBlockY() == var1.getBlockY() && this.getBlockZ() == var1.getBlockZ();
   }

   public boolean equalsBlockCoords(Block var1) {
      return this.getBlockX() == var1.getX() && this.getBlockY() == var1.getY() && this.getBlockZ() == var1.getZ();
   }

   public XYZ clone() {
      return new XYZ(this.x, this.y, this.z);
   }

   public Map<String, Object> serialize() {
      HashMap var1 = new HashMap();
      var1.put("x", this.x);
      var1.put("y", this.y);
      var1.put("z", this.z);
      return var1;
   }

   public static XYZ deserialize(Map<String, Object> var0) {
      return new XYZ(NumberConversions.toDouble(var0.get("x")), NumberConversions.toDouble(var0.get("y")), NumberConversions.toDouble(var0.get("z")));
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof XYZ)) {
         return false;
      } else {
         XYZ var2 = (XYZ)var1;
         if (!var2.canEqual(this)) {
            return false;
         } else if (Double.compare(this.getX(), var2.getX()) != 0) {
            return false;
         } else {
            return Double.compare(this.getY(), var2.getY()) != 0 ? false : Double.compare(this.getZ(), var2.getZ()) == 0;
         }
      }
   }

   @Generated
   protected boolean canEqual(Object var1) {
      return var1 instanceof XYZ;
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      long var3 = Double.doubleToLongBits(this.getX());
      var2 = var2 * 59 + (int)(var3 >>> 32 ^ var3);
      long var5 = Double.doubleToLongBits(this.getY());
      var2 = var2 * 59 + (int)(var5 >>> 32 ^ var5);
      long var7 = Double.doubleToLongBits(this.getZ());
      return var2 * 59 + (int)(var7 >>> 32 ^ var7);
   }

   @Generated
   @Override
   public String toString() {
      return "XYZ(x=" + this.getX() + ", y=" + this.getY() + ", z=" + this.getZ() + ")";
   }
}
