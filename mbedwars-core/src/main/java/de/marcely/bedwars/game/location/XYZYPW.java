package de.marcely.bedwars.game.location;

import java.io.Serializable;
import org.bukkit.Location;
import org.bukkit.World;

@Deprecated
public class XYZYPW extends XYZW implements Serializable {
   private static final long serialVersionUID = 1L;
   public float yaw = 0.0F;
   public float pitch = 0.0F;

   public XYZYPW(World var1, double var2, double var4, double var6, float var8, float var9) {
      this(var1.getName(), var2, var4, var6, var8, var9);
   }

   public XYZYPW(String var1, double var2, double var4, double var6, float var8, float var9) {
      super(var1, var2, var4, var6);
      this.yaw = var8;
      this.pitch = var9;
   }

   public XYZYPW(Location var1) {
      this(var1.getWorld(), var1.getX(), var1.getY(), var1.getZ(), var1.getYaw(), var1.getPitch());
   }
}
