package de.marcely.bedwars.storage;

import de.marcely.bedwars.api.event.player.PlayerDataPurgeEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.arena.stats.PlayerAchievements;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;

public final class StoragePurgeHelper {
   public static void purgePlayer(@Nullable CommandSender var0, UUID var1, boolean var2, boolean var3, boolean var4, boolean var5, @Nullable Consumer<Boolean> var6) {
      Validate.notNull(var1, "uuid");
      if (!var2 && !var3 && !var4) {
         throw new IllegalArgumentException("Passed false with each component");
      }

      if (var6 == null) {
         var6 = var0x -> {};
      }

      PlayerDataPurgeEvent var7 = new PlayerDataPurgeEvent(var0, var1, var2, var3, var4, var5, null);
      Bukkit.getPluginManager().callEvent(var7);
      if (var7.isCancelled()) {
         var6.accept(false);
      } else {
         if (var2) {
            Optional var8 = Service.playerStatsStorage.getCached(var1);
            if (var8.isPresent()) {
               ((PlayerStats)var8.get()).getEntries().clear();
            }
         }

         if (var3) {
            Optional var10 = Service.playerAchievementsStorage.getCached(var1);
            if (var10.isPresent()) {
               ((PlayerAchievements)var10.get()).getEarnedMap().clear();
            }
         }

         if (var4) {
            Optional var11 = Service.playerPropertiesStorage.getCached(var1);
            if (var11.isPresent()) {
               ((PlayerProperties)var11.get()).getEntries().clear();
            }
         }

         if (var5) {
            var6.accept(true);
         } else {
            var6 = Service.synchronizer.wrapConsumer(var6);
            Service.storageConnector.getGenericHandler().purgePlayer(var1, var2, var3, var4, var6);
         }
      }
   }

   public static void purgeAll(
      @Nullable CommandSender var0, boolean var1, boolean var2, boolean var3, boolean var4, @Nullable Set<String> var5, @Nullable Consumer<Boolean> var6
   ) {
      Validate.isTrue(var5 == null || var1, "statSetIds is only allowed when purging stats");
      if (!var1 && !var2 && !var3) {
         throw new IllegalArgumentException("Passed false with each component");
      }

      if (var6 == null) {
         var6 = var0x -> {};
      }

      if (var5 != null) {
         var5 = Collections.unmodifiableSet(var5);
      }

      PlayerDataPurgeEvent var7 = new PlayerDataPurgeEvent(var0, null, var1, var2, var3, var4, var5);
      Bukkit.getPluginManager().callEvent(var7);
      if (var7.isCancelled()) {
         var6.accept(false);
      } else {
         if (var1) {
            if (var5 == null) {
               for (PlayerStats var9 : Registry.PLAYER_STATS_CACHE.getValues()) {
                  var9.getEntries().clear();
               }
            } else {
               for (PlayerStats var14 : Registry.PLAYER_STATS_CACHE.getValues()) {
                  var14.getEntries().keySet().removeAll(var5);
               }
            }
         }

         if (var2) {
            for (PlayerAchievements var15 : Registry.PLAYER_ACHIEVEMENTS_CACHE.getValues()) {
               var15.getEarnedMap().clear();
            }
         }

         if (var3) {
            for (PlayerProperties var16 : Registry.PLAYER_PROPERTIES_CACHE.getValues()) {
               var16.getEntries().clear();
            }
         }

         if (var4) {
            var6.accept(true);
         } else {
            var6 = Service.synchronizer.wrapConsumer(var6);
            Service.storageConnector.getGenericHandler().purgeAll(var1, var2, var3, var5, var6);
         }
      }
   }
}
