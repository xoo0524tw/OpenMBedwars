package de.marcely.bedwars.api.game.scoreboard;

public enum ScoreboardUpdateCause {
   COMPLETE_REFRESH,
   TICK,
   PLAYER_ADD,
   PLAYER_REMOVE,
   PLAYER_STATS_UPDATE,
   PLAYER_TEAM_CHANGE,
   BED_DESTROY,
   BED_REVIVE,
   @Deprecated
   PAPI_PLACEHOLDERS;
}
