package de.marcely.bedwars.compat.wrapper.paper;

import lombok.Generated;
import net.kyori.adventure.text.Component;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Team;
import de.marcely.bedwars.message.MiniComponentsUtil;
import de.marcely.bedwars.compat.wrapper.WScoreboard;

public final class WScoreboardPaper implements WScoreboard {
   public void setDisplayName(Objective var1, String var2) {
      var1.displayName(deserialize(var2));
   }

   public void setDisplayName(Team var1, String var2) {
      var1.displayName(deserialize(var2));
   }

   public void setPrefix(Team var1, String var2) {
      var1.prefix(deserialize(var2));
   }

   public void setSuffix(Team var1, String var2) {
      var1.suffix(deserialize(var2));
   }

   private static Component deserialize(String var0) {
      return MiniComponentsUtil.deserialize(var0);
   }

   public static WScoreboard create() {
      return new WScoreboardPaper();
   }

   @Generated
   private WScoreboardPaper() {
   }
}
