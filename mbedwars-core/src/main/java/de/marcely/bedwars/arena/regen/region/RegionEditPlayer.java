package de.marcely.bedwars.arena.regen.region;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public abstract class RegionEditPlayer {
   protected final Player Dl;

   public RegionEditPlayer(Player var1) {
      this.Dl = var1;
   }

   public abstract void setPos1(@Nullable Location var1);

   public abstract void setPos2(@Nullable Location var1);

   @Nullable
   public abstract Location getMinCorner();

   @Nullable
   public abstract Location getMaxCorner();

   public boolean hasSelection() {
      return this.getMinCorner() != null && this.getMaxCorner() != null;
   }

   @Generated
   public Player getPlayer() {
      return this.Dl;
   }
}
