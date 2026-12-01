package de.marcely.bedwars.hologram;

import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ThrowingConsumer;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.hologram.entity.ArmorStand;
import de.marcely.bedwars.hologram.entity.ArmorStandParameters;
import de.marcely.bedwars.hologram.packet.PacketHologramListener;
import de.marcely.bedwars.hologram.packet.PacketHologramSkin;

public final class HologramArmorStands extends Hologram {
   private boolean small;
   private double lineSpacing;
   private volatile ArmorStand[] lineStands = new ArmorStand[0];
   private volatile ArmorStand itemStand;
   private ItemStack displayedItem;

   public HologramArmorStands(PacketHologramListener var1, Location var2) {
      super(var1, var2);
   }

   @Override
   public void applyParameters(HologramParameters var1) {
      this.small = var1.small;
      this.lineSpacing = var1.lineSpacing;
      super.applyParameters(var1);
   }

   @Override
   public void setLocationInternal(Location var1, boolean var2) {
      this.location = var1;
      if (var2) {
         this.savingLocation = var1;
      }

      List var3 = this.getSeeingPlayers();

      for (int var4 = 0; var4 < this.lineStands.length; var4++) {
         ArmorStand var5 = this.lineStands[var4];
         var5.teleport(this.getLineLocation(var4), false, var3);
      }

      if (this.itemStand != null) {
         this.itemStand.teleport(this.getItemArmorStandLocation(), false, var3);
      }
   }

   @Override
   public void sendMetadataPacket(Player var1) {
      this.forEachArmorStand(var1x -> var1x.sendMetadataPacket(var1));
   }

   @Override
   public void updateBukkitMetadata() {
      this.forEachArmorStand(PacketHologramSkin::updateBukkitMetadata);
   }

   @Override
   public void broadcastMetadata(Collection<Player> var1) {
      this.forEachArmorStand(var1x -> var1x.broadcastMetadata(var1));
   }

   @Override
   public void sendSpawnPackets(Player var1) {
      if (this.linesSupplier != null) {
         this.linesSupplier.getLines(var1, var2 -> {
            Validate.notNull(var2, "lines");
            synchronized (this.linesLock) {
               this.updateLines(var2, Collections.emptyList());
               this.forEachArmorStand(var1xx -> var1xx.spawnFor(var1));
            }
         });
      } else {
         this.forEachArmorStand(var1x -> var1x.spawnFor(var1));
      }
   }

   @Override
   public void sendDespawnPackets(Player var1) {
      this.forEachArmorStand(var1x -> var1x.despawnFor(var1));
   }

   @Override
   public void sendTeleportPackets(Player var1, boolean var2) {
      this.forEachArmorStand(var2x -> var2x.sendTeleportPackets(var1, var2));
   }

   @Override
   public void refreshSpawnPacket() {
      this.forEachArmorStandThrowing(ArmorStand::refreshSpawnPacket);
   }

   public void setDisplayedItem(@Nullable ItemStack var1) {
      this.displayedItem = var1;
      List<Player> var2 = this.getSeeingPlayers();
      if (var1 == null) {
         if (this.itemStand != null) {
            var2.forEach(this.itemStand::despawnFor);
            this.itemStand = null;
         }
      } else if (this.itemStand == null) {
         ArmorStand var3 = this.itemStand = this.createArmorStand(this.getItemArmorStandLocation(), null);
         var3.getEquipmentImpl().setItem(Slot.HELMET, this.displayedItem, Collections.emptyList());
         var2.forEach(var3::spawnFor);
      } else {
         this.itemStand.getEquipmentImpl().setItem(Slot.HELMET, var1, var2);
      }
   }

   public Object[] getInternalEntities() {
      return this.itemStand == null ? (Object[])this.lineStands.clone() : Util.appendArray(this.lineStands, this.itemStand);
   }

   @Override
   public Location getItemDisplayLocation() {
      return this.itemStand == null ? this.location : this.itemStand.getLocation();
   }

   @Override
   public void teleportDisplayedItem(Location var1) {
      if (this.itemStand != null) {
         var1 = var1.clone();
         this.applyItemOffset(var1);
         this.itemStand.teleport(var1);
      }
   }

   @Override
   protected void updateLines(Collection<String> var1, Collection<Player> var2) {
      List var3;
      if (var1 == null) {
         var3 = Collections.emptyList();
      } else {
         var3 = new ArrayList(var1);
      }

      if (var3.isEmpty()) {
         for (ArmorStand var18 : this.lineStands) {
            var2.forEach(var18::despawnFor);
         }

         this.lines = var3;
         this.lineStands = new ArmorStand[0];
      } else if (this.lineStands.length == var3.size()) {
         for (int var9 = 0; var9 < this.lineStands.length; var9++) {
            ArmorStand var12 = this.lineStands[var9];
            String var15 = (String)var3.get(var3.size() - var9 - 1);
            var12.setCustomName(var15.isEmpty() ? " " : var15);
         }

         this.broadcastMetadata(var2);
      } else {
         for (ArmorStand var7 : this.lineStands) {
            var2.forEach(var7::despawnFor);
         }

         this.lines = new ArrayList<>(var3);
         this.lineStands = new ArmorStand[0];
         ArmorStand[] var8 = new ArmorStand[var3.size()];

         for (int var11 = var3.size() - 1; var11 >= 0; var11--) {
            String var14 = (String)var3.get(var11);
            if (var14.isEmpty()) {
               var14 = " ";
            }

            ArmorStand var17 = this.createArmorStand(this.getLineLocation(var11), var14);
            var8[var3.size() - var11 - 1] = var17;
            var2.forEach(var17::spawnFor);
         }

         this.lineStands = var8;
      }
   }

   private Location getLineLocation(int var1) {
      Location var2 = this.location.clone();
      var1 = Math.max(0, this.lines.size() - var1 - 1);
      this.applyLineOffset(var2, var1, 1.1805);
      return var2;
   }

   private Location getItemArmorStandLocation() {
      Location var1 = this.location.clone();
      this.applyItemOffset(var1);
      return var1;
   }

   private void applyItemOffset(Location var1) {
      this.applyLineOffset(var1, 0, -0.79);
   }

   private void applyLineOffset(Location var1, int var2, double var3) {
      double var5 = this.small ? 0.9875 : 0.0;
      double var7 = var2 * 0.21 * this.lineSpacing - var5 + var3;
      var1.setY(var1.getY() + var7);
   }

   private void forEachArmorStand(Consumer<ArmorStand> var1) {
      for (ArmorStand var5 : this.lineStands) {
         var1.accept(var5);
      }

      if (this.itemStand != null) {
         var1.accept(this.itemStand);
      }
   }

   private void forEachArmorStandThrowing(ThrowingConsumer<ArmorStand> var1) { try {
      for (ArmorStand var5 : this.lineStands) {
         var1.accept(var5);
      }

      if (this.itemStand != null) {
         var1.accept(this.itemStand);
      }
    } catch (Throwable _st) { throw HologramArmorStands._sneakyThrow(_st); } }

   private ArmorStand createArmorStand(Location var1, String var2) {
      ArmorStandParameters var3 = new ArmorStandParameters();
      var3.name = var2;
      var3.invisible = true;
      var3.marker = true;
      ArmorStand var4 = new ArmorStand(this.listener, var1, this);
      var4.applyParameters(var3);
      return var4;
   }

   @Generated
   public ItemStack getDisplayedItem() {
      return this.displayedItem;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
