package de.marcely.bedwars.api.player;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

public interface PlayerAchievements {
   UUID getPlayerUUID();

   boolean has(PlayerAchievement var1);

   default boolean earn(PlayerAchievement var1) {
      return this.earn(var1, false);
   }

   boolean earn(PlayerAchievement var1, boolean var2);

   boolean remove(PlayerAchievement var1);

   @Nullable
   OffsetDateTime getEarnDate(PlayerAchievement var1);

   boolean setEarnDate(PlayerAchievement var1, OffsetDateTime var2);

   Set<String> getEarnedIds();

   boolean isReadOnly();

   void setReadOnly(boolean var1);

   default void save() {
      this.save(null);
   }

   void save(@Nullable Runnable var1);
}
