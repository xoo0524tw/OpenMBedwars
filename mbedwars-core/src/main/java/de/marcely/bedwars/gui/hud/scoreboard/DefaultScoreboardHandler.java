package de.marcely.bedwars.gui.hud.scoreboard;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardHandler;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardType;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardUpdateCause;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import org.apache.commons.lang.mutable.MutableBoolean;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scoreboard.Objective;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.config.scoreboard.ScoreboardConfigs;
import de.marcely.bedwars.config.scoreboard.ScoreboardLayout;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.core.threading.RefreshTask;
import de.marcely.bedwars.gui.arenas.RenderVariant;

public final class DefaultScoreboardHandler extends ScoreboardHandler {
   private final Map<Player, PlayerScoreboardData> playerData = new IdentityHashMap<>();
   private final Map<Arena, DefaultScoreboardHandler.ArenaScoreboardState> arenaStates = new IdentityHashMap<>();

   @Override
   public Plugin getPlugin() {
      return MBedwars.instance;
   }

   @Override
   public boolean display0(Player var1, Arena var2, ScoreboardType var3) {
      ScoreboardLayout var4 = ScoreboardConfigs.getLayout(var2, var3);
      if (var4 == null) {
         this.hide(var1);
         return false;
      }

      de.marcely.bedwars.arena.Arena var5 = (de.marcely.bedwars.arena.Arena)var2.getNative();
      PlayerRecord var6 = var5.getPlayersHandler().getRecord(var1);
      Supplier var7;
      if (var6 != null) {
         var7 = var6::getTeam;
      } else {
         var7 = () -> null;
      }

      MutableBoolean var8 = new MutableBoolean(false);
      PlayerScoreboardData var9 = this.playerData.compute(var1, (var8x, var9x) -> {
         if (var9x != null && var9x.getType() == var3 && var9x.getArena().getApiArena() == var2) {
            var8.setValue(true);
            return (PlayerScoreboardData)var9x;
         }

         if (var9x != null) {
            this.removePlayerData(var9x);
         }

         return new PlayerScoreboardData(var1, var7, var5, var3, var4, RenderVariant.ofPlayer(var1));
      });
      if (var8.booleanValue()) {
         return true;
      }

      this.playerData.put(var1, var9);
      this.arenaStates.compute(var2, (var1x, var2x) -> {
         if (var2x == null) {
            var2x = new DefaultScoreboardHandler.ArenaScoreboardState();
         }

         var2x.players.add(var9);
         return (DefaultScoreboardHandler.ArenaScoreboardState)var2x;
      });
      Service.playerStatsStorage.getOrLoad(var1, var2x -> {
         if (this.playerData.containsValue(var9)) {
            var9.setStats(var2x);
         }
      });
      Service.synchronizer.runOnMainThread(() -> {
         if (var9 == this.playerData.get(var1)) {
            ScoreboardRenderer var4x = ScoreboardRenderer.create(Bukkit.getScoreboardManager().getNewScoreboard(), var9, var3.name());
            var9.setRenderer(var4x);
         }
      });
      return true;
   }

   @Override
   public boolean hide0(Player var1) {
      PlayerScoreboardData var2 = this.playerData.remove(var1);
      if (var2 == null) {
         return false;
      }

      this.removePlayerData(var2);
      if (this.hasPluginScoreboard(var1)) {
         var1.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
      }

      return true;
   }

   @Override
   public void update0(ScoreboardUpdateCause var1, Arena var2, Object var3) {
      DefaultScoreboardHandler.ArenaScoreboardState var4 = this.arenaStates.get(var2);
      if (var4 != null) {
         switch (var1) {
            case COMPLETE_REFRESH:
            case PLAYER_ADD:
            case PLAYER_REMOVE:
            case PLAYER_STATS_UPDATE:
            case PLAYER_TEAM_CHANGE:
            case BED_DESTROY:
            case BED_REVIVE:
               var4.scheduleRefresh(RefreshTask.ALL_PLACEHOLDERS);
               break;
            case TICK:
               RefreshTask var5 = var4.pendingRefresh;
               var4.resetRefreshTask();
               var4.players.forEach(var1x -> {
                  if (var1x.isReady()) {
                     ScoreboardRenderer var2x = var1x.getRenderer();
                     var2x.refresh(var5);
                  }
               });
         }
      }
   }

   @Override
   public boolean isActive(Player var1) {
      return this.playerData.containsKey(var1);
   }

   @Override
   public Collection<Player> getActivePlayers() {
      return Collections.unmodifiableCollection(this.playerData.keySet());
   }

   private void removePlayerData(PlayerScoreboardData var1) {
      this.arenaStates.computeIfPresent(var1.getArena().getApiArena(), (var1x, var2) -> {
         var2.players.remove(var1);
         return (DefaultScoreboardHandler.ArenaScoreboardState)(var2.players.isEmpty() ? null : var2);
      });
   }

   private boolean hasPluginScoreboard(Player var1) {
      if (var1.getScoreboard() == null) {
         return false;
      }

      for (Objective var3 : var1.getScoreboard().getObjectives()) {
         if (ScoreboardType.getByName(var3.getName()) != null) {
            return true;
         }
      }

      return false;
   }

   public static final class ArenaScoreboardState {
      private final Collection<PlayerScoreboardData> players = new CopyOnWriteArrayList<>();
      private volatile RefreshTask pendingRefresh = RefreshTask.MOST_FREQUENT;

      private ArenaScoreboardState() {
      }

      public void scheduleRefresh(RefreshTask var1) {
         if (var1.isMoreFrequentThan(this.pendingRefresh)) {
            this.pendingRefresh = var1;
         }
      }

      public void resetRefreshTask() {
         this.pendingRefresh = RefreshTask.MOST_FREQUENT;
      }
   }
}
