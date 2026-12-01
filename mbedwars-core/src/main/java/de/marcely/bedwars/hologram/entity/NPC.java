package de.marcely.bedwars.hologram.entity;

import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import de.marcely.bedwars.api.world.hologram.skin.NPCHologramSkin;
import de.marcely.bedwars.api.world.hologram.skin.NPCHologramSkin.InternalType;
import de.marcely.bedwars.api.world.hologram.skin.NPCHologramSkin.PlayerSpecificSkinSupplier;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Skin;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.VarSound;
import java.util.concurrent.atomic.AtomicBoolean;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.team.Damageable;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.packet.PacketHologramListener;
import de.marcely.bedwars.hologram.packet.PacketHologramSkin;

public abstract class NPC extends PacketHologramSkin<NPCParameters> implements NPCHologramSkin, Damageable, EquipmentHolder {
   public volatile Skin skin;
   public volatile PlayerSpecificSkinSupplier skinSupplier;

   public NPC(PacketHologramListener var1, Location var2) {
      super(var1, var2);
   }

   protected abstract void sendNpcSpawnPackets(Player var1);

   protected abstract void applySkin(@Nullable Skin var1);

   public HologramSkinType getType() {
      return HologramSkinType.NPC;
   }

   public EntityType getEntityType() {
      return EntityType.PLAYER;
   }

   @Nullable
   public VarSound getDamageSound() {
      return Sounds.ENTITY_PLAYER_HURT;
   }

   @Nullable
   public VarSound getDeathSound() {
      return Sounds.ENTITY_PLAYER_DEATH;
   }

   public boolean hasSkin() {
      return this.skin != null;
   }

   public Skin getSkin() {
      return this.skin;
   }

   public void resetSkin() {
      this.setSkin(null);
   }

   public void setSkin(String var1, String var2) {
      Validate.isTrue(
         var1 == null && var2 == null || var1 != null && var2 != null, "Both parameters (texture & signature) must both be either non-null or null"
      );
      if (var1 == null) {
         this.setSkin(null);
      } else {
         this.setSkin(Skin.of(var1, var2));
      }
   }

   public String getSkinTexture() {
      return this.skin != null ? this.skin.getTexture() : null;
   }

   public String getSkinSignature() {
      return this.skin != null ? this.skin.getSignature() : null;
   }

   public void setPlayerSpecificSkinSupplier(@Nullable PlayerSpecificSkinSupplier var1) {
      if (this.skinSupplier != var1) {
         this.skinSupplier = var1;
      }
   }

   public PlayerSpecificSkinSupplier getPlayerSpecificSkinSupplier() {
      return this.skinSupplier;
   }

   public boolean hasPlayerSpecificSkinSupplier() {
      return this.skinSupplier != null;
   }

   public void updatePlayerSpecificSkins() {
      if (this.skinSupplier != null) {
         this.runOnHologramThread(() -> {
            for (Player var2 : this.getSeeingPlayers()) {
               this.sendDespawnPackets(var2);
               this.sendSpawnPackets(var2);
            }
         });
      }
   }

   public boolean updatePlayerSpecificSkin(Player var1) {
      if (this.skinSupplier != null && this.getSeeingPlayers().contains(var1)) {
         this.runOnHologramThread(() -> {
            this.sendDespawnPackets(var1);
            this.sendSpawnPackets(var1);
         });
         return true;
      } else {
         return false;
      }
   }

   public void setSelfSkinSupplier() {
      this.setPlayerSpecificSkinSupplier((var0, var1) -> Service.skinFetcher.fetchAsync(Either.right(var0), var1));
   }

   @Override
   public final void sendSpawnPackets(Player var1) {
      PlayerSpecificSkinSupplier var2 = this.skinSupplier;
      if (var2 != null) {
         AtomicBoolean var3 = new AtomicBoolean(false);
         var2.getSkin(var1, var3x -> {
            if (!var3.getAndSet(true)) {
               this.runOnHologramThread(() -> {
                  if (this.getSeeingPlayers().contains(var1)) {
                     this.applySkin((Skin)var3x.orElse(null));
                     this.sendNpcSpawnPackets(var1);
                  }
               });
            }
         });
      } else {
         this.sendNpcSpawnPackets(var1);
      }
   }

   @Override
   public void copyFrom(PacketHologramSkin<?> var1) {
      super.copyFrom(var1);
      if (var1.getType() == this.getType()) {
         NPC var2 = (NPC)var1;
         this.setSneaking(var2.isSneaking());
         this.applySkin(var2.skin);
         this.skinSupplier = var2.skinSupplier;
         if (this.skinSupplier != null) {
            this.updatePlayerSpecificSkins();
         }
      }
   }

   public static NPC create(PacketHologramListener var0, Location var1) {
      switch (getInternalType()) {
         case MANNEQUIN:
            return new NPCMannequin(var0, var1);
         case PLAYER:
            return new NPCPlayer(var0, var1);
         default:
            throw new IllegalStateException();
      }
   }

   public static boolean isMannequinSupported() {
      return Version.getInfo().isAtLeast(Version.R6_21);
   }

   public static InternalType getInternalType() {
      return isMannequinSupported() ? InternalType.MANNEQUIN : InternalType.PLAYER;
   }
}
