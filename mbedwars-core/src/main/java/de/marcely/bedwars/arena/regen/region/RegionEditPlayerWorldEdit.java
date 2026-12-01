package de.marcely.bedwars.arena.regen.region;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import de.marcely.bedwars.hook.worldedit.WorldEditInjection;

public final class RegionEditPlayerWorldEdit extends RegionEditPlayer {
   private final WorldEditInjection Dr;

   public RegionEditPlayerWorldEdit(Player var1, WorldEditInjection var2) {
      super(var1);
      this.Dr = var2;
   }

   @Override
   public void setPos1(Location var1) {
      this.Dr.setPrimaryPosition(this.Dl, var1);
   }

   @Override
   public void setPos2(Location var1) {
      this.Dr.setSecondaryPosition(this.Dl, var1);
   }

   @Override
   public Location getMinCorner() {
      return this.Dr.getSelectionMin(this.Dl);
   }

   @Override
   public Location getMaxCorner() {
      return this.Dr.getSelectionMax(this.Dl);
   }
}
