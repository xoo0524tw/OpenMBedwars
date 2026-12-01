package de.marcely.bedwars.hook.placeholder.player;

import de.marcely.bedwars.api.arena.picker.condition.ArenaCondition;
import de.marcely.bedwars.api.exception.ArenaConditionParseException;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.picker.ArenaConditionParser;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.hook.placeholder.Placeholder;
import de.marcely.bedwars.util.StringUtil;

public final class PlayersInModePlaceholder extends Placeholder {
   public ArenaCondition condition;
   public String Di;

   public PlayersInModePlaceholder(String var1, ArenaCondition var2) {
      super("players-in-mode-" + var1);
      this.condition = var2;
   }

   public PlayersInModePlaceholder(String var1, String var2) {
      super("players-in-mode-" + var1);
      this.Di = var2;
   }

   @Override
   public boolean requiresPlayer() {
      return false;
   }

   @Override
   public String resolve(Player var1) {
      if (this.condition == null) {
         try { if (false) throw (ArenaConditionParseException)null;
            this.condition = new ArenaConditionParser().parse(this.Di);
         } catch (ArenaConditionParseException var5) {
            Console.warnConfig("Error parsing arena condition \"" + this.Di + "\" (Config: player-picker-placeholder): " + var5.getMessage(), "Main");
            return "Failed to parse arena picker. See logs";
         }
      }

      int var2 = 0;

      for (RemoteArena var4 : RemoteAPI.get().getArenas()) {
         if (this.condition.check(var4)) {
            var2 += var4.getPlayersCount();
         }
      }

      return StringUtil.formatNumber(var2);
   }
}
