package de.marcely.bedwars.hook.placeholder.player;

import de.marcely.bedwars.api.arena.Team;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class PlayerArenaTeamXStatusPlaceholder extends PlayerArenaTeamXPlaceholder {
   public PlayerArenaTeamXStatusPlaceholder(Team var1) {
      super(var1, "status");
   }

   @Override
   protected String replaceArena(Player var1, Arena var2) {
      return this.replaceRelationalArena(var1, var1, var2);
   }

   @Override
   protected String replaceRelationalArena(Player var1, Player var2, Arena var3) {
      boolean var4 = var3.getTeamsHandler().getDestroyedBedTeams().contains(this.Dh) || !var3.getTeamsHandler().getEnabledTeams().contains(this.Dh);
      Messages var5 = var4 ? Messages.Scoreboard_BedState_Destroyed : Messages.Scoreboard_BedState_Alive;
      return Message.of(var5).done(var1);
   }
}
