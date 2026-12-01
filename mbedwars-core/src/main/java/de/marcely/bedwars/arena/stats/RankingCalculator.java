package de.marcely.bedwars.arena.stats;

import de.marcely.bedwars.api.player.DefaultPlayerStatSet;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Optional;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;

public final class RankingCalculator {
   public static final PlayerStats[] TOP_STATS = new PlayerStats[10];
   public static final String[] TOP_NAMES = new String[10];

   private RankingCalculator() {
   }

   public static void refreshLeaderboard(@Nullable Runnable var0) {
      Service.playerStatsStorage.fetchLeaderboard(ConfigValue.ranking_sortation, 0, TOP_STATS.length, var1 -> {
         for (int var2 = 0; var2 < TOP_STATS.length; var2++) {
            if (var1[var2] == null) {
               TOP_STATS[var2] = null;
               TOP_NAMES[var2] = null;
            } else {
               PlayerStats var3 = (PlayerStats)var1[var2].getKey();
               PlayerProperties var4 = (PlayerProperties)var1[var2].getValue();
               Optional var5 = Registry.PLAYER_STATS_CACHE.putIfAbsent(var3.getPlayerUUID(), var3);
               Optional var6 = Registry.PLAYER_PROPERTIES_CACHE.putIfAbsent(var3.getPlayerUUID(), var4);
               if (var5.isPresent()) {
                  if (((PlayerStats)var5.get()).isReadOnly()) {
                     Registry.PLAYER_STATS_CACHE.put(var3.getPlayerUUID(), var3);
                  } else {
                     var3 = (PlayerStats)var5.get();
                     boolean var7 = var3.isDirty();
                     DefaultPlayerStatSet.RANK.setValue((de.marcely.bedwars.api.player.PlayerStats)var5.get(), DefaultPlayerStatSet.RANK.getValue(var3));
                     if (!var7) {
                        var3.setDirty(false);
                     }
                  }
               }

               if (var6.isPresent()) {
                  if (((PlayerProperties)var6.get()).isReadOnly()) {
                     Registry.PLAYER_PROPERTIES_CACHE.put(var3.getPlayerUUID(), var4);
                  } else {
                     var4 = (PlayerProperties)var6.get();
                  }
               }

               TOP_STATS[var2] = var3;
               TOP_NAMES[var2] = var4.get("bedwars:username").orElse("?");
            }
         }

         var0.run();
      });
   }

   public static void updateCachedPlayer(PlayerStats var0) {
      for (int var1 = 0; var1 < TOP_STATS.length; var1++) {
         PlayerStats var2 = TOP_STATS[var1];
         if (var2 == null) {
            break;
         }

         if (var2.getPlayerUUID().equals(var0.getPlayerUUID())) {
            TOP_STATS[var1] = var0;
            break;
         }
      }
   }
}
