package de.marcely.bedwars.storage;

import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CloseableIterator;
import de.marcely.bedwars.tools.Either;
import java.text.SimpleDateFormat;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import lombok.Generated;
import de.marcely.bedwars.arena.stats.PlayerAchievements;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.storage.player.PlayerDataCallback;

public abstract class AbstractStorageHandler<Connector extends StorageConnector> {
   protected final Connector connector;

   public void executeAsync(Runnable var1) {
      this.connector.executeAsync(var1);
   }

   protected boolean isInstantSyncActive() {
      return RemoteAPI.get().isInstantPlayerDataSyncingActive();
   }

   @Nullable
   protected OffsetDateTime parseDateTime(String var1) {
      if (var1 == null) {
         return null;
      }

      try {
         return OffsetDateTime.parse(var1);
      } catch (Exception var5) {
         try {
            SimpleDateFormat var3 = new SimpleDateFormat("MM-dd-yyyy HH:mm:ss", Locale.ENGLISH);
            return var3.parse(var1).toInstant().atOffset(OffsetDateTime.now().getOffset());
         } catch (Exception var4) {
            var5.printStackTrace();
            var4.printStackTrace();
            return null;
         }
      }
   }

   @Generated
   public AbstractStorageHandler(Connector var1) {
      this.connector = (Connector)var1;
   }

   @Generated
   public Connector getConnector() {
      return this.connector;
   }

   public interface AchievementsHandler {
      void loadAchievements(UUID var1, PlayerDataCallback<PlayerAchievements> var2);

      void saveAchievements(PlayerAchievements var1, @Nullable Runnable var2);

      void saveAllAchievements(Collection<PlayerAchievements> var1, @Nullable Runnable var2);
   }

   public interface GenericHandler {
      CloseableIterator<UUID> iteratePlayerUuids();

      void countPlayers(Consumer<Integer> var1);

      void findUuidByUsername(String var1, Consumer<Optional<UUID>> var2);

      void unlockPlayer(UUID var1);

      void releaseAllLocks();

      void releaseServerLocks(String var1);

      void purgePlayer(UUID var1, boolean var2, boolean var3, boolean var4, @Nullable Consumer<Boolean> var5);

      void purgeAll(boolean var1, boolean var2, boolean var3, @Nullable Set<String> var4, @Nullable Consumer<Boolean> var5);
   }

   public interface PropertiesHandler {
      void loadProperties(UUID var1, PlayerDataCallback<PlayerProperties> var2);

      void saveProperties(PlayerProperties var1, @Nullable Runnable var2);

      void saveAllProperties(Collection<PlayerProperties> var1, @Nullable Runnable var2);
   }

   public interface StatsHandler {
      void loadStats(Either<UUID, String> var1, PlayerDataCallback<PlayerStats> var2);

      void saveStats(PlayerStats var1, @Nullable Runnable var2);

      void saveAllStats(Collection<PlayerStats> var1, @Nullable Runnable var2);

      void fetchLeaderboard(PlayerStatSet var1, int var2, int var3, Consumer<Entry<PlayerStats, PlayerProperties>[]> var4);

      void fetchLeaderboardPosition(UUID var1, PlayerStatSet var2, Consumer<Integer> var3);
   }
}
