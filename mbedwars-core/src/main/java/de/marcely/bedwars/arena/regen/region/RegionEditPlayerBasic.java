package de.marcely.bedwars.arena.regen.region;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class RegionEditPlayerBasic extends RegionEditPlayer {
   private Location Dm;
   private Location Dn;
   private Location Do;
   private Location Dp;
   private boolean Dq = true;

   public RegionEditPlayerBasic(Player var1) {
      super(var1);
   }

   @Override
   public void setPos1(Location var1) {
      this.Dm = var1;
      this.Dq = true;
   }

   @Override
   public void setPos2(Location var1) {
      this.Dn = var1;
      this.Dq = true;
   }

   @Override
   public Location getMinCorner() {
      this.recalculateBounds();
      return this.Do;
   }

   @Override
   public Location getMaxCorner() {
      this.recalculateBounds();
      return this.Dp;
   }

   private void recalculateBounds() {
      if (this.Dm != null && this.Dn != null) {
         if (this.Dm.getWorld() == this.Dl.getWorld() && this.Dn.getWorld() == this.Dl.getWorld()) {
            if (this.Dq) {
               this.Dq = false;
               double var1 = Math.min(this.Dm.getX(), this.Dn.getX());
               double var3 = Math.min(this.Dm.getY(), this.Dn.getY());
               double var5 = Math.min(this.Dm.getZ(), this.Dn.getZ());
               double var7 = Math.max(this.Dm.getX(), this.Dn.getX());
               double var9 = Math.max(this.Dm.getY(), this.Dn.getY());
               double var11 = Math.max(this.Dm.getZ(), this.Dn.getZ());
               if (this.Do == null) {
                  this.Do = new Location(this.Dl.getWorld(), var1, var3, var5);
                  this.Dp = new Location(this.Dl.getWorld(), var7, var9, var11);
               } else {
                  this.Do.zero().add(var1, var3, var5);
                  this.Dp.zero().add(var7, var9, var11);
               }
            }
         } else {
            this.Do = null;
            this.Dp = null;
         }
      } else {
         this.Do = null;
         this.Dp = null;
      }
   }
}
