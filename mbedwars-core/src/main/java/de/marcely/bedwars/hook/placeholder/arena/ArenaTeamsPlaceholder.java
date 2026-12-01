package de.marcely.bedwars.hook.placeholder.arena;

import de.marcely.bedwars.api.remote.RemoteArena;
import org.bukkit.entity.Player;
import de.marcely.bedwars.util.StringUtil;

public final class ArenaTeamsPlaceholder extends ArenaPlaceholder {
   public ArenaTeamsPlaceholder(RemoteArena var1) {
      super(var1, "teams");
   }

   @Override
   protected String resolve(Player var1, RemoteArena var2) {
      return StringUtil.formatNumber(var2.getEnabledTeams().size());
   }
}
