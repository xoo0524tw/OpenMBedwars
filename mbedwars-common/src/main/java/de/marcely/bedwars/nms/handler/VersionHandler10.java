package de.marcely.bedwars.nms.handler;

import org.bukkit.entity.Entity;

public abstract class VersionHandler10 extends VersionHandler9 {
   public VersionHandler10(int var1) {
      super(var1);
   }

   @Override
   public void setEntitySilent(Entity var1, boolean var2) {
      var1.setSilent(var2);
   }
}
