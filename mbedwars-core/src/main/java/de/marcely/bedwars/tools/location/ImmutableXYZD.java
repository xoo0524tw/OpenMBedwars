package de.marcely.bedwars.tools.location;

import org.bukkit.Location;
import org.bukkit.util.Vector;

public final class ImmutableXYZD extends XYZD {
   public ImmutableXYZD(Location var1) {
      super(var1);
   }

   public ImmutableXYZD(Vector var1) {
      super(var1);
   }

   public ImmutableXYZD(XYZ var1) {
      super(var1);
   }

   public ImmutableXYZD(XYZD var1) {
      super(var1);
   }

   public ImmutableXYZD() {
   }

   public ImmutableXYZD(double var1, double var3, double var5) {
      super(var1, var3, var5);
   }

   public ImmutableXYZD(double var1, double var3, double var5, XYZD.Direction var7) {
      super(var1, var3, var5, var7);
   }

   @Override
   public XYZD setX(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD setY(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD setZ(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD set(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD set(XYZ var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD set(Location var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD add(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD add(XYZ var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD add(Location var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD add(Vector var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD subtract(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD subtract(XYZ var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD subtract(Location var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD subtract(Vector var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD multiply(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD multiply(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD zero() {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZD setDirection(XYZD.Direction var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }
}
