package de.marcely.bedwars.api.unsafe;

import de.marcely.bedwars.api.player.PlayerAchievement;
import de.marcely.bedwars.api.player.PlayerStatSet;

@Deprecated
public abstract class InitBedwarsAPILayer {
   public static InitBedwarsAPILayer INSTANCE = null;

   public abstract PlayerAchievement getDefaultAchievement(String var1);

   public abstract PlayerStatSet getDefaultPlayerStatSet(String var1);
}
