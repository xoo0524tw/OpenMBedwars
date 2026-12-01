package de.marcely.bedwars.arena.stats.set;

import de.marcely.bedwars.api.player.PlayerStats;
import lombok.Generated;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class BasicIntPlayerStatSet extends BasicPlayerStatSet {
   private final String id;
   private final Messages nameMessage;

   public BasicIntPlayerStatSet(String var1, Messages var2) {
      this.id = var1;
      this.nameMessage = var2;
   }

   public String getName(CommandSender var1) {
      return Message.of(this.nameMessage).done(var1);
   }

   public String getDisplayedValue(PlayerStats var1) {
      return this.formatValue(var1.get(this.id).intValue());
   }

   public Number getValue(PlayerStats var1) {
      return var1.get(this.id);
   }

   public void setValue(PlayerStats var1, Number var2) {
      if (!var1.isGameStats()) {
         Number var3 = var1.set(this.id, var2);
         var1.getGameStats().add(this.id, var2.intValue() - var3.intValue());
      } else {
         var1.set(this.id, var2);
      }
   }

   @Generated
   public String getId() {
      return this.id;
   }
}
