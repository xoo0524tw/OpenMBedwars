package de.marcely.bedwars.api.impl;

import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.api.player.LeaderboardFetchResult;
import de.marcely.bedwars.api.player.PlayerAchievement;
import de.marcely.bedwars.api.player.PlayerAchievements;
import de.marcely.bedwars.api.player.PlayerDataAPI;
import de.marcely.bedwars.api.player.PlayerProperties;
import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.api.player.PlayerStats;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CloseableIterator;
import de.marcely.bedwars.tools.Validate;
import java.sql.Connection;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.player.ImplCustomPlayerAchievement;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.storage.StoragePurgeHelper;
import de.marcely.bedwars.storage.sql.SQLStorage;
import de.marcely.bedwars.util.Util;

public final class ImplPlayerDataAPI implements PlayerDataAPI {
   public void getStats(UUID var1, Consumer<PlayerStats> var2) {
      Validate.notNull(var1, "id");
      Validate.notNull(var2, "callback");
      Service.playerStatsStorage.getOrLoadSync(var1, var1x -> var2.accept(var1x));
   }

   public void getStatsByName(String var1, Consumer<Optional<PlayerStats>> var2) {
      Validate.notNull(var1, "name");
      Validate.notNull(var2, "callback");
      Service.playerStatsStorage.fetchByNameSync(var1, var1x -> {
         if (var1x.isPresent()) {
            var2.accept(Optional.of((PlayerStats)var1x.get()));
         }

         var2.accept(Optional.empty());
      });
   }

   public Optional<PlayerStats> getStatsCached(UUID var1) {
      Validate.notNull(var1, "id");
      return Optional.ofNullable((PlayerStats)Service.playerStatsStorage.getCached(var1).orElse(null));
   }

   public Collection<PlayerStats> getCachedStats() {
      return Collections.unmodifiableCollection(Registry.PLAYER_STATS_CACHE.getValues());
   }

   public void getAchievements(UUID var1, Consumer<PlayerAchievements> var2) {
      Validate.notNull(var1, "id");
      Validate.notNull(var2, "callback");
      Service.playerAchievementsStorage.getOrLoadSync(var1, var1x -> var2.accept(var1x));
   }

   public Optional<PlayerAchievements> getAchievementsCached(UUID var1) {
      Validate.notNull(var1, "id");
      return Optional.ofNullable((PlayerAchievements)Service.playerAchievementsStorage.getCached(var1).orElse(null));
   }

   public Collection<PlayerAchievements> getCachedAchievements() {
      return Collections.unmodifiableCollection(Registry.PLAYER_ACHIEVEMENTS_CACHE.getValues());
   }

   public void getProperties(UUID var1, Consumer<PlayerProperties> var2) {
      Validate.notNull(var1, "id");
      Validate.notNull(var2, "callback");
      Service.playerPropertiesStorage.getOrLoadSync(var1, var1x -> var2.accept(var1x));
   }

   public Optional<PlayerProperties> getPropertiesCached(UUID var1) {
      Validate.notNull(var1, "id");
      return Optional.ofNullable((PlayerProperties)Service.playerPropertiesStorage.getCached(var1).orElse(null));
   }

   public Collection<PlayerProperties> getCachedProperties() {
      return Collections.unmodifiableCollection(Registry.PLAYER_PROPERTIES_CACHE.getValues());
   }

   public Collection<PlayerStatSet> getRegisteredStatSets() {
      return Collections.unmodifiableCollection(Registry.PLAYER_STAT_SET.getValues());
   }

   public Optional<PlayerStatSet> getStatsDataSet(String var1) {
      Validate.notNull(var1, "id");
      return Registry.PLAYER_STAT_SET.get(var1);
   }

   public void registerStatSet(PlayerStatSet var1) {
      Validate.notNull(var1, "dataSet");
      if (Registry.PLAYER_STAT_SET.get(var1.getId()).isPresent()) {
         throw new IllegalStateException("There's already a StatSet present with that id");
      }

      Registry.PLAYER_STAT_SET.put(var1.getId(), var1);
      Util.registerDisableHook(var1.getPlugin(), new ImplPlayerDataAPI.StatSetUnregisterTask(var1));
   }

