package de.marcely.bedwars.hook.placeholder.player;

import de.marcely.bedwars.api.arena.Team;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;

public final class PlayerArenaCurrentTeamColorPlaceholder extends PlayerArenaPlaceholder {
   public PlayerArenaCurrentTeamColorPlaceholder() {
      super("current-team-color");
   }

   @Override
   protected String replaceArena(Player var1, Arena var2) {
      Team var3 = var2.getPlayersHandler().getTeam(var1);
      return var3 != null ? "" + var3.getBungeeChatColor() : ConfigValue.placeholderapi_no_team_color;
   }
}
