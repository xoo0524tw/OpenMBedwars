package de.marcely.bedwars.hook.placeholder.player;

import de.marcely.bedwars.api.arena.ArenaStatus;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.util.StringUtil;

public final class PlayerArenaRunningTimePlaceholder extends PlayerArenaPlaceholder {
   public PlayerArenaRunningTimePlaceholder() {
      super("running-time");
   }

   @Override
   protected String replaceArena(Player var1, Arena var2) {
      ArenaStatus var3 = var2.getStatus();
      int var4 = 0;
      if (var3 == ArenaStatus.RUNNING || var3 == ArenaStatus.END_LOBBY) {
         var4 = (int)var2.getApiArena().getRunningTime().getSeconds();
      }

      return StringUtil.formatMinutesSeconds(var4);
   }
}
