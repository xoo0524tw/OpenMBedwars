package de.marcely.bedwars.hook.placeholder.player;

import de.marcely.bedwars.api.arena.ArenaStatus;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.util.StringUtil;

public final class PlayerArenaCountdownPlaceholder extends PlayerArenaPlaceholder {
   public PlayerArenaCountdownPlaceholder() {
      super("countdown");
   }

   @Override
   protected String replaceArena(Player var1, Arena var2) {
      ArenaStatus var3 = var2.getStatus();
      int var4 = 0;
      if (var3 == ArenaStatus.RUNNING || var3 == ArenaStatus.END_LOBBY) {
         var4 = var2.getRemainingTime();
      } else if (var3 == ArenaStatus.LOBBY) {
         if (var2.getExpBar() == null) {
            return "Waiting";
         }

         var4 = (int)var2.getExpBar().getValue();
      }

      return var4 == Integer.MAX_VALUE ? "∞" : StringUtil.formatMinutesSeconds(var4);
   }
}
