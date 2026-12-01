package de.marcely.bedwars.nms.handler;

import org.bukkit.World;

public abstract class VersionHandler17 extends VersionHandler16 {
   public VersionHandler17(int var1) {
      super(var1);
   }

   public int getMinHeight(World var1) {
      return var1.getMinHeight();
   }

   public int getMaxHeight(World var1) {
      return var1.getMaxHeight();
   }

   @Override
   public boolean cancelBlockTick(World var1, int var2, int var3, int var4) {
      throw new IllegalStateException("Not supported");
   }
}
