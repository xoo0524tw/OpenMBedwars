package de.marcely.bedwars.game.location;

import java.io.Serializable;
import org.bukkit.Location;
import org.bukkit.World;

@Deprecated
public class XYZW extends XYZ implements Serializable {
   private static final long serialVersionUID = 1L;
   public String world;

   public XYZW(World var1, double var2, double var4, double var6) {
      this(var1.getName(), var2, var4, var6);
   }

   public XYZW(String var1, double var2, double var4, double var6) {
      super(var2, var4, var6);
      this.world = var1;
   }

   public XYZW(Location var1) {
      this(var1.getWorld(), var1.getX(), var1.getY(), var1.getZ());
   }
}
