package de.marcely.bedwars.nms.v1_21_R4;

import com.mojang.authlib.GameProfile;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.protocol.EnumProtocolDirection;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.PacketPlayOutAnimation;
import net.minecraft.network.protocol.game.PacketPlayOutEntityDestroy;
import net.minecraft.network.protocol.game.PacketPlayOutEntityHeadRotation;
import net.minecraft.network.protocol.game.PacketPlayOutEntityMetadata;
import net.minecraft.network.protocol.game.PacketPlayOutEntityStatus;
import net.minecraft.network.protocol.game.PacketPlayOutSpawnEntity;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.a;
import net.minecraft.network.protocol.game.PacketPlayOutEntity.PacketPlayOutRelEntityMoveLook;
import net.minecraft.network.syncher.DataWatcher;
import net.minecraft.network.syncher.DataWatcherObject;
import net.minecraft.network.syncher.DataWatcher.Item;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.EntityPlayer;
import net.minecraft.server.level.WorldServer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.PlayerConnection;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.util.MathHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityPose;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.EntityHuman;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_21_R4.CraftServer;
import org.bukkit.craftbukkit.v1_21_R4.CraftWorld;
import org.bukkit.craftbukkit.v1_21_R4.entity.CraftPlayer;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import de.marcely.bedwars.nms.NMSEntityHandler;
import de.marcely.bedwars.util.ReflectionUtil;

public final class NMSEntityHandlerR4_21 extends NMSEntityHandler {
   private final Field connectionField = ReflectionUtil.getDeclaredField(ServerCommonPacketListenerImpl.class, "e");
   private final Field dataWatcherItemsField = ReflectionUtil.getDeclaredField(DataWatcher.class, "e");
   private final DataWatcherObject<EntityPose> entityPoseDataWatcher = (DataWatcherObject<EntityPose>)ReflectionUtil.getDeclaredFieldValue(Entity.class, "aq", (Object)null);
   private final DataWatcherObject<Byte> skinLayersDataWatcher = (DataWatcherObject<Byte>)ReflectionUtil.getDeclaredFieldValue(EntityHuman.class, "bK", (Object)null);

   @Override
   public Object createNpcPlayer(Object var1, World var2) {
      DedicatedServer var3 = ((CraftServer)Bukkit.getServer()).getServer();
      WorldServer var4 = ((CraftWorld)var2).getHandle();
      EntityPlayer var5 = new EntityPlayer(var3, var4, (GameProfile)var1, ClientInformation.a());
      this.attachDummyConnection(var5);
      return var5;
   }

   @Override
   public org.bukkit.entity.Entity getBukkitEntity(Object var1) {
      return ((Entity)var1).getBukkitEntity();
   }

   @Override
   public Object getChannel(Player var1) { try {
      NetworkManager var2 = (NetworkManager)this.connectionField.get(((CraftPlayer)var1).getHandle().f);
      return var2.n;
    } catch (Throwable _st) { throw NMSEntityHandlerR4_21._sneakyThrow(_st); } }

   @Override
   public void setPosition(Object var1, Location var2) {
      Entity var3 = (Entity)var1;
      ((Entity)var1).b(var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
      var3.r(var2.getYaw());
   }

   @Override
   public Object[] createPlayerSpawnPackets(Object var1, Object var2) {
      Object[] var3 = new Object[3];
      EntityPlayer var4 = (EntityPlayer)var1;
      var3[0] = new ClientboundPlayerInfoUpdatePacket(a.a, var4);
      var3[1] = new PacketPlayOutSpawnEntity(var4.ao(), var4.cG(), var4.dA(), var4.dC(), var4.dG(), var4.dN(), var4.dL(), var4.an(), 0, var4.dy(), var4.cA());
      var3[2] = new ClientboundPlayerInfoRemovePacket(Collections.singletonList(var4.cG()));
      return var3;
   }

   @Override
   public Object createMoveLookPacket(int var1, Location var2) {
      return new PacketPlayOutRelEntityMoveLook(var1, (short)0, (short)0, (short)0, MathHelper.g(var2.getYaw()), MathHelper.g(var2.getPitch()), false);
   }

   @Override
   public Object createSpawnPacket(Object var1) {
      Entity var2 = (Entity)var1;
      return new PacketPlayOutSpawnEntity(var2.ao(), var2.cG(), var2.dA(), var2.dC(), var2.dG(), var2.dN(), var2.dL(), var2.an(), 0, var2.dy(), var2.cA());
   }

   @Override
   public Object createHeadRotationPacket(Object var1, float var2) {
      return new PacketPlayOutEntityHeadRotation((Entity)var1, MathHelper.g(var2));
   }

   @Override
   public Object createTeleportPacket(Object var1) {
      return ClientboundEntityPositionSyncPacket.a((Entity)var1);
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
         DataWatcher var3 = ((Entity)var1).ar();
         Item[] var4 = (Item[])this.dataWatcherItemsField.get(var3);
         ArrayList var5 = new ArrayList();

         for (Item var9 : var4) {
            var5.add(var9.e());
         }

         return new PacketPlayOutEntityMetadata(var2, var5);
      } catch (Exception var10) {
         throw new RuntimeException(var10);
      }
   }

   @Override
   public Object createDestroyPacket(int var1) {
      return new PacketPlayOutEntityDestroy(new int[]{var1});
   }

   @Nullable
   @Override
   public Object createHurtAnimationPacket(int var1) {
      return new ClientboundHurtAnimationPacket(var1, 0.0F);
   }

   @Override
   public void setPose(Object var1, String var2) {
      ((Entity)var1).ar().a(this.entityPoseDataWatcher, EntityPose.valueOf(var2));
   }

   @Override
   public Object createEntity(EntityType var1, World var2) {
      return HelperR4_21.getEntityTypeByKey(var1.getName()).a(((CraftWorld)var2).getHandle(), EntitySpawnReason.f);
   }

   @Override
   public void enableSkinLayers(Object var1) {
      ((EntityHuman)var1).ar().a(this.skinLayersDataWatcher, (byte)127);
   }

   private void attachDummyConnection(EntityPlayer var1) {
      NetworkManager var2 = new NetworkManager(EnumProtocolDirection.a);
      CommonListenerCookie var3 = CommonListenerCookie.a(var1.gi(), false);
      var1.f = new PlayerConnection(((CraftServer)Bukkit.getServer()).getServer(), var2, var1, var3);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
