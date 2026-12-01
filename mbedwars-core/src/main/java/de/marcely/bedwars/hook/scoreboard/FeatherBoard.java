package de.marcely.bedwars.hook.scoreboard;

import be.maximvdw.featherboard.api.FeatherBoardAPI;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.hook.HookTarget;

public final class FeatherBoard extends ScoreboardHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.FeatherBoard;
   }

   @Override
   public void onEnable(Plugin var1) {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void hideScoreboard(Player var1) {
      if (FeatherBoardAPI.isToggled(var1)) {
         this.markScoreboardEnabled(var1);
         FeatherBoardAPI.toggle(var1, false);
      }
   }

   @Override
   public void restoreScoreboard(Player var1) {
      boolean var2 = this.wasScoreboardEnabled(var1);
      if (!FeatherBoardAPI.isToggled(var1)) {
         if (var2) {
            FeatherBoardAPI.toggle(var1, true);
         }
      }
   }
}
