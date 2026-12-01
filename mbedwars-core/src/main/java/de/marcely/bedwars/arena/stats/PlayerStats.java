package de.marcely.bedwars.arena.stats;

import de.marcely.bedwars.api.event.player.PlayerStatChangeEvent;
import de.marcely.bedwars.api.player.AttributeChangeCause;
import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Validate;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.storage.player.AbstractPlayerData;
import de.marcely.bedwars.storage.player.AbstractPlayerDataService;
import de.marcely.bedwars.storage.player.PlayerDataCallback;
import de.marcely.bedwars.util.Util;

public final class PlayerStats extends AbstractPlayerData<PlayerStats, Number> implements de.marcely.bedwars.api.player.PlayerStats {
   private static final PlayerStats.PlayerStatsService SERVICE = Service.playerStatsStorage;
   private final PlayerStats gameStats;
   private boolean changedSinceScoreboard = false;

   public PlayerStats(UUID var1, boolean var2, boolean var3) {
      super(var1, var2);
      this.gameStats = !var3 ? new PlayerStats(var1, false, true) : null;
   }

   public PlayerStats(UUID var1, boolean var2, Map<String, Number> var3) {
      super(var1, var2, var3);
      this.gameStats = null;
   }

   @Override
   protected AbstractPlayerDataService<PlayerStats, Number> getService() {
      return this.getStatsService();
   }

   protected PlayerStats.PlayerStatsService getStatsService() {
      return SERVICE;
   }

   @Override
   public Map<String, Number> getEntries() {
      return this.entries;
   }

   public boolean isGameStats() {
      return this.gameStats == null;
   }

   public void resetGameStats() {
      if (this.gameStats != null) {
         this.gameStats.entries.clear();
      } else {
         this.entries.clear();
      }
   }

   public Number get(String var1) {
      return this.entries.getOrDefault(var1, 0);
   }

   public Number set(String var1, Number var2, AttributeChangeCause var3) {
      Validate.notNull(var2, "value");
      SERVICE.validateKey(var1);
      if (var3 == AttributeChangeCause.GENERIC) {
         Player var4 = Bukkit.getPlayer(this.playerUuid);
         if (var4 != null) {
            Arena var5 = Service.arenasContainer.getArenaByPlayer(var4);
            if (var5 != null && !var5.isStatsEnabled()) {
               return this.get(var1);
            }
         }
      }

      Number var6 = this.entries.getOrDefault(var1, 0);
      if (var6.doubleValue() == var2.doubleValue()) {
         return var6;
      }

      if (var3 == AttributeChangeCause.GENERIC || var3 == AttributeChangeCause.REMOTE) {
         PlayerStatChangeEvent var7 = new PlayerStatChangeEvent(this, var3 == AttributeChangeCause.REMOTE, !Bukkit.isPrimaryThread(), var1, var6, var2);
         Bukkit.getPluginManager().callEvent(var7);
         if (var7.isCancelled() || var7.getNewValue().doubleValue() == var6.doubleValue()) {
            return var6;
         }

         var2 = var7.getNewValue();
      }

      if (Util.isZero(var2)) {
         this.entries.remove(var1);
      } else {
         this.entries.put(var1, var2);
      }

      if (var3 == AttributeChangeCause.GENERIC) {
         this.dirty = true;
      }

      this.changedSinceScoreboard = true;
      return var6;
   }

   public Number add(String var1, Number var2, AttributeChangeCause var3) {
      return this.set(var1, this.get(var1).doubleValue() + var2.doubleValue(), var3);
   }

   public Set<Entry<String, Number>> entrySet() {
      return Collections.unmodifiableSet(this.entries.entrySet());
   }

   @Override
   public de.marcely.bedwars.api.player.PlayerStats getGameStats() {
      return this.getInternalGameStats();
   }

   @Generated
   public PlayerStats getInternalGameStats() {
      return this.gameStats;
   }

