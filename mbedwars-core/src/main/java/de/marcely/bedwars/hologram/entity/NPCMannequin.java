package de.marcely.bedwars.hologram.entity;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Skin;
import de.marcely.bedwars.tools.Validate;
import java.util.Objects;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.wrapper.WMannequin;
import de.marcely.bedwars.compat.wrapper.Wrappers;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.packet.PacketHologramEquipment;
import de.marcely.bedwars.hologram.packet.PacketHologramListener;
import de.marcely.bedwars.hologram.packet.PacketHologramSkin;

public final class NPCMannequin extends NPC {
   private static final EntityType MANNEQUIN_TYPE = BukkitUtil.parseEntityType("MANNEQUIN");
   private final UUID profileUuid;
   private final LivingEntity delegateEntity;
   private WMannequin mannequinWrapper;

   public NPCMannequin(PacketHologramListener var1, Location var2) {
      super(var1, var2);
      Validate.isTrue(isMannequinSupported(), "This type of NPC is not supported");
      this.profileUuid = UUID.randomUUID();
      this.delegateEntity = new LivingEntity(var1, var2);
   }

   public float getWidth() {
      return this.delegateEntity.getWidth();
   }

   public float getHeight() {
      return this.delegateEntity.getHeight();
   }

   public void applyParameters(NPCParameters var1) {
      this.delegateEntity.applyParameters(new LivingEntityParameters().entityType(MANNEQUIN_TYPE));
      this.entityId = this.delegateEntity.getEntityId();
      this.nmsEntity = this.delegateEntity.getNMSEntity();
      this.mannequinWrapper = Wrappers.wrapMannequin(this.getBukkitEntity());
      this.mannequinWrapper.hideDescription();
      this.mannequinWrapper.showAllSkinParts();
      var1.applyTo(this);
   }

   @Override
   public void sendDespawnPackets(Player var1) {
      this.delegateEntity.sendDespawnPackets(var1);
   }

   @Override
   public void sendTeleportPackets(Player var1, boolean var2) {
      this.delegateEntity.sendTeleportPackets(var1, false);
   }

   @Override
   public void refreshSpawnPacket() {
      this.delegateEntity.refreshSpawnPacket();
   }

   @Override
   protected void sendNpcSpawnPackets(Player var1) {
      this.delegateEntity.sendSpawnPackets(var1);
   }

   @Override
   public void setLocationInternal(Location var1, boolean var2) {
      super.setLocationInternal(var1, var2);
      this.delegateEntity.setLocationInternal(var1, var2);
   }

   @Override
   protected void applySkin(@Nullable Skin var1) {
      if (var1 == null) {
         this.mannequinWrapper.resetProfile();
      } else {
         this.mannequinWrapper.setProfile(this.profileUuid, "UNDEFINED", var1);
      }
   }

   public void setSkin(@Nullable Skin var1) {
      if (!Objects.equals(var1, this.skin)) {
         this.skin = var1;
         this.runOnHologramThread(() -> {
            this.applySkin(var1);
            this.delegateEntity.updateBukkitMetadata();
         });
      }
   }

   public void setSneaking(boolean var1) {
      Pose var2 = var1 ? Pose.SNEAKING : Pose.STANDING;
      if (this.mannequinWrapper.getPose() != var2) {
         Service.synchronizer.runOnMainThread(() -> {
            this.mannequinWrapper.setPose(var2);
            this.delegateEntity.updateBukkitMetadata();
         });
      }
   }

   public boolean isSneaking() {
      return this.mannequinWrapper.getPose() == Pose.SNEAKING;
   }

   public PacketHologramEquipment getEquipmentImpl() {
      return this.delegateEntity.getEquipmentImpl();
   }

   @Override
   public de.marcely.bedwars.api.world.hologram.HologramEquipment getEquipment() {
      return this.getEquipmentImpl();
   }

   @Override
   public void copyFrom(PacketHologramSkin<?> var1) {
      if (var1.getType() == this.getType()) {
         this.delegateEntity.copyFrom(var1);
         super.copyFrom(var1);
      }
   }
}
