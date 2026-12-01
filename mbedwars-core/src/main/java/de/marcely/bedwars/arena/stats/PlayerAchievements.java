package de.marcely.bedwars.arena.stats;

import de.marcely.bedwars.api.event.player.PlayerEarnAchievementEvent;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.api.player.PlayerAchievement;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.storage.player.AbstractPlayerData;
import de.marcely.bedwars.storage.player.AbstractPlayerDataService;
import de.marcely.bedwars.storage.player.PlayerDataCallback;

public final class PlayerAchievements extends AbstractPlayerData<PlayerAchievements, OffsetDateTime> implements de.marcely.bedwars.api.player.PlayerAchievements {
   private static final PlayerAchievements.PlayerAchievementsService SERVICE = Service.playerAchievementsStorage;

   public PlayerAchievements(UUID var1, boolean var2) {
      super(var1, var2);
   }

   public PlayerAchievements(UUID var1, boolean var2, Map<String, OffsetDateTime> var3) {
      super(var1, var2, var3);
   }

   @Override
   protected AbstractPlayerDataService<PlayerAchievements, OffsetDateTime> getService() {
      return this.getAchievementsService();
   }

   protected PlayerAchievements.PlayerAchievementsService getAchievementsService() {
      return SERVICE;
   }

   public boolean has(PlayerAchievement var1) {
      return this.entries.containsKey(var1.getId());
   }

   public boolean earn(PlayerAchievement var1, boolean var2) {
      return this.earnById(var1.getId(), var2, false);
   }

   public boolean earnById(String var1, boolean var2, boolean var3) {
      SERVICE.validateKey(var1);
      PlayerAchievement var4 = (PlayerAchievement)Registry.PLAYER_ACHIEVEMENT.get(var1).orElse(null);
      if (var4 == null) {
         return false;
      }

      if (!var4.isEnabled()) {
         return false;
      }

      if (this.entries.get(var4.getId()) != null) {
         return false;
      }

      if (!var3) {
         Player var5 = Bukkit.getPlayer(this.playerUuid);
         if (var5 != null) {
            Arena var6 = Service.arenasContainer.getArenaByPlayer(var5);
            if (var6 != null && !var6.isStatsEnabled()) {
               return false;
            }
         }
      }

      if (!var2) {
         Player var9 = Bukkit.getPlayer(this.playerUuid);
         if (var9 != null && var9.isOnline()) {
            PlayerEarnAchievementEvent var11 = new PlayerEarnAchievementEvent(var9, var4, this, !Bukkit.isPrimaryThread());
            Bukkit.getPluginManager().callEvent(var11);
            if (var11.isCancelled()) {
               return false;
            }

            Sounds.ACHIEVEMENT_GET.play(var9);

            for (String var8 : ConfigValue.earnachievement_message) {
               Message.ofString(var8).withPlaceholder("name", var4.getName(var9)).withPlaceholder("description", var4.getDescription(var9)).send(var9);
            }
         }
      }

      this.dirty = true;
      if (this.entries.putIfAbsent(var4.getId(), OffsetDateTime.now()) != null) {
         return false;
      }

      long var10 = Registry.PLAYER_ACHIEVEMENT.getValues().stream().filter(PlayerAchievement::isEnabled).count();
      if (this.entries.size() >= var10 - 1L) {
         this.earn(DefaultPlayerAchievement.OBTAIN_EVERY_ACHIEVEMENT);
      }

      return true;
   }

   public boolean remove(PlayerAchievement var1) {
      return this.remove(var1.getId()).isPresent();
   }

   public OffsetDateTime getEarnDate(PlayerAchievement var1) {
      return this.entries.get(var1.getId());
   }

   public OffsetDateTime getEarnDateById(String var1) {
      return this.entries.get(var1);
   }

   public boolean setEarnDate(PlayerAchievement var1, OffsetDateTime var2) {
      return this.setEarnDateById(var1.getId(), var2);
   }

   public boolean setEarnDateById(String var1, OffsetDateTime var2) {
      Validate.notNull(var2, "date");
      AtomicBoolean var3 = new AtomicBoolean(false);
      this.entries.computeIfPresent(var1, (var3x, var4) -> {
         if (!var4.equals(var2)) {
            this.dirty = true;
         }

         var3.set(true);
         return var2;
      });
      return var3.get();
   }

   public Set<String> getEarnedIds() {
      return Collections.unmodifiableSet(this.entries.keySet());
   }

   public Map<String, OffsetDateTime> getEarnedMap() {
      return this.entries;
   }

   public static final class PlayerAchievementsService extends AbstractPlayerDataService<PlayerAchievements, OffsetDateTime> {
      @Override
      public PlayerAchievements createEmpty(UUID var1, boolean var2) {
         return this.newAchievements(var1, var2);
      }

      @Override
      protected PlayerAchievements createFromMap(UUID var1, boolean var2, Map<String, OffsetDateTime> var3) {
         return this.newAchievements(var1, var2, var3);
      }

      public PlayerAchievements newAchievements(UUID var1, boolean var2) {
         return new PlayerAchievements(var1, var2);
      }

      protected PlayerAchievements newAchievements(UUID var1, boolean var2, Map<String, OffsetDateTime> var3) {
         return new PlayerAchievements(var1, var2, var3);
      }

      @Override
      protected Registry<UUID, PlayerAchievements> getCacheRegistry() {
         return Registry.PLAYER_ACHIEVEMENTS_CACHE;
      }

      @Override
      protected void saveData(PlayerAchievements var1, @Nullable Runnable var2) {
         Service.storageConnector.getAchievementsHandler().saveAchievements(var1, var2);
      }

      @Override
      protected void saveAllData(Collection<PlayerAchievements> var1, @Nullable Runnable var2) {
         Service.storageConnector.getAchievementsHandler().saveAllAchievements(var1, var2);
      }

      @Override
      protected void loadData(UUID var1, PlayerDataCallback<PlayerAchievements> var2) {
         Service.storageConnector.getAchievementsHandler().loadAchievements(var1, var2);
      }

      protected void checkAllAchievementsEarned(PlayerAchievements var1) {
         if (!var1.isReadOnly()) {
            long var2 = Registry.PLAYER_ACHIEVEMENT.getValues().stream().filter(PlayerAchievement::isEnabled).count();
            if (var1.entries.size() >= var2 - 1L) {
               var1.earn(DefaultPlayerAchievement.OBTAIN_EVERY_ACHIEVEMENT);
            }
         }
      }
   }
}
