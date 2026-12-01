package de.marcely.bedwars.hologram.entity;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ExecutionChain;
import de.marcely.bedwars.tools.Skin;
import de.marcely.bedwars.tools.Validate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.protocol.ProtocolLib;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.hologram.packet.PacketHologramEquipment;
import de.marcely.bedwars.hologram.packet.PacketHologramListener;
import de.marcely.bedwars.hologram.packet.PacketHologramSkin;

public final class NPCPlayer extends NPC {
   public static final String EMPTY_NAME = "§4§2§0";
   private GameProfile gameProfile;
   private volatile Object[] spawnPackets;
   private volatile Object metadataPacket;
   private Object destroyPacket;
   private final Map<Player, ExecutionChain> activeSpawnChains = new HashMap<>();
   public final PacketHologramEquipment equipment;

   public NPCPlayer(PacketHologramListener var1, Location var2) {
      super(var1, var2);
      Validate.isTrue(!isMannequinSupported(), "This type of NPC is not supported");
      this.equipment = new PacketHologramEquipment(this);
   }

   public float getWidth() {
      return 0.6F;
   }

   public float getHeight() {
      return 1.8F;
   }

   public void applyParameters(NPCParameters var1) {
      try {
         this.gameProfile = new GameProfile(UUID.randomUUID(), "");
         this.nmsEntity = Version.getEntityHandler().createNpcPlayer(this.gameProfile, this.location.getWorld());
         this.entityId = this.getBukkitEntity().getEntityId();
         this.destroyPacket = createDestroyPacket(this.entityId);
         this.setLocationInternal(this.location, true);
         this.setCustomName("");
         this.refreshSpawnPacket();
         var1.applyTo(this);
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   @Override
   protected void sendNpcSpawnPackets(Player var1) {
      ExecutionChain var2 = this.activeSpawnChains.get(var1);
      if (var2 == null || !var2.isRunning()) {
         final ExecutionChain var2f = ExecutionChain.init(MBedwars.instance).error(var2x -> this.activeSpawnChains.remove(var1));
         ProtocolLib var3 = (ProtocolLib)Service.hookManager.getHook(ProtocolLib.class);
         boolean var4 = var3 != null && var3.hasConflictingListeners();
         Consumer var5 = var3x -> {
            if (var4) {
               var2f.syncLater(2L);
            }

            var2f.then(() -> Version.getHandler().sendPacket(var1, var3x));
         };
         var2f.then(() -> Version.getHandler().sendPacket(var1, this.spawnPackets[0]));
         var5.accept(this.spawnPackets[1]);
         var5.accept(this.metadataPacket);
         var2f.asyncLater(25L).then(() -> Version.getHandler().sendPacket(var1, this.spawnPackets[2])).then(() -> this.sendPostSpawnPackets(var1)).then(() -> this.activeSpawnChains.remove(var1)).run();
         this.activeSpawnChains.put(var1, var2f);
      }
   }

   private void sendPostSpawnPackets(Player var1) {
      Version.getHandler().sendPacket(var1, this.metadataPacket);
      this.equipment.sendEquipmentPackets(var1);

      try {
         Object var2 = Version.getEntityHandler().createHeadRotationPacket(this.nmsEntity, this.location.getYaw());
         Version.getHandler().sendPacket(var1, var2);
      } catch (Exception var3) {
         var3.printStackTrace();
      }

      Object var4 = Version.getEntityHandler().createHeadRotationPacket(this.nmsEntity, this.location.getYaw());
      Version.getHandler().sendPacket(var1, var4);
   }

   @Override
   public void sendDespawnPackets(Player var1) {
      if (this.spawnPackets[1] != null) {
         ExecutionChain var2 = this.activeSpawnChains.get(var1);
         if (var2 != null) {
            var2.cancel(() -> {
               if (this.activeSpawnChains.remove(var1, var2)) {
                  Version.getHandler().sendPacket(var1, this.destroyPacket);
                  Version.getHandler().sendPacket(var1, this.spawnPackets[2]);
               }
            });
         } else {
            Version.getHandler().sendPacket(var1, this.destroyPacket);
         }
      }
   }

   @Override
   public void sendTeleportPackets(Player var1, boolean var2) {
      Object var3 = Version.getEntityHandler().createTeleportPacket(this.nmsEntity);
      Version.getHandler().sendPacket(var1, var3);
      Object var4 = Version.getEntityHandler().createHeadRotationPacket(this.nmsEntity, this.location.getYaw());
      Version.getHandler().sendPacket(var1, var4);
   }

   @Override
   public void refreshSpawnPacket() {
      try {
         this.spawnPackets = Version.getEntityHandler().createPlayerSpawnPackets(this.nmsEntity, this.gameProfile);
      } catch (Exception var2) {
         var2.printStackTrace();
      }
   }

   @Override
   public void setCustomName(@Nullable String var1) {
      String var2 = "§4§2§0";
      String var3 = null;
      if (var1 != null) {
         String[] var4 = StringUtil.splitNewlines(var1);
         if (var4.length == 1 && var4[0].getBytes().length < 16) {
            var2 = var1;
         } else {
            var3 = var1;
         }
      }

      try {
         super.setCustomName(var3);
         ReflectionUtil.getDeclaredField(this.gameProfile.getClass(), "name").set(this.gameProfile, var2);
      } catch (IllegalArgumentException | IllegalAccessException var5) {
         var5.printStackTrace();
      }
   }

   @Override
   protected void applySkin(@Nullable Skin var1) {
      applyProfileSkin(this.gameProfile, var1);

      try {
         Version.getEntityHandler().enableSkinLayers(this.nmsEntity);
         this.metadataPacket = this.createMetadataPacket();
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public void setSkin(@Nullable Skin var1) {
      if (!Objects.equals(var1, this.skin)) {
         this.skin = var1;
         this.runOnHologramThread(() -> {
            this.applySkin(var1);

            for (Player var3 : this.getSeeingPlayers()) {
               Version.getHandler().sendPacket(var3, this.metadataPacket);
            }
         });
      }
   }

   public void setSneaking(boolean var1) {
      ((Player)this.getBukkitEntity()).setSneaking(var1);
      if (var1) {
         Version.getEntityHandler().setPose(this.nmsEntity, "CROUCHING");
      } else {
         Version.getEntityHandler().setPose(this.nmsEntity, "STANDING");
      }

      this.updateBukkitMetadata();
   }

   public boolean isSneaking() {
      return ((Player)this.getBukkitEntity()).isSneaking();
   }

   @Override
   public void copyFrom(PacketHologramSkin<?> var1) {
      super.copyFrom(var1);
      if (var1.getType() == this.getType()) {
         NPCPlayer var2 = (NPCPlayer)var1;
         this.equipment.copyFrom(var2.equipment);
      }
   }

   private static void applyProfileSkin(GameProfile var0, @Nullable Skin var1) {
      PropertyMap var2 = var0.getProperties();
      var2.removeAll("textures");
      if (var1 != null) {
         var2.put("textures", new Property("textures", var1.getTexture(), var1.getSignature()));
      }
   }

   @Generated
   public PacketHologramEquipment getEquipmentImpl() {
      return this.equipment;
   }

   @Override
   public de.marcely.bedwars.api.world.hologram.HologramEquipment getEquipment() {
      return this.getEquipmentImpl();
   }
}
