package de.marcely.bedwars.nms;

import org.bukkit.World;
import org.bukkit.profile.PlayerProfile;

public abstract class NMSEntityHandler21R6 extends NMSEntityHandler {
   public abstract PlayerProfile toPlayerProfile(Object var1);

   @Override
   public Object createNpcPlayer(Object var1, World var2) {
      throw new IllegalStateException("Implementation not needed");
   }

   @Override
   public Object[] createPlayerSpawnPackets(Object var1, Object var2) {
      throw new IllegalStateException("Implementation not needed");
   }

   @Override
   public void setPose(Object var1, String var2) {
      throw new IllegalStateException("Implementation not needed");
   }

   @Override
   public void enableSkinLayers(Object var1) {
      throw new IllegalStateException("Implementation not needed");
   }
}
