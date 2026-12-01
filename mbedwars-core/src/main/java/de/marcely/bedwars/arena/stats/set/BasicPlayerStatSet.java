package de.marcely.bedwars.arena.stats.set;

import de.marcely.bedwars.api.player.PlayerStatSet;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;

public abstract class BasicPlayerStatSet implements PlayerStatSet {
   public static final String KEY_WIN_STREAK = "bedwars:win_streak";
   public static final String KEY_TOP_WIN_STREAK = "bedwars:top_win_streak";
   public static final String KEY_WINS = "bedwars:wins";
   public static final String KEY_LOSES = "bedwars:loses";
   public static final String KEY_WL = "bedwars:wl";
   public static final String KEY_KILLS = "bedwars:kills";
   public static final String KEY_KILL_STREAK = "bedwars:kill_streak";
   public static final String KEY_TOP_KILL_STREAK = "bedwars:top_kill_streak";
   public static final String KEY_FINAL_KILLS = "bedwars:final_kills";
   public static final String KEY_DEATHS = "bedwars:deaths";
   public static final String KEY_FINAL_DEATHS = "bedwars:final_deaths";
   public static final String KEY_KD = "bedwars:kd";
   public static final String KEY_FINAL_KD = "bedwars:final_kd";
   public static final String KEY_BEDS_DESTROYED = "bedwars:beds_destroyed";
   public static final String KEY_BEDS_LOST = "bedwars:beds_lost";
   public static final String KEY_ROUNDS_PLAYED = "bedwars:rounds_played";
   public static final String KEY_PLAY_TIME = "bedwars:play_time";
   public static final String KEY_RANK = "bedwars:rank";
   public static final String KEY_CACHE_RANK = "bedwars:cache_rank";

   public Plugin getPlugin() {
      return MBedwars.instance;
   }
}
