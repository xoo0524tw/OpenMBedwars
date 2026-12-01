package de.marcely.bedwars.hologram.entity;

import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import de.marcely.bedwars.api.world.hologram.skin.ArmorStandHologramSkin;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.VarSound;
import java.util.List;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.team.Damageable;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.hologram.Hologram;
import de.marcely.bedwars.hologram.packet.PacketHologramEquipment;
import de.marcely.bedwars.hologram.packet.PacketHologramListener;
import de.marcely.bedwars.hologram.packet.PacketHologramSkin;

public final class ArmorStand extends PacketHologramSkin<ArmorStandParameters> implements ArmorStandHologramSkin, Damageable, EquipmentHolder {
   private volatile Object spawnPacket;
   private Object destroyPacket;
   private final PacketHologramEquipment equipment = new PacketHologramEquipment(this);
   private final Hologram parentHologram;
   private volatile boolean small;

   public ArmorStand(PacketHologramListener var1, Location var2) {
      this(var1, var2, null);
   }

   public ArmorStand(PacketHologramListener var1, Location var2, @Nullable Hologram var3) {
      super(var1, var2);
      this.parentHologram = var3;
   }

   public HologramSkinType getType() {
      return HologramSkinType.ARMOR_STAND;
   }

   public EntityType getEntityType() {
      return EntityType.ARMOR_STAND;
   }

   public float getWidth() {
      return this.small ? 0.25F : 0.5F;
   }

   public float getHeight() {
      return this.small ? 0.9875F : 1.975F;
   }

   @Nullable
   public VarSound getDamageSound() {
      return Sounds.ENTITY_ARMOR_STAND_HIT;
   }

   @Nullable
   public VarSound getDeathSound() {
      return Sounds.ENTITY_ARMOR_STAND_BREAK;
   }

   public void applyParameters(ArmorStandParameters var1) {
      try {
         this.nmsEntity = Version.getEntityHandler().createEntity(EntityType.ARMOR_STAND, this.location.getWorld());
         this.entityId = this.getBukkitEntity().getEntityId();
         this.setLocationInternal(this.location, true);
         this.setCustomName(var1.name);
         var1.applyTo((org.bukkit.entity.ArmorStand)this.getBukkitEntity(), this);
         this.refreshSpawnPacket();
         this.destroyPacket = createDestroyPacket(this.entityId);
         if (var1.small != null) {
            this.small = var1.small;
         }
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   @Override
   public List<Player> getSeeingPlayers() {
      return this.parentHologram != null ? this.parentHologram.getSeeingPlayers() : super.getSeeingPlayers();
   }

   @Override
   public void sendSpawnPackets(Player var1) {
      Version.getHandler().sendPacket(var1, this.spawnPacket);
      if (Version.getInfo().getMajorVersion() >= 15) {
         this.sendMetadataPacket(var1);
      }

      this.equipment.sendEquipmentPackets(var1);
   }

   @Override
   public void sendDespawnPackets(Player var1) {
      Version.getHandler().sendPacket(var1, this.destroyPacket);
   }

   @Override
   public void sendTeleportPackets(Player var1, boolean var2) {
      Version.getHandler().sendPacket(var1, Version.getEntityHandler().createTeleportPacket(this.nmsEntity));
      Version.getHandler().sendPacket(var1, Version.getEntityHandler().createMoveLookPacket(this.entityId, this.location));
   }

   @Override
   public void refreshSpawnPacket() {
      this.spawnPacket = Version.getEntityHandler().createSpawnPacket(this.nmsEntity);
   }

   @Override
   public void setCustomName(@Nullable String var1) {
      this.setBukkitCustomName(var1);
   }

   @Override
   public void copyFrom(PacketHologramSkin<?> var1) {
      super.copyFrom(var1);
      if (var1.getType() == this.getType()) {
         ArmorStand var2 = (ArmorStand)var1;
         this.equipment.copyFrom(var2.equipment);
         this.small = var2.small;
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
