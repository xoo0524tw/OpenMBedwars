package de.marcely.bedwars.arena.stats.set;

import de.marcely.bedwars.api.player.PlayerStats;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class WLPlayerStatSet extends BasicPlayerStatSet {
   public String getId() {
      return "bedwars:wl";
   }

   public String getName(CommandSender var1) {
      return Message.of(Messages.Stat_Default_WL).done(var1);
   }

   public String getDisplayedValue(PlayerStats var1) {
      return this.formatValue(this.getValue(var1));
   }

   public String formatValue(Number var1) {
      return this.formatDouble(var1.doubleValue());
   }

   public Number getValue(PlayerStats var1) {
      double var2 = var1.get("bedwars:wins").doubleValue();
      double var4 = var1.get("bedwars:loses").doubleValue();
      return var4 == 0.0 ? var2 : var2 / var4;
   }
}
