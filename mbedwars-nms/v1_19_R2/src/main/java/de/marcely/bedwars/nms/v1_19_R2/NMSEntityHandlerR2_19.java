package de.marcely.bedwars.nms.v1_19_R2;

import com.mojang.authlib.GameProfile;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.PacketPlayOutAnimation;
import net.minecraft.network.protocol.game.PacketPlayOutEntityDestroy;
import net.minecraft.network.protocol.game.PacketPlayOutEntityHeadRotation;
import net.minecraft.network.protocol.game.PacketPlayOutEntityMetadata;
import net.minecraft.network.protocol.game.PacketPlayOutEntityStatus;
import net.minecraft.network.protocol.game.PacketPlayOutEntityTeleport;
import net.minecraft.network.protocol.game.PacketPlayOutNamedEntitySpawn;
import net.minecraft.network.protocol.game.PacketPlayOutSpawnEntity;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.a;
import net.minecraft.network.protocol.game.PacketPlayOutEntity.PacketPlayOutRelEntityMoveLook;
import net.minecraft.network.syncher.DataWatcher;
import net.minecraft.network.syncher.DataWatcherObject;
import net.minecraft.network.syncher.DataWatcher.Item;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.EntityPlayer;
import net.minecraft.server.level.WorldServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityPose;
import net.minecraft.world.entity.player.EntityHuman;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_19_R2.CraftServer;
import org.bukkit.craftbukkit.v1_19_R2.CraftWorld;
import org.bukkit.craftbukkit.v1_19_R2.entity.CraftPlayer;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import de.marcely.bedwars.nms.NMSEntityHandler;
import de.marcely.bedwars.util.ReflectionUtil;

public final class NMSEntityHandlerR2_19 extends NMSEntityHandler {
   private final Field dataWatcherItemsField = ReflectionUtil.getDeclaredField(DataWatcher.class, "e");
   private final DataWatcherObject<EntityPose> entityPoseDataWatcher = (DataWatcherObject<EntityPose>)ReflectionUtil.getDeclaredFieldValue(Entity.class, "ad", (Object)null);
   private final DataWatcherObject<Byte> skinLayersDataWatcher = (DataWatcherObject<Byte>)ReflectionUtil.getDeclaredFieldValue(EntityHuman.class, "bO", (Object)null);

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
      return ((CraftPlayer)var1).getHandle().b.b.m;
   }

   @Override
   public void setPosition(Object var1, Location var2) {
      Entity var3 = (Entity)var1;
      ((Entity)var1).b(var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
      var3.l(var2.getYaw());
   }

   @Override
   public Object[] createPlayerSpawnPackets(Object var1, Object var2) {
      Object[] var3 = new Object[3];
      EntityPlayer var4 = (EntityPlayer)var1;
      var3[0] = new ClientboundPlayerInfoUpdatePacket(a.a, var4);
      var3[1] = new PacketPlayOutNamedEntitySpawn(var4);
      var3[2] = new ClientboundPlayerInfoRemovePacket(Collections.singletonList(var4.cs()));
      return var3;
   }

   @Override
   public Object createMoveLookPacket(int var1, Location var2) {
      return new PacketPlayOutRelEntityMoveLook(
         var1, (short)0, (short)0, (short)0, (byte)(var2.getYaw() * 256.0F / 360.0F), (byte)(var2.getPitch() * 256.0F / 360.0F), false
      );
   }

   @Override
   public Object createSpawnPacket(Object var1) {
      return new PacketPlayOutSpawnEntity((Entity)var1);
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
      try {
         DataWatcher var3 = ((Entity)var1).al();
         Map<?, Item> var4 = (Map<?, Item>)this.dataWatcherItemsField.get(var3);
         return new PacketPlayOutEntityMetadata(var2, var4.values().stream().map(Item::e).collect(Collectors.toList()));
      } catch (Exception var5) {
         throw new RuntimeException(var5);
      }
   }

   @Override
   public Object createDestroyPacket(int var1) {
      return new PacketPlayOutEntityDestroy(new int[]{var1});
   }

   @Override
   public void setPose(Object var1, String var2) {
      ((Entity)var1).al().b(this.entityPoseDataWatcher, EntityPose.valueOf(var2));
   }

   @Override
   public Object createEntity(EntityType var1, World var2) {
      return HelperR2_19.getEntityTypeByKey(var1.getName()).a(((CraftWorld)var2).getHandle());
   }

   @Override
   public void enableSkinLayers(Object var1) {
      ((EntityHuman)var1).al().b(this.skinLayersDataWatcher, (byte)127);
   }
}
