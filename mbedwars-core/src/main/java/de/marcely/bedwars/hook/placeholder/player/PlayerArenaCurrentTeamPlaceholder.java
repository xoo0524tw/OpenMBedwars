package de.marcely.bedwars.hook.placeholder.player;

import de.marcely.bedwars.api.arena.Team;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;

public final class PlayerArenaCurrentTeamPlaceholder extends PlayerArenaPlaceholder {
   public PlayerArenaCurrentTeamPlaceholder() {
      super("current-team");
   }

   @Override
   protected String replaceArena(Player var1, Arena var2) {
      return this.replaceRelationalArena(var1, var1, var2);
   }

   @Override
   protected String replaceRelationalArena(Player var1, Player var2, Arena var3) {
      Team var4 = var3.getPlayersHandler().getTeam(var2);
      return var4 != null ? var4.getDisplayName(var1) : "";
   }
}
