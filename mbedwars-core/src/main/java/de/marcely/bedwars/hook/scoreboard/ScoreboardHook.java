package de.marcely.bedwars.hook.scoreboard;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Marker;
import org.bukkit.entity.Player;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.PluginHook;

public abstract class ScoreboardHook extends PluginHook {
   public abstract void hideScoreboard(Player var1);

   public abstract void restoreScoreboard(Player var1);

   protected void markScoreboardEnabled(Player var1) {
      Service.weakMetadataStore.addMarker(var1, Marker.HOOK_SCOREBOARD_ENABLED);
   }

   protected boolean wasScoreboardEnabled(Player var1) {
      return Service.weakMetadataStore.removeMarker(var1, Marker.HOOK_SCOREBOARD_ENABLED);
   }
}
