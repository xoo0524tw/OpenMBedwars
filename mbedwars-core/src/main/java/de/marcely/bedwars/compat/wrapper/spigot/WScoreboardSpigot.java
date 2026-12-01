package de.marcely.bedwars.compat.wrapper.spigot;

import lombok.Generated;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Team;
import de.marcely.bedwars.compat.wrapper.WScoreboard;

public final class WScoreboardSpigot implements WScoreboard {
   public void setDisplayName(Objective var1, String var2) {
      var1.setDisplayName(var2);
   }

   public void setDisplayName(Team var1, String var2) {
      var1.setDisplayName(var2);
   }

   public void setPrefix(Team var1, String var2) {
      var1.setPrefix(var2);
   }

   public void setSuffix(Team var1, String var2) {
      var1.setSuffix(var2);
   }

   public static WScoreboard create() {
      return new WScoreboardSpigot();
   }

   @Generated
   private WScoreboardSpigot() {
   }
}
