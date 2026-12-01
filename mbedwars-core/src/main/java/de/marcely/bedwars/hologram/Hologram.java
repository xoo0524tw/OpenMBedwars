package de.marcely.bedwars.hologram;

import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import de.marcely.bedwars.api.world.hologram.skin.HolographicHologramSkin;
import de.marcely.bedwars.api.world.hologram.skin.HolographicHologramSkin.InternalType;
import de.marcely.bedwars.api.world.hologram.skin.HolographicHologramSkin.PlayerSpecificLinesSupplier;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.hologram.packet.PacketHologramListener;
import de.marcely.bedwars.hologram.packet.PacketHologramSkin;

public abstract class Hologram extends PacketHologramSkin<HologramParameters> implements HolographicHologramSkin {
   public volatile Collection<String> lines = Collections.emptyList();
   public volatile PlayerSpecificLinesSupplier linesSupplier;
   public final Object linesLock = new Object();

   public Hologram(PacketHologramListener var1, Location var2) {
      super(var1, var2);
   }

   public abstract Location getItemDisplayLocation();

   public abstract void teleportDisplayedItem(Location var1);

   protected abstract void updateLines(@Nullable Collection<String> var1, Collection<Player> var2);

   public HologramSkinType getType() {
      return HologramSkinType.HOLOGRAM;
   }

   public EntityType getEntityType() {
      return EntityType.ARMOR_STAND;
   }

   public void applyParameters(HologramParameters var1) {
      if (var1.linesSupplier != null) {
         this.setPlayerSpecificLinesSupplier(var1.linesSupplier);
      } else {
         this.setLines(var1.lines);
      }
   }

   @Deprecated
   public float getWidth() {
      return 0.0F;
   }

   @Deprecated
   public float getHeight() {
      return 0.0F;
   }

   @Deprecated
   @Override
   public void setCustomName(@Nullable String var1) {
   }

   public void setLines(@Nullable Collection<String> var1) {
      this.updateLines(var1, this.getSeeingPlayers());
   }

   public void setLines(@Nullable String... var1) {
      if (var1 == null) {
         this.updateLines(Collections.emptyList(), this.getSeeingPlayers());
      } else {
         this.updateLines(Arrays.asList(var1), this.getSeeingPlayers());
      }
   }

   public void setPlayerSpecificLinesSupplier(@Nullable PlayerSpecificLinesSupplier var1) {
      synchronized (this.linesLock) {
         this.linesSupplier = var1;
      }
   }

   public boolean hasPlayerSpecificLinesSupplier() {
      return this.linesSupplier != null;
   }

   public void updatePlayerSpecificLines() {
      if (this.hasPlayerSpecificLinesSupplier()) {
         for (Player var2 : this.getSeeingPlayers()) {
            this.linesSupplier.getLines(var2, var2x -> this.runOnHologramThread(() -> {
               synchronized (this.linesLock) {
                  this.updateLines(var2x, Collections.singletonList(var2));
               }
            }));
         }
      }
   }

   public boolean updatePlayerSpecificLines(Player var1) {
      Validate.notNull(var1, "player");
      if (this.hasPlayerSpecificLinesSupplier() && this.getSeeingPlayers().contains(var1)) {
         this.linesSupplier.getLines(var1, var2 -> this.runOnHologramThread(() -> {
            synchronized (this.linesLock) {
               this.updateLines(var2, Collections.singletonList(var1));
            }
         }));
         return true;
      } else {
         return false;
      }
   }

   @Nullable
   public PlayerSpecificLinesSupplier getPlayerSpecificLinesSupplier() {
      return this.linesSupplier;
   }

   @Override
   public List<Player> getSeeingPlayers() {
      return this.listener.getSeeingPlayers();
   }

   public Collection<String> getLines() {
      return Collections.unmodifiableCollection(this.lines);
   }

   @Override
   public void copyFrom(PacketHologramSkin<?> var1) {
      super.copyFrom(var1);
      if (var1.getType() == this.getType()) {
         Hologram var2 = (Hologram)var1;
         this.setLines(var2.lines);
         this.setPlayerSpecificLinesSupplier(var2.linesSupplier);
         this.setDisplayedItem(var2.getDisplayedItem());
      }
   }

   public static Hologram create(PacketHologramListener var0, Location var1) {
      switch (getInternalType()) {
         case DISPLAY:
            return new HologramDisplay(var0, var1);
         case ARMOR_STANDS:
            return new HologramArmorStands(var0, var1);
         default:
            throw new IllegalStateException();
      }
   }

   public static boolean isDisplaySupported() {
      return Version.getInfo().isAtLeast(Version.R3_19);
   }

   public static InternalType getInternalType() {
      return isDisplaySupported() && !ConfigValue.hologram_enforce_armorstand ? InternalType.DISPLAY : InternalType.ARMOR_STANDS;
   }

   @Generated
   public PlayerSpecificLinesSupplier getLinesSupplier() {
      return this.linesSupplier;
   }
}
