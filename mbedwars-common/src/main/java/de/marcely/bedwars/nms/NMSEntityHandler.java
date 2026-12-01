package de.marcely.bedwars.nms;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public abstract class NMSEntityHandler {
   public abstract Object createNpcPlayer(Object var1, World var2);

   public abstract Entity getBukkitEntity(Object var1);

   public abstract Object getChannel(Player var1);

   public abstract void setPosition(Object var1, Location var2);

   public abstract Object[] createPlayerSpawnPackets(Object var1, Object var2);

   public abstract Object createMoveLookPacket(int var1, Location var2);

   public abstract Object createSpawnPacket(Object var1);

   public abstract Object createHeadRotationPacket(Object var1, float var2);

   public abstract Object createTeleportPacket(Object var1);

   public abstract Object createAnimationPacket(Object var1, int var2);

   public abstract Object createEntityStatusPacket(Object var1, byte var2);

   public abstract Object createMetadataPacket(Object var1, int var2);

   public abstract Object createDestroyPacket(int var1);

   @Nullable
   public Object createHurtAnimationPacket(int var1) {
      return null;
   }

   public abstract Object createEntity(EntityType var1, World var2);

   public abstract void enableSkinLayers(Object var1);

   public void setPose(Object var1, String var2) {
   }
}
