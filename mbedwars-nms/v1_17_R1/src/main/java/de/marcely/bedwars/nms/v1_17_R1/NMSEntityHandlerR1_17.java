package de.marcely.bedwars.nms.v1_17_R1;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.protocol.game.PacketPlayOutAnimation;
import net.minecraft.network.protocol.game.PacketPlayOutEntityDestroy;
import net.minecraft.network.protocol.game.PacketPlayOutEntityHeadRotation;
import net.minecraft.network.protocol.game.PacketPlayOutEntityMetadata;
import net.minecraft.network.protocol.game.PacketPlayOutEntityStatus;
import net.minecraft.network.protocol.game.PacketPlayOutEntityTeleport;
import net.minecraft.network.protocol.game.PacketPlayOutNamedEntitySpawn;
import net.minecraft.network.protocol.game.PacketPlayOutPlayerInfo;
import net.minecraft.network.protocol.game.PacketPlayOutSpawnEntityLiving;
import net.minecraft.network.protocol.game.PacketPlayOutEntity.PacketPlayOutRelEntityMoveLook;
import net.minecraft.network.protocol.game.PacketPlayOutPlayerInfo.EnumPlayerInfoAction;
import net.minecraft.network.syncher.DataWatcher;
import net.minecraft.network.syncher.DataWatcherObject;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.EntityPlayer;
import net.minecraft.server.level.WorldServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityLiving;
import net.minecraft.world.entity.EntityPose;
import net.minecraft.world.entity.player.EntityHuman;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_17_R1.CraftServer;
import org.bukkit.craftbukkit.v1_17_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_17_R1.entity.CraftPlayer;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import de.marcely.bedwars.nms.NMSEntityHandler;
import de.marcely.bedwars.util.ReflectionUtil;

public final class NMSEntityHandlerR1_17 extends NMSEntityHandler {
   private final DataWatcherObject<EntityPose> entityPoseDataWatcher = (DataWatcherObject<EntityPose>)ReflectionUtil.getDeclaredFieldValue(Entity.class, "ad", (Object)null);
   private final DataWatcherObject<Byte> skinLayersDataWatcher = (DataWatcherObject<Byte>)ReflectionUtil.getDeclaredFieldValue(EntityHuman.class, "bP", (Object)null);

   @Override
   public Object createNpcPlayer(Object var1, World var2) {
      DedicatedServer var3 = ((CraftServer)Bukkit.getServer()).getServer();
      WorldServer var4 = ((CraftWorld)var2).getHandle();
      return new EntityPlayer(var3, var4, (GameProfile)var1);
   }

   @Override
   public org.bukkit.entity.Entity getBukkitEntity(Object var1) {
      return ((Entity)var1).getBukkitEntity();
   }

   @Override
   public Object getChannel(Player var1) {
      return ((CraftPlayer)var1).getHandle().b.a.k;
   }

   @Override
   public void setPosition(Object var1, Location var2) {
      Entity var3 = (Entity)var1;
      ((Entity)var1).setLocation(var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
      var3.setHeadRotation(var2.getYaw());
   }

   @Override
   public Object[] createPlayerSpawnPackets(Object var1, Object var2) {
      return new Object[]{
         new PacketPlayOutPlayerInfo(EnumPlayerInfoAction.valueOf("ADD_PLAYER"), new EntityPlayer[]{(EntityPlayer)var1}),
         new PacketPlayOutNamedEntitySpawn((EntityHuman)var1),
         new PacketPlayOutPlayerInfo(EnumPlayerInfoAction.valueOf("REMOVE_PLAYER"), new EntityPlayer[]{(EntityPlayer)var1})
      };
   }

   @Override
   public Object createMoveLookPacket(int var1, Location var2) {
      return new PacketPlayOutRelEntityMoveLook(
         var1, (short)0, (short)0, (short)0, (byte)(var2.getYaw() * 256.0F / 360.0F), (byte)(var2.getPitch() * 256.0F / 360.0F), false
      );
   }

   @Override
   public Object createSpawnPacket(Object var1) {
      return new PacketPlayOutSpawnEntityLiving((EntityLiving)var1);
   }

   @Override
   public Object createHeadRotationPacket(Object var1, float var2) {
      return new PacketPlayOutEntityHeadRotation((Entity)var1, (byte)(var2 * 256.0F / 360.0F));
   }

   @Override
   public Object createTeleportPacket(Object var1) {
      return new PacketPlayOutEntityTeleport((Entity)var1);
   }

   @Override
   public Object createAnimationPacket(Object var1, int var2) {
      return new PacketPlayOutAnimation((Entity)var1, var2);
   }

   @Override
   public Object createEntityStatusPacket(Object var1, byte var2) {
      return new PacketPlayOutEntityStatus((Entity)var1, var2);
   }

   @Override
   public Object createMetadataPacket(Object var1, int var2) {
      DataWatcher var3 = ((Entity)var1).getDataWatcher();
      return new PacketPlayOutEntityMetadata(var2, var3, true);
   }

   @Override
   public Object createDestroyPacket(int var1) {
      try {
         return new PacketPlayOutEntityDestroy(var1);
      } catch (Throwable var5) {
         try {
            return PacketPlayOutEntityDestroy.class.getConstructor(int[].class).newInstance(new int[]{var1});
         } catch (Exception var4) {
            throw new RuntimeException(var4);
         }
      }
   }

   @Override
   public void setPose(Object var1, String var2) {
      ((Entity)var1).getDataWatcher().set(this.entityPoseDataWatcher, EntityPose.valueOf(var2));
   }

   @Override
   public Object createEntity(EntityType var1, World var2) {
      return HelperR1_17.getEntityTypeByKey(var1.getName()).a(((CraftWorld)var2).getHandle());
   }

   @Override
   public void enableSkinLayers(Object var1) {
      ((EntityHuman)var1).getDataWatcher().set(this.skinLayersDataWatcher, (byte)127);
   }
}
