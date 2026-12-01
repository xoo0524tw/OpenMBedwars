package de.marcely.bedwars.storage.sql;

import de.marcely.bedwars.api.player.AttributeChangeCause;
import de.marcely.bedwars.api.player.DefaultPlayerStatSet;
import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import de.marcely.bedwars.arena.regen.world.DeltaSaveTransaction;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.storage.player.PlayerDataCallback;
import de.marcely.bedwars.util.Util;

public final class SQLHandlerStats extends AbstractSQLPlayerHandler<PlayerStats, Number, SQLHandlerStats.StatsSaveTransaction> implements AbstractStorageHandler.StatsHandler {
   public SQLHandlerStats(SQLStorage var1) {
      super(var1, SQLHandlerStats.StatsSaveTransaction::new);
   }

   @Override
   public void saveStats(PlayerStats var1, @Nullable Runnable var2) {
      this.save(var1, var2);
   }

   @Override
   public void saveAllStats(Collection<PlayerStats> var1, @Nullable Runnable var2) {
      this.saveAll(var1, var2);
   }

   @Override
   public void loadStats(Either<UUID, String> var1, PlayerDataCallback<PlayerStats> var2) {
      Consumer<Boolean> var3 = var3x -> {
         AtomicReference<PlayerStats> var4 = new AtomicReference<>();
         boolean var5 = false;

         try {
            Connection var6 = this.getConnection();

            try {
               Consumer<ResultSet> var7 = var3xx -> {
                  try {
                     int var4x = 0;

                     while (var3xx.next()) {
                        if (var4.get() == null) {
                           var4.set(Service.playerStatsStorage.newStats(UUID.fromString(var3xx.getString("player_uuid")), !var3x));
                           var4x = var3xx.getInt("rank");
                        }

                        double var5x = var3xx.getDouble("value");
                        ((PlayerStats)var4.get())
                           .set(var3xx.getString("key"), var5x % 1.0 == 0.0 ? var3xx.getLong("value") : var5x, AttributeChangeCause.INITIALIZATION);
                     }

                     if (var4.get() != null) {
                        ((PlayerStats)var4.get()).set("bedwars:cache_rank", var4x, AttributeChangeCause.INITIALIZATION);
                     }
                  } catch (Exception var7x) {
                     this.handleSqlException(var7x);
                  }
               };
               this.retryOnProcedureError(() -> {
                  if (var1.hasLeft()) {
                     PreparedStatement var3xx = var6.prepareStatement(SQLQuery.PLAYER_STATS_GET_BY_UUID.get("mbedwars_player_stats"));

                     try {
                        var3xx.setString(1, ((UUID)var1.left()).toString());
                        var3xx.setString(2, ConfigValue.ranking_sortation.getId());
                        var7.accept(var3xx.executeQuery());
                     } catch (Throwable var9) {
                        if (var3xx != null) {
                           try {
                              var3xx.close();
                           } catch (Throwable var7x) {
                              var9.addSuppressed(var7x);
                           }
                        }

                        throw var9;
                     }

                     if (var3xx != null) {
                        var3xx.close();
                     }
                  } else {
                     PreparedStatement var10 = var6.prepareStatement(SQLQuery.PLAYER_STATS_GET_BY_NAME.get("mbedwars_player_stats"));

                     try {
                        var10.setString(1, (String)var1.right());
                        var10.setString(2, ConfigValue.ranking_sortation.getId());
                        var7.accept(var10.executeQuery());
                     } catch (Throwable var8) {
                        if (var10 != null) {
                           try {
                              var10.close();
                           } catch (Throwable var6x) {
                              var8.addSuppressed(var6x);
                           }
                        }

                        throw var8;
                     }

                     if (var10 != null) {
                        var10.close();
                     }
                  }
               });
            } catch (Throwable var15) {
               if (var6 != null) {
                  try {
                     var6.close();
                  } catch (Throwable var14) {
                     var15.addSuppressed(var14);
                  }
               }

               throw var15;
            }

            if (var6 != null) {
               var6.close();
            }
         } catch (Exception var16) {
            this.handleSqlException(var16);
            var5 = true;
         } finally {
            var2.onDataLoad((PlayerStats)var4.get(), var5 || !var3x);
         }
      };
      if (var1.hasLeft()) {
         this.acquirePlayerLock((UUID)var1.left(), var3);
      } else {
         this.executeAsync(() -> var3.accept(false));
      }
   }

