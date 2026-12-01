package de.marcely.bedwars.api.impl.player;

import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.arena.stats.set.BasicIntPlayerStatSet;
import de.marcely.bedwars.arena.stats.set.FinalKDPlayerStatSet;
import de.marcely.bedwars.arena.stats.set.KDPlayerStatSet;
import de.marcely.bedwars.arena.stats.set.PlayTimePlayerStatSet;
import de.marcely.bedwars.arena.stats.set.RankPlayerStatSet;
import de.marcely.bedwars.arena.stats.set.WLPlayerStatSet;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Messages;

public final class ImplDefaultPlayerStatSet {
   public static void initDefaults() {
      registerStatSet(new RankPlayerStatSet());
      registerStatSet(new BasicIntPlayerStatSet("bedwars:win_streak", Messages.Stat_Default_Win_Streak));
      registerStatSet(new BasicIntPlayerStatSet("bedwars:top_win_streak", Messages.Stat_Default_Top_Win_Streak));
      registerStatSet(new BasicIntPlayerStatSet("bedwars:wins", Messages.Stat_Default_Won));
      registerStatSet(new BasicIntPlayerStatSet("bedwars:loses", Messages.Stat_Default_Lost));
      registerStatSet(new BasicIntPlayerStatSet("bedwars:rounds_played", Messages.Stat_Default_RoundsPlayed));
      registerStatSet(new WLPlayerStatSet());
      registerStatSet(new BasicIntPlayerStatSet("bedwars:kills", Messages.Stat_Default_Kills));
      registerStatSet(new BasicIntPlayerStatSet("bedwars:kill_streak", Messages.Stat_Default_Kill_Streak));
      registerStatSet(new BasicIntPlayerStatSet("bedwars:top_kill_streak", Messages.Stat_Default_Top_Kill_Streak));
      registerStatSet(new BasicIntPlayerStatSet("bedwars:final_kills", Messages.Stat_Default_FinalKills));
      registerStatSet(new BasicIntPlayerStatSet("bedwars:deaths", Messages.Stat_Default_Deaths));
      registerStatSet(new BasicIntPlayerStatSet("bedwars:final_deaths", Messages.Stat_Default_FinalDeaths));
      registerStatSet(new KDPlayerStatSet());
      registerStatSet(new FinalKDPlayerStatSet());
      registerStatSet(new BasicIntPlayerStatSet("bedwars:beds_destroyed", Messages.Stat_Default_BedsDestroyed));
      registerStatSet(new BasicIntPlayerStatSet("bedwars:beds_lost", Messages.Stat_Default_BedsLost));
      registerStatSet(new PlayTimePlayerStatSet());
   }

   private static void registerStatSet(PlayerStatSet var0) {
      Registry.PLAYER_STAT_SET.put(var0.getId(), var0);
   }
}
