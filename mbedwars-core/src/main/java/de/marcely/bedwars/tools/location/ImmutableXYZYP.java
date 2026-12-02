package de.marcely.bedwars.tools.location;

import org.bukkit.Location;
import org.bukkit.util.Vector;

public final class ImmutableXYZYP extends XYZYP {
   public ImmutableXYZYP(Location var1) {
      super(var1);
   }

   public ImmutableXYZYP(Vector var1) {
      super(var1);
   }

   public ImmutableXYZYP(XYZ var1) {
      super(var1);
   }

   public ImmutableXYZYP(XYZYP var1) {
      super(var1);
   }

   public ImmutableXYZYP() {
   }

   public ImmutableXYZYP(double var1, double var3, double var5) {
      super(var1, var3, var5);
   }

   public ImmutableXYZYP(double var1, double var3, double var5, float var7, float var8) {
      super(var1, var3, var5, var7, var8);
   }

   @Override
   public XYZYP setX(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP setY(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP setZ(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP set(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP set(XYZ var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP set(Location var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP add(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP add(XYZ var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP add(Location var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP add(Vector var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP subtract(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP subtract(XYZ var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP subtract(Location var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP subtract(Vector var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP multiply(double var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP multiply(double var1, double var3, double var5) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP zero() {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP setYaw(float var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }

   @Override
   public XYZYP setPitch(float var1) {
      throw new UnsupportedOperationException("Trying to modify an immutable object");
   }
}
