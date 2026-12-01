package de.marcely.bedwars.hologram.packet;

import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.api.world.hologram.HologramSkin;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.List;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.hologram.Hologram;
import de.marcely.bedwars.hologram.HologramParameters;

public abstract class PacketHologramSkin<T extends PacketHologramParameters> implements HologramSkin {
   private PacketHologram hologram;
   protected PacketHologramListener listener;
   protected Location location;
   protected Location initialLocation;
   protected Location savingLocation;
   protected int entityId;
   protected Object nmsEntity;
   private String displayName;
   private Hologram nameTagHologram;

   public PacketHologramSkin(PacketHologramListener var1, Location var2) {
      this.listener = var1;
      this.location = var2;
      this.initialLocation = var2.clone();
      this.savingLocation = var2.clone();
   }

   public abstract void applyParameters(T var1);

   protected abstract void sendSpawnPackets(Player var1);

   protected abstract void sendDespawnPackets(Player var1);

   public abstract void sendTeleportPackets(Player var1, boolean var2);

   protected abstract void refreshSpawnPacket();

   public World getWorld() {
      return this.location.getWorld();
   }

   public Object getNMSEntity() {
      return this.nmsEntity;
   }

   public Entity getBukkitEntity() {
      try {
         return Version.getEntityHandler().getBukkitEntity(this.nmsEntity);
      } catch (Exception var2) {
         var2.printStackTrace();
         return null;
      }
   }

   public void spawnFor(Player var1) {
      this.sendSpawnPackets(var1);
      if (this.nameTagHologram != null) {
         this.nameTagHologram.spawnFor(var1);
      }
   }

   public void despawnFor(Player var1) {
      this.sendDespawnPackets(var1);
      if (this.nameTagHologram != null) {
         this.nameTagHologram.despawnFor(var1);
      }
   }

   public List<Player> getSeeingPlayers() {
      return this.listener.getSeeingPlayers();
   }

   public void teleport(Location var1) {
      this.teleport(var1, true);
   }

   public void teleport(Location var1, boolean var2) {
      this.teleport(var1, var2, this.getSeeingPlayers());
   }

   public void teleport(Location var1, boolean var2, Collection<Player> var3) {
      boolean var4 = var1.getX() != this.location.getX() || var1.getY() != this.location.getY() || var1.getZ() != this.location.getZ();
      boolean var5 = !var4 && var1.getPitch() == this.location.getPitch();
      if (!var5 || var1.getYaw() != this.location.getYaw()) {
         try {
            this.setLocationInternal(var1, var2);
            this.refreshSpawnPacket();

            for (Player var7 : var3) {
               this.sendTeleportPackets(var7, var5);
            }

            if (this.nameTagHologram != null && var4) {
               this.nameTagHologram.teleport(this.getNameTagLocation());
            }
         } catch (Exception var8) {
            var8.printStackTrace();
         }
      }
   }

   public void setLocationInternal(Location var1, boolean var2) {
      this.location = var1;
      if (var2) {
         this.savingLocation = var1;
      }

      Version.getEntityHandler().setPosition(this.nmsEntity, var1);
   }

   public void setCustomName(@Nullable String var1) {
      if ((this.displayName != null || var1 != null) && (this.displayName == null || !this.displayName.equals(var1))) {
         this.displayName = var1;
         if (var1 == null) {
            this.getSeeingPlayers().forEach(this.nameTagHologram::despawnFor);
            this.nameTagHologram = null;
         } else {
            String[] var2 = StringUtil.splitNewlines(var1);
            if (this.nameTagHologram == null) {
               HologramParameters var3 = new HologramParameters();
               var3.lines(var2);
               this.nameTagHologram = Hologram.create(this.listener, this.getNameTagLocation());
               this.nameTagHologram.applyParameters(var3);
            } else {
               this.nameTagHologram.setLines(var2);
            }
         }
      }
   }

   private Location getNameTagLocation() {
      float var1;
      switch (this.getEntityType()) {
         case VILLAGER:
            var1 = 1.8F;
            break;
         case WITCH:
            var1 = this.getHeight() + 0.3F;
            break;
         case CREEPER:
         case ENDERMAN:
         case SKELETON:
            var1 = this.getHeight() - 0.2F;
            break;
         default:
            var1 = this.getHeight();
      }

      return this.location.clone().add(0.0, var1 - 0.18F, 0.0);
   }

   protected void setBukkitCustomName(@Nullable String var1) {
      Entity var2 = this.getBukkitEntity();
      if (var1 == null) {
         var2.setCustomNameVisible(false);
      } else {
         if (var1.isEmpty()) {
            var1 = " ";
         }

         var2.setCustomName(var1);
         var2.setCustomNameVisible(true);
      }
   }

   public void sendMetadataPacket(Player var1) {
      Version.getHandler().sendPacket(var1, this.createMetadataPacket());
   }

   public Object createMetadataPacket() {
      return Version.getEntityHandler().createMetadataPacket(this.nmsEntity, this.entityId);
   }

   public void updateBukkitMetadata() {
      this.broadcastMetadata(this.getSeeingPlayers());
   }

   public void broadcastMetadata(Collection<Player> var1) {
      try {
         Object var2 = this.createMetadataPacket();
         if (Version.getInfo().getMajorVersion() < 15) {
            this.refreshSpawnPacket();
         }

         for (Player var4 : var1) {
            Version.getHandler().sendPacket(var4, var2);
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   public void runOnHologramThread(Runnable var1) {
      this.listener.runOnThread(var1);
   }

   protected static Object createDestroyPacket(int var0) {
      return Version.getEntityHandler().createDestroyPacket(var0);
   }

   public void copyFrom(PacketHologramSkin<?> var1) {
      if (var1.displayName != null) {
         this.setCustomName(var1.displayName);
      }
   }

   @Generated
   public PacketHologram getHologramImpl() {
      return this.hologram;
   }

   @Override
   public HologramEntity getHologram() {
      return this.getHologramImpl();
   }

   @Generated
   public void setHologram(PacketHologram var1) {
      this.hologram = var1;
   }

   @Generated
   public PacketHologramListener getListener() {
      return this.listener;
   }

   @Generated
   public void setListener(PacketHologramListener var1) {
      this.listener = var1;
   }

   @Generated
   public Location getLocation() {
      return this.location;
   }

   @Generated
   public Location getInitialLocation() {
      return this.initialLocation;
   }

   @Generated
   public Location getSavingLocation() {
      return this.savingLocation;
   }

   @Generated
   public int getEntityId() {
      return this.entityId;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }

   @Generated
   public Hologram getDisplayNameHoloImpl() {
      return this.nameTagHologram;
   }
}
