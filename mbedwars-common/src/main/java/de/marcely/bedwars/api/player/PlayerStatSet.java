package de.marcely.bedwars.api.player;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;

public interface PlayerStatSet {
   String getId();

   Plugin getPlugin();

   String getName(@Nullable CommandSender var1);

   String getDisplayedValue(PlayerStats var1);

   default String formatValue(Number var1) {
      return this.formatInt(var1);
   }

   Number getValue(PlayerStats var1);

   default void setValue(PlayerStats var1, Number var2) {
      throw new IllegalStateException("Not implemented exception");
   }

   default void addValue(PlayerStats var1, Number var2) {
      this.setValue(var1, this.getValue(var1).doubleValue() + var2.doubleValue());
   }

   default String formatDouble(Number var1) {
      return String.format("%.2f", Double.isFinite(var1.doubleValue()) ? var1.doubleValue() : 0.0);
   }

   default String formatInt(Number var1) {
      return "" + var1.intValue();
   }
}
