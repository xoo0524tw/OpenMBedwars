package de.marcely.bedwars.hologram;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.hologram.packet.PacketHologramListener;

public final class HologramDisplay extends Hologram {
   private static final EntityType TEXT_DISPLAY_TYPE = BukkitUtil.parseEntityType("TEXT_DISPLAY");
   private static final EntityType ITEM_DISPLAY_TYPE = BukkitUtil.parseEntityType("ITEM_DISPLAY");
   public volatile HologramDisplay.DisplayEntity<TextDisplay> textDisplay;
   public volatile HologramDisplay.DisplayEntity<ItemDisplay> itemDisplay;

   public HologramDisplay(PacketHologramListener var1, Location var2) {
      super(var1, var2);
      Validate.isTrue(isDisplaySupported(), "This type of hologram is not supported");
   }

   @Override
   public void applyParameters(HologramParameters var1) {
      try {
         float var2 = 1.2F;
         float var3 = 0.27777776F;
         if (!var1.small) {
            var3 += 1.1850001F;
         }

         var3 += 0.2F;
         this.textDisplay = HologramDisplay.DisplayEntity.spawn(TEXT_DISPLAY_TYPE, this.location, var3);
         this.textDisplay.bukkitEntity.setBillboard(Billboard.CENTER);
         this.textDisplay.bukkitEntity.setTransformation(createScaleTransformation(0.95F));
         this.textDisplay.bukkitEntity.setSeeThrough(true);
         this.nmsEntity = this.textDisplay.nmsEntity;
         this.entityId = this.textDisplay.getId();
         super.applyParameters(var1);
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }

   @Nullable
   public ItemStack getDisplayedItem() {
      return this.itemDisplay == null ? null : this.itemDisplay.bukkitEntity.getItemStack();
   }

   public void setDisplayedItem(@Nullable ItemStack var1) {
      if (!Objects.equals(var1, this.getDisplayedItem())) {
         if (var1 == null) {
            if (this.itemDisplay != null) {
               for (Player var7 : this.getSeeingPlayers()) {
                  this.itemDisplay.sendDestroy(var7);
               }
            }

            this.itemDisplay = null;
         } else {
            if (this.itemDisplay == null) {
               float var2 = this.textDisplay.yOffset - 0.6F;

               try {
                  this.itemDisplay = HologramDisplay.DisplayEntity.spawn(ITEM_DISPLAY_TYPE, this.location, var2);
                  this.itemDisplay.bukkitEntity.setTeleportDuration(5);
                  this.itemDisplay.bukkitEntity.setTransformation(createScaleTransformation(0.65F));
               } catch (Exception var4) {
                  var4.printStackTrace();
               }
            }

            this.itemDisplay.bukkitEntity.setItemStack(var1);
            this.itemDisplay.refreshMetadataPacket();

            for (Player var3 : this.getSeeingPlayers()) {
               this.itemDisplay.sendMetadata(var3);
            }
         }
      }
   }

   public Object[] getInternalEntities() {
      return this.itemDisplay != null ? new Object[]{this.textDisplay.bukkitEntity, this.itemDisplay.bukkitEntity} : new Object[]{this.textDisplay.bukkitEntity};
   }

   @Override
   public Location getItemDisplayLocation() {
      return this.itemDisplay == null ? this.location : this.itemDisplay.getLocation();
   }

   @Override
   public void teleportDisplayedItem(Location var1) {
      if (this.itemDisplay != null) {
         try {
            this.itemDisplay.setLocation(var1, false);
         } catch (Exception var4) {
            var4.printStackTrace();
         }

         for (Player var3 : this.getSeeingPlayers()) {
            this.itemDisplay.sendTeleport(var3);
         }
      }
   }

   @Override
   protected void updateLines(@Nullable Collection<String> var1, Collection<Player> var2) {
      if (var1 == null) {
         var1 = Collections.emptyList();
      }

      this.textDisplay.bukkitEntity.setText(String.join("\n", var1));
      this.textDisplay.refreshMetadataPacket();

      for (Player var4 : this.getSeeingPlayers()) {
         this.textDisplay.sendMetadata(var4);
      }
   }

   @Override
   public void sendSpawnPackets(Player var1) {
      if (this.linesSupplier != null) {
         this.linesSupplier.getLines(var1, var2 -> {
            Validate.notNull(var2, "lines");
            synchronized (this.linesLock) {
               this.updateLines(var2, Collections.emptyList());
               this.textDisplay.sendSpawnAndMetadata(var1);
            }
         });
      } else {
         this.textDisplay.sendSpawnAndMetadata(var1);
      }

      if (this.itemDisplay != null) {
         this.itemDisplay.sendSpawnAndMetadata(var1);
      }
   }

   @Override
   public void sendDespawnPackets(Player var1) {
      this.textDisplay.sendDestroy(var1);
      if (this.itemDisplay != null) {
         this.itemDisplay.sendDestroy(var1);
      }
   }

   @Override
   public void sendTeleportPackets(Player var1, boolean var2) {
      this.textDisplay.sendTeleport(var1);
      if (this.itemDisplay != null) {
         this.itemDisplay.sendTeleport(var1);
      }
   }

   @Override
   public void refreshSpawnPacket() {
   }

   @Override
   public void setLocationInternal(Location var1, boolean var2) {
      Location var3 = var1.clone().subtract(this.location);
      this.location = var1;
      if (var2) {
         this.savingLocation = var1;
      }

      try {
         this.textDisplay.setLocation(this.textDisplay.getLocation().add(var3), true);
         if (this.itemDisplay != null) {
            this.itemDisplay.setLocation(this.itemDisplay.getLocation().add(var3), true);
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   private static Transformation createScaleTransformation(float var0) {
      Vector3f var1 = new Vector3f();
      Vector3f var2 = new Vector3f(var0, var0, var0);
      AxisAngle4f var3 = new AxisAngle4f();
      return new Transformation(var1, var3, var2, var3);
   }

   public static final class DisplayEntity<Type extends Entity> {
      public final float yOffset;
      public final Object nmsEntity;
      public final Type bukkitEntity;
      public final Object destroyPacket;
      public Object spawnPacket;
      public Object metadataPacket;

      public int getId() {
         return this.bukkitEntity.getEntityId();
      }

      public void setLocation(Location var1, boolean var2) {
         var1 = var1.clone();
         var1.add(0.0, this.yOffset, 0.0);
         if (var2) {
            Location var3 = this.bukkitEntity.getLocation();
            var1.setYaw(var3.getYaw());
            var1.setPitch(var3.getPitch());
         }

         Version.getEntityHandler().setPosition(this.nmsEntity, var1);
         this.refreshSpawnPacket();
      }

      public Location getLocation() {
         Location var1 = this.bukkitEntity.getLocation();
         var1.setY(var1.getY() - this.yOffset);
         return var1;
      }

      public void refreshSpawnPacket() {
         this.spawnPacket = Version.getEntityHandler().createSpawnPacket(this.nmsEntity);
      }

      public void refreshMetadataPacket() {
         this.metadataPacket = Version.getEntityHandler().createMetadataPacket(this.nmsEntity, this.getId());
      }

      public void sendSpawnAndMetadata(Player var1) {
         Version.getHandler().sendPacket(var1, this.spawnPacket);
         Version.getHandler().sendPacket(var1, this.metadataPacket);
      }

      public void sendMetadata(Player var1) {
         Version.getHandler().sendPacket(var1, this.metadataPacket);
      }

      public void sendDestroy(Player var1) {
         Version.getHandler().sendPacket(var1, this.destroyPacket);
      }

      public void sendTeleport(Player var1) {
         Version.getHandler().sendPacket(var1, Version.getEntityHandler().createTeleportPacket(this.nmsEntity));
      }

      public static <Type extends Entity> HologramDisplay.DisplayEntity<Type> spawn(EntityType var0, Location var1, float var2) {
         Object var3 = Version.getEntityHandler().createEntity(var0, var1.getWorld());
         Entity var4 = Version.getEntityHandler().getBukkitEntity(var3);
         Object var5 = Version.getEntityHandler().createDestroyPacket(var4.getEntityId());
         HologramDisplay.DisplayEntity var6 = new HologramDisplay.DisplayEntity<>(var2, var3, var4, var5);
         var6.setLocation(var1, true);
         var6.refreshMetadataPacket();
         return var6;
      }

      @Generated
      public DisplayEntity(float var1, Object var2, Type var3, Object var4) {
         this.yOffset = var1;
         this.nmsEntity = var2;
         this.bukkitEntity = (Type)var3;
         this.destroyPacket = var4;
      }
   }
}
