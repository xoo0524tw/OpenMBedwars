package de.marcely.bedwars.hook.placeholder.player;

import de.marcely.bedwars.api.arena.Team;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;

public final class PlayerArenaCurrentTeamInitialsPlaceholder extends PlayerArenaPlaceholder {
   public PlayerArenaCurrentTeamInitialsPlaceholder() {
      super("current-team-initials");
   }

   @Override
   protected String replaceArena(Player var1, Arena var2) {
      Team var3 = var2.getPlayersHandler().getTeam(var1);
      return var3 != null ? var3.getInitials() : "";
   }
}
