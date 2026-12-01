package de.marcely.bedwars.compat.wrapper;

import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Team;

public interface WScoreboard {
   void setDisplayName(Objective var1, String var2);

   void setDisplayName(Team var1, String var2);

   void setPrefix(Team var1, String var2);

   void setSuffix(Team var1, String var2);
}
