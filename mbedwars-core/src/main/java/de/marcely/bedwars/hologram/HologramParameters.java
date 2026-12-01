package de.marcely.bedwars.hologram;

import de.marcely.bedwars.api.world.hologram.skin.HolographicHologramSkin.PlayerSpecificLinesSupplier;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.hologram.packet.PacketHologramParameters;

public final class HologramParameters extends PacketHologramParameters {
   public String[] lines;
   public PlayerSpecificLinesSupplier linesSupplier;
   public boolean small = true;
   public double lineSpacing = ConfigValue.hologram_title_vertical_spacings;

   public HologramParameters lineSpacing(double var1) {
      this.lineSpacing = var1;
      return this;
   }

   public HologramParameters lines(String... var1) {
      this.lines = var1;
      return this;
   }

   public HologramParameters linesSupplier(PlayerSpecificLinesSupplier var1) {
      this.linesSupplier = var1;
      return this;
   }

   public HologramParameters small(boolean var1) {
      this.small = var1;
      return this;
   }
}
