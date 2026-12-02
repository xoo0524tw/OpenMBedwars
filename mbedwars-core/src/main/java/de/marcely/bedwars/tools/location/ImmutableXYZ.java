package de.marcely.bedwars.tools.location;

import org.bukkit.Location;
import org.bukkit.util.Vector;

public final class ImmutableXYZ extends XYZ {
   public ImmutableXYZ() {
      super(0.0, 0.0, 0.0);
   }

   public ImmutableXYZ(Location var1) {
      super(var1.getX(), var1.getY(), var1.getZ());
   }

   public ImmutableXYZ(Vector var1) {
      super(var1.getX(), var1.getY(), var1.getZ());
   }

   public ImmutableXYZ(XYZ var1) {
      this(var1.getX(), var1.getY(), var1.getZ());
   }

   public ImmutableXYZ(double var1, double var3, double var5) {
      super(var1, var3, var5);
   }

   @Override
   public XYZ setX(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ setY(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ setZ(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ set(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ set(XYZ var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ set(Location var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ add(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ add(XYZ var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ add(Location var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ add(Vector var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ subtract(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ subtract(XYZ var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ subtract(Location var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ subtract(Vector var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ multiply(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ multiply(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZ zero() {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }
}
