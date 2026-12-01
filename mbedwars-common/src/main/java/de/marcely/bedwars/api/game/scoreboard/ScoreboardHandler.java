package de.marcely.bedwars.api.game.scoreboard;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.player.PlayerStats;
import de.marcely.bedwars.tools.Validate;
import java.util.Collection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public abstract class ScoreboardHandler {
   public abstract Plugin getPlugin();

   protected abstract boolean display0(Player var1, Arena var2, ScoreboardType var3);

   protected abstract boolean hide0(Player var1);

   protected abstract void update0(ScoreboardUpdateCause var1, Arena var2, Object var3);

   public abstract boolean isActive(Player var1);

   public abstract Collection<Player> getActivePlayers();

   public void hideAll(Arena var1) {
      var1.getPlayers().forEach(this::hide);
      var1.getSpectators().forEach(this::hide);
   }

   public void hideAll() {
      this.getActivePlayers().forEach(this::hide);
   }

   public final boolean display(Player var1, Arena var2, ScoreboardType var3) {
      Validate.notNull(var1, "player");
      Validate.notNull(var2, "arena");
      Validate.notNull(var3, "type");

      try {
         return this.display0(var1, var2, var3);
      } catch (Throwable var5) {
         var5.printStackTrace();
         return false;
      }
   }

   public final boolean hide(Player var1) {
      Validate.notNull(var1, "player");

      try {
         return this.hide0(var1);
      } catch (Throwable var3) {
         var3.printStackTrace();
         return false;
      }
   }

   public final void update(ScoreboardUpdateCause var1, Arena var2, Object var3) {
      Validate.notNull(var1, "cause");
      Validate.notNull(var2, "arena");
      switch (var1) {
         case COMPLETE_REFRESH:
         case TICK:
         case PAPI_PLACEHOLDERS:
            Validate.isTrue(var3 == null, "data must be null");
            break;
         case PLAYER_ADD:
         case PLAYER_REMOVE:
         case PLAYER_TEAM_CHANGE:
            Validate.isTrue(var3 != null && var3 instanceof Player, "data must be of type Player");
            break;
         case PLAYER_STATS_UPDATE:
            Validate.isTrue(var3 != null && var3 instanceof PlayerStats, "data must be of type PlayerStats");
            Validate.isTrue(!((PlayerStats)var3).isGameStats(), "data may not be the game stats");
            break;
         case BED_DESTROY:
         case BED_REVIVE:
            Validate.isTrue(var3 != null && var3 instanceof Team, "data must be of type Team");
      }

      try {
         this.update0(var1, var2, var3);
      } catch (Throwable var5) {
         var5.printStackTrace();
      }
   }

   public final boolean isDefault() {
      return BedwarsAPI.getGameAPI().getDefaultScoreboardHandler() == this;
   }
}
