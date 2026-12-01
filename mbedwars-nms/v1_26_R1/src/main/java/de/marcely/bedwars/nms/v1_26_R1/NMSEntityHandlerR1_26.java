package de.marcely.bedwars.nms.v1_26_R1;

import com.mojang.authlib.GameProfile;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.VecDelta;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket.PosRot;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.DataItem;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.profile.CraftPlayerProfile;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.profile.PlayerProfile;
import de.marcely.bedwars.nms.NMSEntityHandler21R6;
import de.marcely.bedwars.util.ReflectionUtil;

public final class NMSEntityHandlerR1_26 extends NMSEntityHandler21R6 {
   private final Field connectionField = ReflectionUtil.getDeclaredField(ServerCommonPacketListenerImpl.class, "connection");
   private final Field dataWatcherItemsField = ReflectionUtil.getDeclaredField(SynchedEntityData.class, "itemsById");
   private Constructor<?> moveLookPacketConstructor;

   @Override
   public PlayerProfile toPlayerProfile(Object var1) {
      return new CraftPlayerProfile((GameProfile)var1);
   }

   @Override
   public Entity getBukkitEntity(Object var1) {
      return ((net.minecraft.world.entity.Entity)var1).getBukkitEntity();
   }

   @Override
   public Object getChannel(Player var1) { try {
      Connection var2 = (Connection)this.connectionField.get(((CraftPlayer)var1).getHandle().connection);
      return var2.channel;
    } catch (Throwable _st) { throw NMSEntityHandlerR1_26._sneakyThrow(_st); } }

   @Override
   public void setPosition(Object var1, Location var2) {
      net.minecraft.world.entity.Entity var3 = (net.minecraft.world.entity.Entity)var1;
      ((net.minecraft.world.entity.Entity)var1).snapTo(var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
      var3.setYHeadRot(var2.getYaw());
   }

   @Override
   public Object createMoveLookPacket(int var1, Location var2) {
      try {
         return new PosRot(var1, VecDelta.ZERO, Mth.packDegrees(var2.getYaw()), Mth.packDegrees(var2.getPitch()), false);
      } catch (NoClassDefFoundError var6) {
         try {
            if (this.moveLookPacketConstructor == null) {
               this.moveLookPacketConstructor = ReflectionUtil.getDeclaredConstructor(PosRot.class, new Class[]{int.class, short.class, short.class, short.class, byte.class, byte.class, boolean.class});
            }

            return this.moveLookPacketConstructor.newInstance(var1, (short)0, (short)0, (short)0, Mth.packDegrees(var2.getYaw()), Mth.packDegrees(var2.getPitch()), false);
         } catch (ReflectiveOperationException var5) {
            throw new RuntimeException(var5);
         }
      }
   }

   @Override
   public Object createSpawnPacket(Object var1) {
      net.minecraft.world.entity.Entity var2 = (net.minecraft.world.entity.Entity)var1;
      return new ClientboundAddEntityPacket(
         var2.getId(),
         var2.getUUID(),
         var2.getX(),
         var2.getY(),
         var2.getZ(),
         var2.getXRot(),
         var2.getYRot(),
         var2.getType(),
         0,
         var2.getDeltaMovement(),
         var2.getYHeadRot()
      );
   }

   @Override
   public Object createHeadRotationPacket(Object var1, float var2) {
      return new ClientboundRotateHeadPacket((net.minecraft.world.entity.Entity)var1, Mth.packDegrees(var2));
   }

   @Override
   public Object createTeleportPacket(Object var1) {
      return ClientboundEntityPositionSyncPacket.of((net.minecraft.world.entity.Entity)var1);
   }

   @Override
   public Object createAnimationPacket(Object var1, int var2) {
      return new ClientboundAnimatePacket((net.minecraft.world.entity.Entity)var1, var2);
   }

   @Override
   public Object createEntityStatusPacket(Object var1, byte var2) {
      return new ClientboundEntityEventPacket((net.minecraft.world.entity.Entity)var1, var2);
   }

   @Override
   public Object createMetadataPacket(Object var1, int var2) {
      try {
         SynchedEntityData var3 = ((net.minecraft.world.entity.Entity)var1).getEntityData();
         DataItem[] var4 = (DataItem[])this.dataWatcherItemsField.get(var3);
         ArrayList var5 = new ArrayList(var4.length);

         for (DataItem var9 : var4) {
            var5.add(var9.value());
         }

         return new ClientboundSetEntityDataPacket(var2, var5);
      } catch (Exception var10) {
         throw new RuntimeException(var10);
      }
   }

   @Override
   public Object createDestroyPacket(int var1) {
      return new ClientboundRemoveEntitiesPacket(new int[]{var1});
   }

   @Nullable
   @Override
   public Object createHurtAnimationPacket(int var1) {
      return new ClientboundHurtAnimationPacket(var1, 0.0F);
   }

   @Override
   public Object createEntity(EntityType var1, World var2) {
      return HelperR1_26.getEntityTypeByKey(var1.getName()).create(((CraftWorld)var2).getHandle(), EntitySpawnReason.MOB_SUMMONED);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
