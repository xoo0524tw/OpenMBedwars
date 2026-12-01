package de.marcely.bedwars.api.player;

import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CloseableIterator;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;

public interface PlayerDataAPI {
   default void getStats(OfflinePlayer var1, Consumer<PlayerStats> var2) {
      this.getStats(var1.getUniqueId(), var2);
   }

   void getStats(UUID var1, Consumer<PlayerStats> var2);

   void getStatsByName(String var1, Consumer<Optional<PlayerStats>> var2);

   default Optional<PlayerStats> getStatsCached(OfflinePlayer var1) {
      return this.getStatsCached(var1.getUniqueId());
   }

   Optional<PlayerStats> getStatsCached(UUID var1);

   Collection<PlayerStats> getCachedStats();

   default void getAchievements(OfflinePlayer var1, Consumer<PlayerAchievements> var2) {
      this.getAchievements(var1.getUniqueId(), var2);
   }

   void getAchievements(UUID var1, Consumer<PlayerAchievements> var2);

   default Optional<PlayerAchievements> getAchievementsCached(OfflinePlayer var1) {
      return this.getAchievementsCached(var1.getUniqueId());
   }

   Optional<PlayerAchievements> getAchievementsCached(UUID var1);

   Collection<PlayerAchievements> getCachedAchievements();

   default void getProperties(OfflinePlayer var1, Consumer<PlayerProperties> var2) {
      this.getProperties(var1.getUniqueId(), var2);
   }

   void getProperties(UUID var1, Consumer<PlayerProperties> var2);

   default Optional<PlayerProperties> getPropertiesCached(OfflinePlayer var1) {
      return this.getPropertiesCached(var1.getUniqueId());
   }

   Optional<PlayerProperties> getPropertiesCached(UUID var1);

   Collection<PlayerProperties> getCachedProperties();

   Collection<PlayerStatSet> getRegisteredStatSets();

   Optional<PlayerStatSet> getStatsDataSet(String var1);

   void registerStatSet(PlayerStatSet var1);

   boolean unregisterStatSet(PlayerStatSet var1);

   @Nullable
   PlayerStatSet getStatsSet(String var1);

   CloseableIterator<UUID> fetchAllStoredUUIDs();

   void purgePlayerData(UUID var1, boolean var2, boolean var3, boolean var4, boolean var5, @Nullable Consumer<Boolean> var6);

   void purgeAllPlayerData(boolean var1, boolean var2, boolean var3, boolean var4, @Nullable Consumer<Boolean> var5);

   void purgeAllPlayerData(Set<String> var1, boolean var2, boolean var3, boolean var4, @Nullable Consumer<Boolean> var5);

   void fetchLeaderboard(PlayerStatSet var1, int var2, int var3, Consumer<LeaderboardFetchResult> var4);

   void fetchLeaderboardPosition(UUID var1, PlayerStatSet var2, Consumer<Integer> var3);

   default void fetchLeaderboardPosition(OfflinePlayer var1, PlayerStatSet var2, Consumer<Integer> var3) {
      this.fetchLeaderboardPosition(var1.getUniqueId(), var2, var3);
   }

   void getUUIDByName(String var1, Consumer<Optional<UUID>> var2);

   boolean isSQLServiceActive();

   @Nullable
   Connection openSQLConnection() throws SQLException;

   @Nullable
   PlayerAchievement getAchievementTypeById(String var1);

   Collection<PlayerAchievement> getRegisteredAchievementTypes();

   @Nullable
   PlayerAchievement registerAchievementType(String var1, Plugin var2, Message var3, Message var4);

   void unloadAllCachedPlayers(@Nullable Runnable var1);

   static PlayerDataAPI get() {
      return BedwarsAPILayer.INSTANCE.getPlayerDataAPI();
   }
}