   public boolean unregisterStatSet(PlayerStatSet var1) {
      Validate.notNull(var1, "dataSet");
      if (!Registry.PLAYER_STAT_SET.remove(var1.getId(), var1)) {
         return false;
      }

      Iterator var2 = ((Collection)Registry.PLUGIN_DISABLE_HOOKS.get(var1.getPlugin()).get()).iterator();

      for (Runnable var3 = null; var2.hasNext(); var3 = (Runnable)var2.next()) {
         if (var3 instanceof ImplPlayerDataAPI.StatSetUnregisterTask) {
            ImplPlayerDataAPI.StatSetUnregisterTask var4 = (ImplPlayerDataAPI.StatSetUnregisterTask)var3;
            if (var4.statSet == var1) {
               var2.remove();
               break;
            }
         }
      }

      return true;
   }

   @Nullable
   public PlayerStatSet getStatsSet(String var1) {
      Validate.notNull(var1, "id");
      Optional var2 = Registry.PLAYER_STAT_SET.get(var1);
      return (PlayerStatSet)var2.orElse(null);
   }

   public CloseableIterator<UUID> fetchAllStoredUUIDs() {
      return Service.storageConnector.getGenericHandler().iteratePlayerUuids();
   }

   public void purgePlayerData(UUID var1, boolean var2, boolean var3, boolean var4, boolean var5, @Nullable Consumer<Boolean> var6) {
      Service.synchronizer.runOnMainThread(() -> StoragePurgeHelper.purgePlayer(null, var1, var2, var3, var4, var5, var6));
   }

   public void purgeAllPlayerData(boolean var1, boolean var2, boolean var3, boolean var4, @Nullable Consumer<Boolean> var5) {
      Service.synchronizer.runOnMainThread(() -> StoragePurgeHelper.purgeAll(null, var1, var2, var3, var4, null, var5));
   }

   public void purgeAllPlayerData(Set<String> var1, boolean var2, boolean var3, boolean var4, @Nullable Consumer<Boolean> var5) {
      Validate.notNull(var1, "statSetIds");
      Validate.isTrue(!var1.isEmpty(), "statSetIds is empty");
      Service.synchronizer.runOnMainThread(() -> StoragePurgeHelper.purgeAll(null, true, var2, var3, var4, var1, var5));
   }

   public void fetchLeaderboard(PlayerStatSet var1, int var2, int var3, Consumer<LeaderboardFetchResult> var4) {
      Validate.notNull(var1, "statSet");
      Validate.notNull(var4, "callback");
      Validate.isTrue(var2 >= 1, "minRank must be >= 1");
      Validate.isTrue(var2 <= var3, "minRank must be <= maxRank");
      Validate.isTrue(Registry.PLAYER_STAT_SET.containsValue(var1), "statSet is not registered");
      int var5 = var3 - var2 + 1;
      Service.playerStatsStorage.fetchLeaderboard(var1, var2 - 1, var5, Service.synchronizer.wrapConsumer(var5x -> {
         de.marcely.bedwars.arena.stats.PlayerStats[] var6 = new de.marcely.bedwars.arena.stats.PlayerStats[var5];
         de.marcely.bedwars.arena.stats.PlayerProperties[] var7 = new de.marcely.bedwars.arena.stats.PlayerProperties[var5];

         for (int var8 = 0; var8 < var5x.length && var5x[var8] != null && var5x[var8].getKey() != null && var5x[var8].getValue() != null; var8++) {
            UUID var9 = ((de.marcely.bedwars.arena.stats.PlayerStats)var5x[var8].getKey()).getPlayerUUID();
            var6[var8] = (de.marcely.bedwars.arena.stats.PlayerStats)Registry.PLAYER_STATS_CACHE.get(var9).orElse((de.marcely.bedwars.arena.stats.PlayerStats)var5x[var8].getKey());
            var7[var8] = (de.marcely.bedwars.arena.stats.PlayerProperties)Registry.PLAYER_PROPERTIES_CACHE.get(var9).orElse((de.marcely.bedwars.arena.stats.PlayerProperties)var5x[var8].getValue());
         }

         var4.accept(new LeaderboardFetchResult(var1, var2, var3, var6, var7));
      }));
   }

