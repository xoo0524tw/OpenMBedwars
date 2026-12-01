package de.marcely.bedwars.hologram.packet;

import de.marcely.bedwars.api.world.hologram.HologramEquipment;
import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import lombok.Generated;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.Version;

public final class PacketHologramEquipment implements HologramEquipment {
   private final PacketHologramSkin<?> skin;
   private final Map<Slot, ItemStack> items = new EnumMap<>(Slot.class);
   private final AtomicReference<Object[]> cachedPackets = new AtomicReference<>();

   public PacketHologramEquipment(PacketHologramSkin<?> var1) {
      this.skin = var1;
   }

   public void setItem(Slot var1, @Nullable ItemStack var2) {
      this.setItem(var1, var2, this.skin.getSeeingPlayers());
   }

   public void setItem(Slot var1, @Nullable ItemStack var2, Collection<Player> var3) {
      if (var2 != null && var2.getType() == Material.AIR) {
         var2 = null;
      }

      synchronized (this.items) {
         if (var2 == null) {
            if (this.items.remove(var1) == null) {
               return;
            }
         } else if (var2.equals(this.items.put(var1, var2))) {
            return;
         }
      }

      if (var1.isSupported()) {
         synchronized (this.cachedPackets) {
            this.cachedPackets.set(null);
         }

         if (!var3.isEmpty()) {
            Object[] var14 = Version.getHandler().createEquipmentPackets(this.skin.getEntityId(), Collections.singletonMap(var1, var2 != null ? var2 : new ItemStack(Material.AIR)));

            for (Object var8 : var14) {
               for (Player var10 : var3) {
                  Version.getHandler().sendPacket(var10, var8);
               }
            }
         }
      }
   }

   @Nullable
   public ItemStack getItem(Slot var1) {
      synchronized (this.items) {
         return this.items.get(var1);
      }
   }

   private void ensurePacketsBuilt() {
      if (this.cachedPackets.get() == null) {
         synchronized (this.items) {
            if (this.items.isEmpty()) {
               this.cachedPackets.set(new Object[0]);
            } else {
               this.cachedPackets.set(Version.getHandler().createEquipmentPackets(this.skin.getEntityId(), this.items));
            }
         }
      }
   }

   public void sendEquipmentPackets(Player var1) {
      synchronized (this.cachedPackets) {
         this.ensurePacketsBuilt();

         for (Object var6 : this.cachedPackets.get()) {
            Version.getHandler().sendPacket(var1, var6);
         }
      }
   }

   public void copyFrom(PacketHologramEquipment var1) {
      if (this != var1) {
         synchronized (this.items) {
            synchronized (var1.items) {
               this.items.clear();
               this.items.putAll(var1.items);
            }
         }

         synchronized (this.cachedPackets) {
            this.cachedPackets.set(null);
         }
      }
   }

   @Generated
   public PacketHologramSkin<?> getSkinImpl() {
      return this.skin;
   }

   @Override
   public de.marcely.bedwars.api.world.hologram.HologramSkin getSkin() {
      return this.getSkinImpl();
   }
}
