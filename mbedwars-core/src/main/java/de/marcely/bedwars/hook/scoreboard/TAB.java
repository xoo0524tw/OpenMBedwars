package de.marcely.bedwars.hook.scoreboard;

import com.grinderwolf.swm.internal.com.mongodb.lang.Nullable;
import me.neznamy.tab.api.TabAPI;
import me.neznamy.tab.api.TabPlayer;
import me.neznamy.tab.api.scoreboard.ScoreboardManager;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.hook.HookTarget;

public final class TAB extends ScoreboardHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.TAB;
   }

   @Override
   public void onEnable(Plugin var1) {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void hideScoreboard(Player var1) {
      ScoreboardManager var2 = getScoreboardManager();
      if (var2 != null) {
         TabPlayer var3 = this.getTabPlayer(var1);
         if (var2.hasScoreboardVisible(var3)) {
            this.markScoreboardEnabled(var1);
            var2.toggleScoreboard(var3, false);
         }
      }
   }

   @Override
   public void restoreScoreboard(Player var1) {
      ScoreboardManager var2 = getScoreboardManager();
      if (var2 != null) {
         TabPlayer var3 = this.getTabPlayer(var1);
         boolean var4 = this.wasScoreboardEnabled(var1);
         if (!var2.hasScoreboardVisible(var3)) {
            if (var4) {
               var2.toggleScoreboard(var3, true);
            }
         }
      }
   }

   private TabPlayer getTabPlayer(Player var1) {
      return TabAPI.getInstance().getPlayer(var1.getUniqueId());
   }

   @Nullable
   private static ScoreboardManager getScoreboardManager() {
      try {
         return TabAPI.getInstance().getScoreboardManager();
      } catch (IllegalStateException var1) {
         return null;
      }
   }
}