   protected Map<String, Number> snapshotStatsEntries(PlayerStats var1) {
      HashMap var2 = new HashMap(var1.getEntries());

      for (PlayerStatSet var4 : Registry.PLAYER_STAT_SET.getValues()) {
         Number var5 = var4.getValue(var1);
         if (!Util.isZero(var5)) {
            var2.put(var4.getId(), var5);
         }
      }

      var2.keySet().removeAll(de.marcely.bedwars.arena.stats.PlayerStats.PlayerStatsService.PROTECTED_KEYS);
      return var2;
   }

   @Override
   public void fetchLeaderboard(PlayerStatSet var1, int var2, int var3, Consumer<Entry<PlayerStats, PlayerProperties>[]> var4) {
      this.executeAsync(
         () -> {
            if (var3 == 0) {
               var4.accept(new Entry[0]);
            } else {
               Entry[] var5 = new Entry[var3];

               try {
                  Connection var6 = this.getConnection();

                  try {
                     PreparedStatement var7 = var6.prepareStatement(SQLQuery.PLAYER_STATS_FETCH_LEADERBOARD.get("mbedwars_player_stats"));

                     try {
                        var7.setString(1, var1.getId());
                        var7.setInt(2, var2);
                        var7.setInt(3, var3);
                        ResultSet var8 = var7.executeQuery();
                        int var9 = -1;
                        String var10 = null;
                        UUID var11 = null;

                        while (var8.next()) {
                           String var12 = var8.getString("key");
                           String var13 = var8.getString("source");
                           UUID var14 = UUID.fromString(var8.getString("player_uuid"));
                           boolean var15 = false;
                           if (var10 == null || !var13.equals(var10)) {
                              var10 = var13;
                              var11 = var14;
                              var15 = true;
                              var9 = 0;
                           } else if (!var14.equals(var11)) {
                              var11 = var14;
                              var15 = true;
                              var9++;
                           }

                           if (var9 < var3) {
                              switch (var13) {
                                 case "stats":
                                    BigDecimal var32 = var8.getBigDecimal("value");
                                    if (var15) {
                                       var5[var9] = new SimpleEntry<>(Service.playerStatsStorage.newStats(var14, !this.isInstantSyncActive()), Service.playerPropertiesStorage.newProperties(var14, !this.isInstantSyncActive()));
                                       ((PlayerStats)var5[var9].getKey()).set("bedwars:cache_rank", var9 + var2 + 1, AttributeChangeCause.INITIALIZATION);
                                    }

                                    ((PlayerStats)var5[var9].getKey())
                                       .set(
                                          var12,
                                          var32.doubleValue() % 1.0 == 0.0 ? var32.longValue() : var32.doubleValue(),
                                          AttributeChangeCause.INITIALIZATION
                                       );
                                    break;
                                 case "properties":
                                    String var18 = var8.getString("value");
                                    ((PlayerProperties)var5[var9].getValue()).set(var12, var18, AttributeChangeCause.INITIALIZATION);
                              }
                           }
                        }
                     } catch (Throwable var28) {
                        if (var7 != null) {
                           try {
                              var7.close();
                           } catch (Throwable var27) {
                              var28.addSuppressed(var27);
                           }
                        }

                        throw var28;
                     }

                     if (var7 != null) {
                        var7.close();
                     }
                  } catch (Throwable var29) {
                     if (var6 != null) {
                        try {
                           var6.close();
                        } catch (Throwable var26) {
                           var29.addSuppressed(var26);
                        }
                     }

                     throw var29;
                  }

                  if (var6 != null) {
                     var6.close();
                  }
               } catch (Exception var30) {
                  this.handleSqlException(var30);
                  Arrays.fill(var5, null);
               } finally {
                  var4.accept(var5);
               }
            }
         }
      );
   }

   @Override
   public void fetchLeaderboardPosition(UUID var1, PlayerStatSet var2, Consumer<Integer> var3) {
      this.executeAsync(() -> {
         int var4 = -1;

         try {
            Connection var5 = this.getConnection();

            try {
               PreparedStatement var6 = var5.prepareStatement(SQLQuery.PLAYER_STATS_FETCH_LEADERBOARD_POSITION.get("mbedwars_player_stats"));

               try {
                  var6.setString(1, var2.getId());
                  var6.setString(2, var1.toString());
                  ResultSet var7 = var6.executeQuery();
                  if (var7.next()) {
                     var4 = var7.getInt("rank");
                  } else {
                     var4 = -2;
                  }
               } catch (Throwable var18) {
                  if (var6 != null) {
                     try {
                        var6.close();
                     } catch (Throwable var17) {
                        var18.addSuppressed(var17);
                     }
                  }

                  throw var18;
               }

               if (var6 != null) {
                  var6.close();
               }
            } catch (Throwable var19) {
               if (var5 != null) {
                  try {
                     var5.close();
                  } catch (Throwable var16) {
                     var19.addSuppressed(var16);
                  }
               }

               throw var19;
            }

            if (var5 != null) {
               var5.close();
            }
         } catch (Exception var20) {
            this.handleSqlException(var20);
         } finally {
            if (var4 != -2) {
               var3.accept(var4);
            } else {
               this.connector.getSqlGenericHandler().countPlayers(var1xx -> var3.accept(var1xx + 1));
            }
         }
      });
   }

