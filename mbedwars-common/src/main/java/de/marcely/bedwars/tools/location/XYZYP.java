package de.marcely.bedwars.tools.location;

import java.util.HashMap;
import java.util.Map;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.util.NumberConversions;
import org.bukkit.util.Vector;

public class XYZYP extends XYZ implements Cloneable, ConfigurationSerializable {
   private float yaw;
   private float pitch;

   public XYZYP(Location var1) {
      this(var1.getX(), var1.getY(), var1.getZ(), var1.getYaw(), var1.getPitch());
   }

   public XYZYP(Vector var1) {
      this(var1.getX(), var1.getY(), var1.getZ());
   }

   public XYZYP(XYZ var1) {
      this(var1.x, var1.y, var1.z);
   }

   public XYZYP(XYZYP var1) {
      this(var1.x, var1.y, var1.z, var1.yaw, var1.pitch);
   }

   public XYZYP() {
      this(0.0, 0.0, 0.0, 0.0F, 0.0F);
   }

   public XYZYP(double var1, double var3, double var5) {
      this(var1, var3, var5, 0.0F, 0.0F);
   }

   public XYZYP(double var1, double var3, double var5, float var7, float var8) {
      super(var1, var3, var5);
      this.yaw = var7;
      this.pitch = var8;
   }

   public XYZYP setX(double var1) {
      this.x = var1;
      return this;
   }

   public XYZYP setY(double var1) {
      this.y = var1;
      return this;
   }

   public XYZYP setZ(double var1) {
      this.z = var1;
      return this;
   }

   public XYZYP set(double var1, double var3, double var5) {
      this.x = var1;
      this.y = var3;
      this.z = var5;
      return this;
   }

   public XYZYP set(XYZ var1) {
      this.x = var1.x;
      this.y = var1.y;
      this.z = var1.z;
      return this;
   }

   public XYZYP set(Location var1) {
      this.x = var1.getX();
      this.y = var1.getY();
      this.z = var1.getZ();
      this.yaw = var1.getYaw();
      this.pitch = var1.getPitch();
      return this;
   }

   public XYZYP add(double var1, double var3, double var5) {
      this.x += var1;
      this.y += var3;
      this.z += var5;
      return this;
   }

   public XYZYP add(XYZ var1) {
      this.x = this.x + var1.x;
      this.y = this.y + var1.y;
      this.z = this.z + var1.z;
      return this;
   }

   public XYZYP add(Location var1) {
      this.x = this.x + var1.getX();
      this.y = this.y + var1.getY();
      this.z = this.z + var1.getZ();
      return this;
   }

   public XYZYP add(Vector var1) {
      this.x = this.x + var1.getX();
      this.y = this.y + var1.getY();
      this.z = this.z + var1.getZ();
      return this;
   }

   public XYZYP subtract(double var1, double var3, double var5) {
      this.x -= var1;
      this.y -= var3;
      this.z -= var5;
      return this;
   }

   public XYZYP subtract(XYZ var1) {
      this.x = this.x - var1.x;
      this.y = this.y - var1.y;
      this.z = this.z - var1.z;
      return this;
   }

   public XYZYP subtract(Location var1) {
      this.x = this.x - var1.getX();
      this.y = this.y - var1.getY();
      this.z = this.z - var1.getZ();
      return this;
   }

   public XYZYP subtract(Vector var1) {
      this.x = this.x - var1.getX();
      this.y = this.y - var1.getY();
      this.z = this.z - var1.getZ();
      return this;
   }

   public XYZYP multiply(double var1) {
      this.x *= var1;
      this.y *= var1;
      this.z *= var1;
      return this;
   }

   public XYZYP multiply(double var1, double var3, double var5) {
      this.x *= var1;
      this.y *= var3;
      this.z *= var5;
      return this;
   }

   public XYZYP zero() {
      this.x = 0.0;
      this.y = 0.0;
      this.z = 0.0;
      return this;
   }

   @Override
   public Location toLocation(World var1) {
      return new Location(var1, this.x, this.y, this.z, this.yaw, this.pitch);
   }

   public XYZYP set(XYZYP var1) {
      this.x = var1.x;
      this.y = var1.y;
      this.z = var1.z;
      this.yaw = var1.yaw;
      this.pitch = var1.pitch;
      return this;
   }

   public float getYaw() {
      return this.yaw;
   }

   public float getPitch() {
      return this.pitch;
   }

   public XYZYP setYaw(float var1) {
      this.yaw = var1;
      return this;
   }

   public XYZYP setPitch(float var1) {
      this.pitch = var1;
      return this;
   }

   public XYZYP clone() {
      return new XYZYP(this.x, this.y, this.z, this.yaw, this.pitch);
   }

   @Override
   public Map<String, Object> serialize() {
      HashMap var1 = new HashMap();
      var1.put("x", this.x);
      var1.put("y", this.y);
      var1.put("z", this.z);
      var1.put("yaw", this.yaw);
      var1.put("pitch", this.pitch);
      return var1;
   }

   public static XYZYP deserialize(Map<String, Object> var0) {
      return new XYZYP(
         NumberConversions.toDouble(var0.get("x")),
         NumberConversions.toDouble(var0.get("y")),
         NumberConversions.toDouble(var0.get("z")),
         NumberConversions.toFloat(var0.get("yaw")),
         NumberConversions.toFloat(var0.get("pitch"))
      );
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof XYZYP)) {
         return false;
      } else {
         XYZYP var2 = (XYZYP)var1;
         if (!var2.canEqual(this)) {
            return false;
         } else {
            return Float.compare(this.getYaw(), var2.getYaw()) != 0 ? false : Float.compare(this.getPitch(), var2.getPitch()) == 0;
         }
      }
   }

   @Generated
   @Override
   protected boolean canEqual(Object var1) {
      return var1 instanceof XYZYP;
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + Float.floatToIntBits(this.getYaw());
      return var2 * 59 + Float.floatToIntBits(this.getPitch());
   }

   @Generated
   @Override
   public String toString() {
      return "XYZYP(super=" + super.toString() + ", yaw=" + this.getYaw() + ", pitch=" + this.getPitch() + ")";
   }
}
