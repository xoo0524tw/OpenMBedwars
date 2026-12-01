package de.marcely.bedwars.hook.placeholder.arena;

import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.tools.Helper;
import org.bukkit.entity.Player;

public final class ArenaTeamSizePlaceholder extends ArenaPlaceholder {
   public ArenaTeamSizePlaceholder(RemoteArena var1) {
      super(var1, "teamsize");
   }

   @Override
   protected String resolve(Player var1, RemoteArena var2) {
      return Helper.get().formatNumber(var2.getPlayersPerTeam());
   }
}
