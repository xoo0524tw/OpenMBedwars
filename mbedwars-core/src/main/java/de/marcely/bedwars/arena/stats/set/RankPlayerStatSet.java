package de.marcely.bedwars.arena.stats.set;

import de.marcely.bedwars.api.player.PlayerStats;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class RankPlayerStatSet extends BasicPlayerStatSet {
   public String getId() {
      return "bedwars:rank";
   }

   public String getName(CommandSender var1) {
      return Message.of(Messages.Stat_Default_Rank).done(var1);
   }

   public String getDisplayedValue(PlayerStats var1) {
      return this.formatValue(var1.get("bedwars:cache_rank"));
   }

   public String formatValue(Number var1) {
      return StringUtil.formatNumber(var1.intValue());
   }

   public Number getValue(PlayerStats var1) {
      return var1.get("bedwars:cache_rank");
   }

   public void setValue(PlayerStats var1, Number var2) {
      var1.set("bedwars:cache_rank", var2);
   }
}