   @Generated
   public boolean isChangedSinceScoreboard() {
      return this.changedSinceScoreboard;
   }

   @Generated
   public void setChangedSinceScoreboard(boolean var1) {
      this.changedSinceScoreboard = var1;
   }

   public static final class PlayerStatsService extends AbstractPlayerDataService<PlayerStats, Number> {
      public static final Collection<String> PROTECTED_KEYS = Arrays.asList("bedwars:rank", "bedwars:cache_rank");

      @Override
      public PlayerStats createEmpty(UUID var1, boolean var2) {
         return this.newStats(var1, var2);
      }

      public PlayerStats newStats(UUID var1, boolean var2) {
         return new PlayerStats(var1, var2, false);
      }

      @Override
      protected PlayerStats createFromMap(UUID var1, boolean var2, Map<String, Number> var3) {
         return this.newStats(var1, var2, var3);
      }

      protected PlayerStats newStats(UUID var1, boolean var2, Map<String, Number> var3) {
         return new PlayerStats(var1, var2, var3);
      }

      @Override
      protected Registry<UUID, PlayerStats> getCacheRegistry() {
         return Registry.PLAYER_STATS_CACHE;
      }

      @Override
      protected void saveData(PlayerStats var1, @Nullable Runnable var2) {
         Service.storageConnector.getStatsHandler().saveStats(var1, var2);
      }

      @Override
      protected void saveAllData(Collection<PlayerStats> var1, @Nullable Runnable var2) {
         Service.storageConnector.getStatsHandler().saveAllStats(var1, var2);
      }

      @Override
      protected void loadData(UUID var1, PlayerDataCallback<PlayerStats> var2) {
         Service.storageConnector.getStatsHandler().loadStats(Either.left(var1), var2);
      }

      @Override
      protected Collection<String> getProtectedKeys() {
         return PROTECTED_KEYS;
      }

      public void fetchByNameSync(String var1, Consumer<Optional<PlayerStats>> var2) {
         this.fetchByNameAsync(var1, Service.synchronizer.wrapConsumer(var2));
      }

      public void fetchByNameAsync(String var1, Consumer<Optional<PlayerStats>> var2) {
         for (Player var4 : Bukkit.getServer().getOnlinePlayers()) {
            if (var4.getName().equalsIgnoreCase(var1)) {
               this.getOrLoad(var4.getUniqueId(), var1x -> var2.accept(Optional.of(var1x)));
               return;
            }
         }

         Service.storageConnector.getStatsHandler().loadStats(Either.right(var1), (var2x, var3) -> {
            if (var2x == null) {
               var2.accept(Optional.empty());
            } else {
               Optional var4x = Registry.PLAYER_STATS_CACHE.get(var2x.getPlayerUUID());
               if (var4x.isPresent()) {
                  var2.accept(var4x);
               } else {
                  if (var3 && !var2x.readOnly) {
                     var2x = this.newStats(var2x.playerUuid, true, var2x.entries);
                  }

                  this.prepareData(var2x);
                  Registry.PLAYER_STATS_CACHE.put(var2x.getPlayerUUID(), var2x);
                  this.onDataLoaded(var2x);
                  RankingCalculator.updateCachedPlayer(var2x);
                  var2.accept(Optional.of(var2x));
               }
            }
         });
      }

      public void fetchLeaderboard(PlayerStatSet var1, int var2, int var3, Consumer<Entry<PlayerStats, PlayerProperties>[]> var4) {
         Service.storageConnector.getStatsHandler().fetchLeaderboard(var1, var2, var3, var2x -> {
            for (Entry var6 : var2x) {
               if (var6 != null) {
                  this.prepareData((PlayerStats)var6.getKey());
                  Service.playerPropertiesStorage.prepareData((PlayerProperties)var6.getValue());
               }
            }

            var4.accept(var2x);
         });
      }
   }
}
