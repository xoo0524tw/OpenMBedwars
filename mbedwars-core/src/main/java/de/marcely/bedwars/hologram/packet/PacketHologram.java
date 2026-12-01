package de.marcely.bedwars.hologram.packet;

import de.marcely.bedwars.hologram.packet.PacketHologramsContainer.ChunkEntry;
import de.marcely.bedwars.api.world.WorldStorage;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import de.marcely.bedwars.api.world.hologram.skin.HolographicHologramSkin;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.List;
import java.util.function.Predicate;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.metadata.MetadataStoreBase;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.api.impl.ImplPersistentStorage;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.core.Service;

public final class PacketHologram implements HologramEntity {
   private PacketHologramSkin<?> skin;
   private PacketHologramController controller;
   private ImplWorldStorage world;
   private int minVisibilityRadius = -1;
   private boolean persistent = false;
   private boolean removed = false;
   private volatile Predicate<Player> perPlayerVisibility;
   private volatile boolean visibilityDirty = false;
   private PacketHologramListener listener;
   private ChunkEntry chunkEntry;
   private final MetadataStoreBase<HologramEntity> metadataStore;
   private final ImplPersistentStorage persistentStorage;

   public PacketHologram(PacketHologramSkin<?> var1, PacketHologramController var2, ImplWorldStorage var3) {
      this.skin = var1;
      this.controller = var2;
      this.world = var3;
      this.metadataStore = new MetadataStoreBase<HologramEntity>() {
         @Override
         protected String disambiguate(HologramEntity var1, String var2x) {
            return var2x;
         }
      };
      this.persistentStorage = new ImplPersistentStorage(() -> this.world.getPersistenceHandler().saveAsync());
   }

   public HologramSkinType getSkinType() {
      return this.skin.getType();
   }

   public Location getLocation() {
      return this.skin.getLocation().clone();
   }

   public Location getSpawnLocation() {
      return this.skin.getInitialLocation().clone();
   }

   public Location getSavingLocation() {
      return this.skin.getSavingLocation().clone();
   }

   public WorldStorage getWorld() {
      return this.world;
   }

   public void teleport(Location var1, boolean var2) {
      if (this.exists()) {
         if (var1.getWorld() != this.getWorld().asBukkit()) {
            throw new UnsupportedOperationException("Can't teleport holograms between worlds");
         }

         Location var3 = this.skin.getLocation();
         if (!var3.equals(var1) || var2 && !this.skin.getSavingLocation().equals(var1)) {
            this.skin.teleport(var1, var2);
            int var4 = var3.getBlockX() >> 4;
            int var5 = var3.getBlockZ() >> 4;
            int var6 = var1.getBlockX() >> 4;
            int var7 = var1.getBlockZ() >> 4;
            if (var4 != var6 || var5 != var7) {
               Service.packetHologramsContainer.updateHologramChunk(this.skin);
               this.world.moveHologramChunk(this, var4, var5, var6, var7);
            }
         }
      }
   }

   public String getDisplayName() {
      return this.skin.getDisplayName();
   }

   public boolean hasDisplayName() {
      return this.skin.getDisplayName() != null;
   }

   public void setDisplayName(String var1) {
      this.skin.setCustomName(var1);
   }

   @Nullable
   public HolographicHologramSkin getDisplayNameHolo() {
      return this.skin.getDisplayNameHoloImpl();
   }

   public Player[] getSeeingPlayers() {
      return this.chunkEntry != null ? this.chunkEntry.seeingPlayers.toArray(new Player[0]) : new Player[0];
   }

   public int getSeeingPlayersAmount() {
      return this.chunkEntry != null ? this.chunkEntry.seeingPlayers.size() : 0;
   }

   public void setControllerType(HologramControllerType var1) {
      if (this.controller != null) {
         this.controller.onRemove();
      }

      this.controller = PacketHologramFactory.createController(var1);
      this.controller.setHologram(this);
   }

   public HologramControllerType getControllerType() {
      return this.controller.getType();
   }

   public boolean exists() {
      return !this.removed;
   }

   public void setPerPlayerVisibility(@Nullable Predicate<Player> var1) {
      if (this.perPlayerVisibility != var1) {
         this.perPlayerVisibility = var1;
         this.visibilityDirty = true;
      }
   }

   public void updatePerPlayerVisibility() {
      this.visibilityDirty = true;
   }

   public void remove() {
      if (this.exists()) {
         Service.packetHologramsContainer.removeHologram(this.skin);
         this.world.removeHologram(this);
         this.removed = true;
         this.controller.onRemove();
      }
   }

   public List<MetadataValue> getMetadata(String var1) {
      return this.metadataStore.getMetadata(this, var1);
   }

   public boolean hasMetadata(String var1) {
      return this.metadataStore.hasMetadata(this, var1);
   }

   public void removeMetadata(String var1, Plugin var2) {
      this.metadataStore.removeMetadata(this, var1, var2);
   }

   public void setMetadata(String var1, MetadataValue var2) {
      this.metadataStore.setMetadata(this, var1, var2);
   }

   @Override
   public de.marcely.bedwars.api.world.hologram.HologramSkin getSkin() {
      return this.getSkinImpl();
   }

   @Generated
   public PacketHologramSkin<?> getSkinImpl() {
      return this.skin;
   }

   @Override
   public de.marcely.bedwars.api.world.hologram.HologramController getController() {
      return this.getControllerImpl();
   }

   @Generated
   public PacketHologramController getControllerImpl() {
      return this.controller;
   }

   @Generated
   public ImplWorldStorage getWorldImpl() {
      return this.world;
   }

   @Generated
   public int getMinVisibilityRadius() {
      return this.minVisibilityRadius;
   }

   @Generated
   public void setMinVisibilityRadius(int var1) {
      this.minVisibilityRadius = var1;
   }

   @Generated
   public boolean isPersistent() {
      return this.persistent;
   }

   @Generated
   public void setPersistent(boolean var1) {
      this.persistent = var1;
   }

   @Generated
   public boolean isRemoved() {
      return this.removed;
   }

   @Generated
   public void setRemoved(boolean var1) {
      this.removed = var1;
   }

   @Generated
   public Predicate<Player> getPerPlayerVisibility() {
      return this.perPlayerVisibility;
   }

   @Generated
   public boolean isVisibilityDirty() {
      return this.visibilityDirty;
   }

   @Generated
   public void setVisibilityDirty(boolean var1) {
      this.visibilityDirty = var1;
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
   public ChunkEntry getChunkEntry() {
      return this.chunkEntry;
   }

   @Generated
   public void setChunkEntry(ChunkEntry var1) {
      this.chunkEntry = var1;
   }

   @Override
   public de.marcely.bedwars.tools.PersistentStorage getPersistentStorage() {
      return this.getPersistentStorageImpl();
   }

   @Generated
   public ImplPersistentStorage getPersistentStorageImpl() {
      return this.persistentStorage;
   }
}
