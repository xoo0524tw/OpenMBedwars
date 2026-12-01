package de.marcely.bedwars.api.impl;

import de.marcely.bedwars.api.player.PlayerAchievement;
import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.api.unsafe.InitBedwarsAPILayer;
import java.util.Optional;
import de.marcely.bedwars.core.Registry;

public final class ImplInitBedwarsAPILayer extends InitBedwarsAPILayer {
   @Override
   public PlayerAchievement getDefaultAchievement(String var1) {
      Optional var2 = Registry.PLAYER_ACHIEVEMENT.get("bedwars:" + var1);
      if (!var2.isPresent()) {
         throw new IllegalStateException("API looking for achievement bedwars:" + var1 + ", but hasn't been registred");
      } else {
         return (PlayerAchievement)var2.get();
      }
   }

   @Override
   public PlayerStatSet getDefaultPlayerStatSet(String var1) {
      Optional var2 = Registry.PLAYER_STAT_SET.get("bedwars:" + var1);
      if (!var2.isPresent()) {
         throw new IllegalStateException("API looking for stat sets bedwars:" + var1 + ", but hasn't been registred");
      } else {
         return (PlayerStatSet)var2.get();
      }
   }

   public void registerInstance() {
      InitBedwarsAPILayer.INSTANCE = this;
   }
}
