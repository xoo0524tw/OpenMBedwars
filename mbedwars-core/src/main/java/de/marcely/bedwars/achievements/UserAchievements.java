package de.marcely.bedwars.achievements;

import de.marcely.bedwars.api.player.PlayerAchievements;
import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Deprecated
public class UserAchievements implements Serializable {
   private static final long dq = 3822281586530543702L;
   public UUID uuid;
   private List<Achievement> dr;

   public void migrateTo(PlayerAchievements var1) {
      this.dr.forEach(var1x -> var1.earn(var1x.getModern()));
   }
}
