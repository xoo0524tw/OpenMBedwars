package de.marcely.bedwars.hologram.entity;

import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import de.marcely.bedwars.api.world.hologram.skin.LivingEntityHologramSkin;
import de.marcely.bedwars.tools.NMSHelper;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.VarSound;
import java.util.List;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.team.Damageable;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.hologram.packet.PacketHologramEquipment;
import de.marcely.bedwars.hologram.packet.PacketHologramListener;
import de.marcely.bedwars.hologram.packet.PacketHologramSkin;

public final class LivingEntity extends PacketHologramSkin<LivingEntityParameters> implements LivingEntityHologramSkin, Damageable, EquipmentHolder {
   private volatile Object spawnPacket;
   private volatile Object destroyPacket;
   private final PacketHologramEquipment equipment = new PacketHologramEquipment(this);
   private volatile EntityType entityType;
   private volatile float width;
   private volatile float height;
   private volatile VarSound damageSound;
   private volatile VarSound deathSound;

   public LivingEntity(PacketHologramListener var1, Location var2) {
      super(var1, var2);
   }

   public HologramSkinType getType() {
      return HologramSkinType.LIVING;
   }

   public void applyParameters(LivingEntityParameters var1) {
      this.setEntityType(var1.entityType);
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
      if (!var2) {
         Object var3 = Version.getEntityHandler().createTeleportPacket(this.nmsEntity);
         Version.getHandler().sendPacket(var1, var3);
      }

      Object var4 = Version.getEntityHandler().createHeadRotationPacket(this.nmsEntity, this.location.getYaw());
      Version.getHandler().sendPacket(var1, var4);
   }

   @Override
   public void refreshSpawnPacket() {
      this.spawnPacket = Version.getEntityHandler().createSpawnPacket(this.nmsEntity);
   }

   @Override
   public void setLocationInternal(Location var1, boolean var2) {
      super.setLocationInternal(var1, var2);
   }

   @Override
   public void copyFrom(PacketHologramSkin<?> var1) {
      super.copyFrom(var1);
      if (var1.getType() == this.getType()) {
         this.setEntityType(var1.getEntityType());
         this.equipment.copyFrom(((LivingEntity)var1).equipment);
      }
   }

   public void setEntityType(EntityType var1) {
      if (this.entityType != var1) {
         Validate.isTrue(org.bukkit.entity.LivingEntity.class.isAssignableFrom(var1.getEntityClass()), "Class of EntityType must implement LivingEntity");
         List<Player> var2 = this.listener.getSeeingPlayers();
         var2.forEach(this::sendDespawnPackets);

         try {
            this.nmsEntity = Version.getEntityHandler().createEntity(var1, this.location.getWorld());
            this.entityType = var1;
            this.entityId = this.getBukkitEntity().getEntityId();
            this.destroyPacket = createDestroyPacket(this.entityId);
            this.setLocationInternal(this.location, true);
            Entity var3 = this.getBukkitEntity();
            Sound var4 = NMSHelper.get().getEntityDamageSound(var3);
            Sound var5 = NMSHelper.get().getEntityDeathSound(var3);
            this.width = NMSHelper.get().getEntityWidth(var3);
            this.height = NMSHelper.get().getEntityHeight(var3);
            this.damageSound = var4 != null ? VarSound.from(var4) : null;
            this.deathSound = var5 != null ? VarSound.from(var5) : null;
            String var7 = this.getDisplayName();
            if (var7 != null) {
               this.setCustomName(null);
               this.setCustomName(var7);
            }

            this.refreshSpawnPacket();
         } catch (Exception var6) {
            var6.printStackTrace();
         }

         var2.forEach(this::sendSpawnPackets);
      }
   }

   @Generated
   public PacketHologramEquipment getEquipmentImpl() {
      return this.equipment;
   }

   @Generated
   public EntityType getEntityType() {
      return this.entityType;
   }

   @Generated
   public float getWidth() {
      return this.width;
   }

   @Generated
   public float getHeight() {
      return this.height;
   }

   @Generated
   public VarSound getDamageSound() {
      return this.damageSound;
   }

   @Generated
   public VarSound getDeathSound() {
      return this.deathSound;
   }

   @Override
   public de.marcely.bedwars.api.world.hologram.HologramEquipment getEquipment() {
      return this.getEquipmentImpl();
   }
}
