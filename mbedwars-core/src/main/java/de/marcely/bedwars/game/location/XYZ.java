package de.marcely.bedwars.game.location;

import java.io.Serializable;

@Deprecated
public class XYZ implements Serializable {
   private static final long serialVersionUID = 1054369555018442319L;
   public double x = 0.0;
   public double y = 0.0;
   public double z = 0.0;

   public XYZ() {
   }

   public XYZ(double var1, double var3, double var5) {
      this.x = var1;
      this.y = var3;
      this.z = var5;
   }

   @Override
   public String toString() {
      return this.x + "," + this.y + "," + this.z;
   }
}
