package de.marcely.bedwars.arena.stats.set;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.player.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.arena.stats.PlayerRecord;

public final class PlayTimePlayerStatSet extends BasicPlayerStatSet {
   public String getId() {
      return "bedwars:play_time";
   }

   public String getName(CommandSender var1) {
      return Message.of(Messages.Stat_Default_PlayTime).done(var1);
   }

   public String getDisplayedValue(PlayerStats var1) {
      this.flushActivePlayTime(var1);
      return this.formatValue(this.getValue(var1));
   }

   public String formatValue(Number var1) {
      return StringUtil.formatDuration(var1.longValue());
   }

   public Number getValue(PlayerStats var1) {
      return var1.get("bedwars:play_time");
   }

   public void setValue(PlayerStats var1, Number var2) {
      if (!var1.isGameStats()) {
         Number var3 = var1.set("bedwars:play_time", var2);
         var1.getGameStats().add("bedwars:play_time", var2.longValue() - var3.longValue());
      } else {
         var1.set("bedwars:play_time", var2);
      }
   }

   private void flushActivePlayTime(PlayerStats var1) {
      if (Bukkit.isPrimaryThread()) {
         Player var2 = Bukkit.getPlayer(var1.getPlayerUUID());
         if (var2 != null) {
            PlayerRecord var3 = Service.arenasContainer.getPlayerRecord(var2);
            if (var3 != null && var3.getArena().getStatus() != ArenaStatus.LOBBY) {
               var3.flushPlayTime();
            }
         }
      }
   }
}