   public void fetchLeaderboardPosition(UUID var1, PlayerStatSet var2, Consumer<Integer> var3) {
      Validate.notNull(var1, "playerUUID");
      Validate.notNull(var2, "statSet");
      Validate.notNull(var3, "callback");
      Service.storageConnector.getStatsHandler().fetchLeaderboardPosition(var1, var2, Service.synchronizer.wrapConsumer(var3));
   }

   public void getUUIDByName(String var1, Consumer<Optional<UUID>> var2) {
      Validate.notNull(var1, "username");
      Validate.notNull(var2, "callback");
      Player var3 = BukkitUtil.getPlayerByRealName(var1);
      if (var3 != null) {
         var2.accept(Optional.of(var3.getUniqueId()));
      } else {
         Service.storageConnector.getGenericHandler().findUuidByUsername(var1, Service.synchronizer.wrapConsumer(var2));
      }
   }

   public boolean isSQLServiceActive() {
      return Service.storageConnector instanceof SQLStorage;
   }

   @Nullable
   public Connection openSQLConnection() {
      return !this.isSQLServiceActive() ? null : ((SQLStorage)Service.storageConnector).getDataSource().getConnection();
   }

   @Nullable
   public PlayerAchievement getAchievementTypeById(String var1) {
      Validate.notNull(var1, "id");
      return (PlayerAchievement)Registry.PLAYER_ACHIEVEMENT.get(var1).orElse(null);
   }

   public Collection<PlayerAchievement> getRegisteredAchievementTypes() {
      return Collections.unmodifiableCollection(Registry.PLAYER_ACHIEVEMENT.getValues());
   }

   @Nullable
   public PlayerAchievement registerAchievementType(String var1, Plugin var2, Message var3, Message var4) {
      Validate.notNull(var1, "id");
      Validate.notNull(var2, "plugin");
      Validate.notNull(var3, "name");
      Validate.notNull(var4, "description");
      Validate.isTrue(var1.matches("[a-z0-9_:]+"), "id must match [a-z0-9_:]");
      Validate.isTrue(var2 != MBedwars.instance, "plugin must not be the MBedwares plugin");
      if (Registry.PLAYER_ACHIEVEMENT.get(var1).isPresent()) {
         return null;
      }

      var3 = var3.clone();
      var4 = var4.clone();
      ImplCustomPlayerAchievement var5 = new ImplCustomPlayerAchievement(var1, var2, var3, var4);
      Registry.PLAYER_ACHIEVEMENT.put(var1, var5);
      Util.registerDisableHook(var2, () -> Registry.PLAYER_ACHIEVEMENT.remove(var1, var5));
      return var5;
   }

   public void unloadAllCachedPlayers(@Nullable Runnable var1) {
      AtomicInteger var2 = new AtomicInteger(3);
      IntConsumer var3 = var2x -> {
         if (var2.decrementAndGet() == 0) {
            if (var1 != null) {
               var1.run();
            }
         }
      };
      Service.playerStatsStorage.unloadAllCached(var3);
      Service.playerPropertiesStorage.unloadAllCached(var3);
      Service.playerAchievementsStorage.unloadAllCached(var3);
   }

   public static final class StatSetUnregisterTask implements Runnable {
      public final PlayerStatSet statSet;

      @Override
      public void run() {
         Registry.PLAYER_STAT_SET.remove(this.statSet.getId());
      }

      @Generated
      public StatSetUnregisterTask(PlayerStatSet var1) {
         this.statSet = var1;
      }
   }
}