   @Deprecated
   public void migrateLegacyStats(Connection var1) {
      try {
         Statement var2 = var1.createStatement();

         try {
            int var3 = 0;
            ResultSet var4 = var2.executeQuery("SELECT COUNT(*) FROM MBedwars_stats");
            var4.next();
            var3 = var4.getInt(1);
            var4 = var2.executeQuery("SELECT * FROM MBedwars_stats");
            int var5 = 0;
            int var6 = 0;
            long var7 = System.currentTimeMillis();
            Console.warnBoxed("Converting stats to the new format.\nDo NOT stop the server!");

            while (var4.next()) {
               if (System.currentTimeMillis() - var7 >= 2000L) {
                  int var9 = (int)Math.ceil((var3 - var5) / (var6 / 2.0));
                  Console.info("Converted " + var5 + "/" + var3 + " stats... ETA: " + var9 + "s");
                  var7 = System.currentTimeMillis();
                  var6 = 0;
               }

               UUID var24 = UUID.fromString(var4.getString("UUID"));
               String var10 = var4.getString("Playername");
               int var11 = var4.getInt("Wins");
               int var12 = var4.getInt("Kills");
               int var13 = var4.getInt("Loses");
               int var14 = var4.getInt("Deaths");
               int var15 = var4.getInt("BedsDestroyed");
               long var16 = var4.getLong("PlayTime");
               int var18 = var4.getInt("RoundsPlayed");
               PlayerStats var19 = Service.playerStatsStorage.newStats(var24, false);
               DefaultPlayerStatSet.WINS.setValue(var19, var11);
               DefaultPlayerStatSet.KILLS.setValue(var19, var12);
               DefaultPlayerStatSet.LOSES.setValue(var19, var13);
               DefaultPlayerStatSet.DEATHS.setValue(var19, var14);
               DefaultPlayerStatSet.BEDS_DESTROYED.setValue(var19, var15);
               DefaultPlayerStatSet.PLAY_TIME.setValue(var19, var16);
               DefaultPlayerStatSet.ROUNDS_PLAYED.setValue(var19, var18);
               this.saveSync(var19, var1);
               PlayerProperties var25 = this.connector.getSqlPropertiesHandler().loadPropertiesSync(var24, var1, false);
               if (!var25.get("bedwars:username").isPresent()) {
                  var25.set("bedwars:username", var10, AttributeChangeCause.INITIALIZATION);
                  this.connector.getSqlPropertiesHandler().saveSync(var25, var1);
               }

               var5++;
               var6++;
            }

            var2.execute("DROP TABLE MBedwars_stats");
            Console.info("Converted stats of " + var5 + " players to the new format");
         } catch (Throwable var21) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var20) {
                  var21.addSuppressed(var20);
               }
            }

            throw var21;
         }

         if (var2 != null) {
            var2.close();
         }
      } catch (Throwable _st) {
         throw SQLHandlerStats._sneakyThrow(_st);
      }
   }

   public static final class StatsSaveTransaction extends DeltaSaveTransaction<Number> {
      public StatsSaveTransaction() {
         super("mbedwars_player_stats", "key", "value");
      }

      protected void bindValue(Number var1, PreparedStatement var2, int... var3) { try {
         if (var1.doubleValue() % 1.0 == 0.0) {
            for (int var7 : var3) {
               var2.setLong(var7, var1.longValue());
            }
         } else {
            for (int var11 : var3) {
               var2.setDouble(var11, var1.longValue());
            }
         }
       } catch (Throwable _st) { throw SQLHandlerStats._sneakyThrow(_st); } }

      protected boolean valuesEqual(Number var1, Number var2) {
         return var1.doubleValue() % 1.0 == 0.0 ? var1.longValue() == var2.longValue() : var1.doubleValue() == var2.doubleValue();
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
