package de.marcely.bedwars.hook.placeholder.player;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.util.StringUtil;

public abstract class PlayerArenaTeamXPlaceholder extends PlayerArenaPlaceholder {
   protected final Team Dh;

   public PlayerArenaTeamXPlaceholder(Team var1, String var2) {
      super("team-" + StringUtil.remove(var1.name().toLowerCase(), '_') + "-" + var2);
      this.Dh = var1;
   }
}
