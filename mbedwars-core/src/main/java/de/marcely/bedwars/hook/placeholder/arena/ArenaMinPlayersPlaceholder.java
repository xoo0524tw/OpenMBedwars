package de.marcely.bedwars.hook.placeholder.arena;

import de.marcely.bedwars.api.remote.RemoteArena;
import org.bukkit.entity.Player;
import de.marcely.bedwars.util.StringUtil;

public final class ArenaMinPlayersPlaceholder extends ArenaPlaceholder {
   public ArenaMinPlayersPlaceholder(RemoteArena var1) {
      super(var1, "minplayers");
   }

   @Override
   protected String resolve(Player var1, RemoteArena var2) {
      return StringUtil.formatNumber(var2.getMinPlayers());
   }
}
