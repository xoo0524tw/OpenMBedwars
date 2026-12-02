package de.marcely.bedwars.tools.location;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.util.NumberConversions;
import org.bukkit.util.Vector;

public class XYZD extends XYZ implements Cloneable, ConfigurationSerializable {
   protected XYZD.Direction dir;

   public XYZD(Location var1) {
      this(var1.getX(), var1.getY(), var1.getZ());
   }

   public XYZD(Vector var1) {
      this(var1.getX(), var1.getY(), var1.getZ());
   }

   public XYZD(XYZ var1) {
      this(var1.x, var1.y, var1.z);
   }

   public XYZD(XYZD var1) {
      this(var1.x, var1.y, var1.z, var1.dir);
   }

   public XYZD() {
      this(0.0, 0.0, 0.0);
   }

   public XYZD(double var1, double var3, double var5) {
      this(var1, var3, var5, XYZD.Direction.NORTH);
   }

   public XYZD(double var1, double var3, double var5, XYZD.Direction var7) {
      Validate.notNull(var7, "direction");
      this.x = var1;
      this.y = var3;
      this.z = var5;
      this.dir = var7;
   }

   public XYZD setX(double var1) {
      this.x = var1;
      return this;
   }

   public XYZD setY(double var1) {
      this.y = var1;
      return this;
   }

   public XYZD setZ(double var1) {
      this.z = var1;
      return this;
   }

   public XYZD set(double var1, double var3, double var5) {
      this.x = var1;
      this.y = var3;
      this.z = var5;
      return this;
   }

   public XYZD set(XYZ var1) {
      this.x = var1.x;
      this.y = var1.y;
      this.z = var1.z;
      return this;
   }

   public XYZD set(Location var1) {
      this.x = var1.getX();
      this.y = var1.getY();
      this.z = var1.getZ();
      return this;
   }

   public XYZD add(double var1, double var3, double var5) {
      this.x += var1;
      this.y += var3;
      this.z += var5;
      return this;
   }

   public XYZD add(XYZ var1) {
      this.x = this.x + var1.x;
      this.y = this.y + var1.y;
      this.z = this.z + var1.z;
      return this;
   }

   public XYZD add(Location var1) {
      this.x = this.x + var1.getX();
      this.y = this.y + var1.getY();
      this.z = this.z + var1.getZ();
      return this;
   }

   public XYZD add(Vector var1) {
      this.x = this.x + var1.getX();
      this.y = this.y + var1.getY();
      this.z = this.z + var1.getZ();
      return this;
   }

   public XYZD subtract(double var1, double var3, double var5) {
      this.x -= var1;
      this.y -= var3;
      this.z -= var5;
      return this;
   }

   public XYZD subtract(XYZ var1) {
      this.x = this.x - var1.x;
      this.y = this.y - var1.y;
      this.z = this.z - var1.z;
      return this;
   }

   public XYZD subtract(Location var1) {
      this.x = this.x - var1.getX();
      this.y = this.y - var1.getY();
      this.z = this.z - var1.getZ();
      return this;
   }

   public XYZD subtract(Vector var1) {
      this.x = this.x - var1.getX();
      this.y = this.y - var1.getY();
      this.z = this.z - var1.getZ();
      return this;
   }

   public XYZD multiply(double var1) {
      this.x *= var1;
      this.y *= var1;
      this.z *= var1;
      return this;
   }

   public XYZD multiply(double var1, double var3, double var5) {
      this.x *= var1;
      this.y *= var3;
      this.z *= var5;
      return this;
   }

   public XYZD zero() {
      this.x = 0.0;
      this.y = 0.0;
      this.z = 0.0;
      return this;
   }

   @Override
   public Location toLocation(World var1) {
      return new Location(var1, this.x, this.y, this.z);
   }

   public XYZD set(XYZD var1) {
      this.x = var1.x;
      this.y = var1.y;
      this.z = var1.z;
      this.dir = var1.dir;
      return this;
   }

   public XYZD.Direction getDirection() {
      return this.dir;
   }

   public XYZD setDirection(XYZD.Direction var1) {
      Validate.notNull(var1, "direction");
      this.dir = var1;
      return this;
   }

   public XYZD clone() {
      return new XYZD(this.x, this.y, this.z, this.dir);
   }

   @Override
   public Map<String, Object> serialize() {
      HashMap var1 = new HashMap();
      var1.put("x", this.x);
      var1.put("y", this.y);
      var1.put("z", this.z);
      var1.put("direction", this.dir.name());
      return var1;
   }

   public static XYZD deserialize(Map<String, Object> var0) {
      return new XYZD(
         NumberConversions.toDouble(var0.get("x")),
         NumberConversions.toDouble(var0.get("y")),
         NumberConversions.toDouble(var0.get("z")),
         XYZD.Direction.valueOf((String)var0.get("direction"))
      );
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      }

      if (!(var1 instanceof XYZD)) {
         return false;
      }

      XYZD var2 = (XYZD)var1;
      if (!var2.canEqual(this)) {
         return false;
      }

      XYZD.Direction var3 = this.dir;
      XYZD.Direction var4 = var2.dir;
      return var3 == null ? var4 == null : var3.equals(var4);
   }

   @Generated
   @Override
   protected boolean canEqual(Object var1) {
      return var1 instanceof XYZD;
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      byte var2 = 1;
      XYZD.Direction var3 = this.dir;
      return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "XYZD(super=" + super.toString() + ", dir=" + this.dir + ")";
   }

   public enum Direction {
      NORTH(BlockFace.NORTH),
      SOUTH(BlockFace.SOUTH),
      EAST(BlockFace.EAST),
      WEST(BlockFace.WEST);

      private final BlockFace blockFace;

      Direction(BlockFace var3) {
         this.blockFace = var3;
      }

      public BlockFace asBlockFace() {
         return this.blockFace;
      }

      public int getModX() {
         switch (this) {
            case EAST:
               return 1;
            case WEST:
               return -1;
            default:
               return 0;
         }
      }

      public int getModZ() {
         switch (this) {
            case NORTH:
               return -1;
            case SOUTH:
               return 1;
            default:
               return 0;
         }
      }

      public int toLegacy() {
         switch (this) {
            case NORTH:
               return 2;
            case SOUTH:
               return 0;
            case EAST:
               return 3;
            case WEST:
               return 1;
            default:
               return -1;
         }
      }

      @Nullable
      public static XYZD.Direction fromName(String var0) {
         try {
            return valueOf(var0.toUpperCase(Locale.ENGLISH));
         } catch (IllegalArgumentException var2) {
            return null;
         }
      }

      @Nullable
      public static XYZD.Direction fromBlockFace(BlockFace var0) {
         switch (var0) {
            case NORTH:
               return NORTH;
            case SOUTH:
               return SOUTH;
            case EAST:
               return EAST;
            case WEST:
               return WEST;
            default:
               return null;
         }
      }

      @Nullable
      public static XYZD.Direction fromLegacy(int var0) {
         switch (var0) {
            case 0:
               return SOUTH;
            case 1:
               return WEST;
            case 2:
               return NORTH;
            case 3:
               return EAST;
            default:
               return null;
         }
      }
   }
}
