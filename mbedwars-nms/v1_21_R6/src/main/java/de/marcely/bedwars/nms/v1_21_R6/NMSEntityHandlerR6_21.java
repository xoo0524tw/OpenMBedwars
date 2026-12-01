package de.marcely.bedwars.nms.v1_21_R6;

import com.mojang.authlib.GameProfile;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.PacketPlayOutAnimation;
import net.minecraft.network.protocol.game.PacketPlayOutEntityDestroy;
import net.minecraft.network.protocol.game.PacketPlayOutEntityHeadRotation;
import net.minecraft.network.protocol.game.PacketPlayOutEntityMetadata;
import net.minecraft.network.protocol.game.PacketPlayOutEntityStatus;
import net.minecraft.network.protocol.game.PacketPlayOutSpawnEntity;
import net.minecraft.network.protocol.game.PacketPlayOutEntity.PacketPlayOutRelEntityMoveLook;
import net.minecraft.network.syncher.DataWatcher;
import net.minecraft.network.syncher.DataWatcher.Item;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.util.MathHelper;
import net.minecraft.world.entity.EntitySpawnReason;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_21_R6.CraftWorld;
import org.bukkit.craftbukkit.v1_21_R6.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_21_R6.profile.CraftPlayerProfile;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.profile.PlayerProfile;
import de.marcely.bedwars.nms.NMSEntityHandler21R6;
import de.marcely.bedwars.util.ReflectionUtil;

public final class NMSEntityHandlerR6_21 extends NMSEntityHandler21R6 {
   private final Field connectionField = ReflectionUtil.getDeclaredField(ServerCommonPacketListenerImpl.class, "e");
   private final Field dataWatcherItemsField = ReflectionUtil.getDeclaredField(DataWatcher.class, "e");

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
      NetworkManager var2 = (NetworkManager)this.connectionField.get(((CraftPlayer)var1).getHandle().g);
      return var2.n;
    } catch (Throwable _st) { throw NMSEntityHandlerR6_21._sneakyThrow(_st); } }

   @Override
   public void setPosition(Object var1, Location var2) {
      net.minecraft.world.entity.Entity var3 = (net.minecraft.world.entity.Entity)var1;
      ((net.minecraft.world.entity.Entity)var1).b(var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
      var3.r(var2.getYaw());
   }

   @Override
   public Object createMoveLookPacket(int var1, Location var2) {
      return new PacketPlayOutRelEntityMoveLook(var1, (short)0, (short)0, (short)0, MathHelper.g(var2.getYaw()), MathHelper.g(var2.getPitch()), false);
   }

   @Override
   public Object createSpawnPacket(Object var1) {
      net.minecraft.world.entity.Entity var2 = (net.minecraft.world.entity.Entity)var1;
      return new PacketPlayOutSpawnEntity(var2.az(), var2.cT(), var2.dK(), var2.dM(), var2.dQ(), var2.dZ(), var2.dX(), var2.ax(), 0, var2.dI(), var2.cN());
   }

   @Override
   public Object createHeadRotationPacket(Object var1, float var2) {
      return new PacketPlayOutEntityHeadRotation((net.minecraft.world.entity.Entity)var1, MathHelper.g(var2));
   }

   @Override
   public Object createTeleportPacket(Object var1) {
      return ClientboundEntityPositionSyncPacket.a((net.minecraft.world.entity.Entity)var1);
   }

   @Override
   public Object createAnimationPacket(Object var1, int var2) {
      return new PacketPlayOutAnimation((net.minecraft.world.entity.Entity)var1, var2);
   }

   @Override
   public Object createEntityStatusPacket(Object var1, byte var2) {
      return new PacketPlayOutEntityStatus((net.minecraft.world.entity.Entity)var1, var2);
   }

   @Override
   public Object createMetadataPacket(Object var1, int var2) {
      try {
         DataWatcher var3 = ((net.minecraft.world.entity.Entity)var1).aC();
         Item[] var4 = (Item[])this.dataWatcherItemsField.get(var3);
         ArrayList var5 = new ArrayList(var4.length);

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
   public Object createEntity(EntityType var1, World var2) {
      return HelperR6_21.getEntityTypeByKey(var1.getName()).a(((CraftWorld)var2).getHandle(), EntitySpawnReason.f);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
