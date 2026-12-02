package de.marcely.bedwars.tools.location;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.Vector;

public final class ImmutableLocation extends Location {
   public ImmutableLocation(Location var1) {
      this(var1.getWorld(), var1.getX(), var1.getY(), var1.getZ(), var1.getYaw(), var1.getPitch());
   }

   public ImmutableLocation(World var1, double var2, double var4, double var6) {
      super(var1, var2, var4, var6);
   }

   public ImmutableLocation(World var1, double var2, double var4, double var6, float var8, float var9) {
      super(var1, var2, var4, var6, var8, var9);
   }

   public void setWorld(World var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public void setX(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public void setY(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public void setZ(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public void setYaw(float var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public void setPitch(float var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public Location setDirection(Vector var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public Location add(Location var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public Location add(Vector var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public Location add(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public Location subtract(Location var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public Location subtract(Vector var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public Location subtract(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public Location multiply(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public Location zero() {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   public ImmutableLocation clone() {
      return (ImmutableLocation)super.clone();
   }

   public Location cloneMutable() {
      return new Location(this.getWorld(), this.getX(), this.getY(), this.getZ(), this.getYaw(), this.getPitch());
   }
}
