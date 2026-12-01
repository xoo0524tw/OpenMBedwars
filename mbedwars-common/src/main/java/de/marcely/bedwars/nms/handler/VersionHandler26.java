package de.marcely.bedwars.nms.handler;

import org.bukkit.Location;

public abstract class VersionHandler26 extends VersionHandler21 {
   public VersionHandler26(int var1) {
      super(var1);
   }

   public abstract Object withTeleportY(Object var1, double var2);

   public abstract Object withPacketEntityId(Object var1, int var2);

   @Override
   public boolean isWorldLoaded(Location var1) {
      return var1.isWorldLoaded();
   }
}
