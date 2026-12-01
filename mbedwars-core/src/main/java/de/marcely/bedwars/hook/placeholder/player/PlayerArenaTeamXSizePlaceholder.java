package de.marcely.bedwars.hook.placeholder.player;

import de.marcely.bedwars.api.arena.Team;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.util.StringUtil;

public final class PlayerArenaTeamXSizePlaceholder extends PlayerArenaTeamXPlaceholder {
   public PlayerArenaTeamXSizePlaceholder(Team var1) {
      super(var1, "size");
   }

   @Override
   protected String replaceArena(Player var1, Arena var2) {
      return StringUtil.formatNumber(var2.getPlayersHandler().getPlayersInTeam(this.Dh).size());
   }
}
