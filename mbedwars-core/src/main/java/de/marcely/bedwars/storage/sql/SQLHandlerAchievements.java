package de.marcely.bedwars.storage.sql;

import de.marcely.bedwars.achievements.Achievement;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.UUID;
import de.marcely.bedwars.arena.regen.world.DeltaSaveTransaction;
import de.marcely.bedwars.arena.stats.PlayerAchievements;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.storage.player.PlayerDataCallback;

public final class SQLHandlerAchievements
   extends AbstractSQLPlayerHandler<PlayerAchievements, OffsetDateTime, SQLHandlerAchievements.AchievementsSaveTransaction>
   implements AbstractStorageHandler.AchievementsHandler {
   public SQLHandlerAchievements(SQLStorage var1) {
      super(var1, SQLHandlerAchievements.AchievementsSaveTransaction::new);
   }

   @Override
   public void saveAchievements(PlayerAchievements var1, @Nullable Runnable var2) {
      this.save(var1, var2);
   }

   @Override
   public void saveAllAchievements(Collection<PlayerAchievements> var1, @Nullable Runnable var2) {
      this.saveAll(var1, var2);
   }

   @Override
   public void loadAchievements(UUID var1, PlayerDataCallback<PlayerAchievements> var2) {
      this.acquirePlayerLock(var1, var3 -> {
         PlayerAchievements var4 = Service.playerAchievementsStorage.newAchievements(var1, !var3);
         boolean var5 = false;

         try {
            Connection var6 = this.getConnection();

            try {
               PreparedStatement var7 = var6.prepareStatement(SQLQuery.PLAYER_ACHIEVEMENTS_GET.get("mbedwars_player_achievements"));

               try {
                  var7.setString(1, var1.toString());
                  ResultSet var8 = var7.executeQuery();

                  try {
                     while (var8.next()) {
                        String var9 = var8.getString("id");
                        var4.earnById(var9, true, true);
                        var4.setEarnDateById(var9, var8.getTimestamp("earn_date").toInstant().atOffset(ZoneOffset.UTC));
                     }
                  } catch (Throwable var23) {
                     if (var8 != null) {
                        try {
                           var8.close();
                        } catch (Throwable var22) {
                           var23.addSuppressed(var22);
                        }
                     }

                     throw var23;
                  }

                  if (var8 != null) {
                     var8.close();
                  }
               } catch (Throwable var24) {
                  if (var7 != null) {
                     try {
                        var7.close();
                     } catch (Throwable var21) {
                        var24.addSuppressed(var21);
                     }
                  }

                  throw var24;
               }

               if (var7 != null) {
                  var7.close();
               }

               var4.setDirty(false);
            } catch (Throwable var25) {
               if (var6 != null) {
                  try {
                     var6.close();
                  } catch (Throwable var20) {
                     var25.addSuppressed(var20);
                  }
               }

               throw var25;
            }

            if (var6 != null) {
               var6.close();
            }
         } catch (Exception var26) {
            this.handleSqlException(var26);
            var5 = true;
         } finally {
            var2.onDataLoad(var4, var5 || !var3);
         }
      });
   }

   @Deprecated
   public void migrateLegacyAchievements(Connection var1) {
      try {
         Statement var2 = var1.createStatement();

         try {
            int var3 = 0;
            ResultSet var4 = var2.executeQuery("SELECT COUNT(*) FROM MBedwars_achievements");
            var4.next();
            var3 = var4.getInt(1);
            var4 = var2.executeQuery("SELECT * FROM MBedwars_achievements");
            int var5 = 0;
            int var6 = 0;
            long var7 = System.currentTimeMillis();
            Console.warnBoxed("Converting achievements to the new format.\nDo NOT stop the server!");

            while (var4.next()) {
               if (System.currentTimeMillis() - var7 >= 2000L) {
                  int var9 = (int)Math.ceil((var3 - var5) / (var6 / 2.0));
                  Console.info("Converted " + var5 + "/" + var3 + " achievements... ETA: " + var9 + "s");
                  var7 = System.currentTimeMillis();
                  var6 = 0;
               }

               UUID var20 = UUID.fromString(var4.getString("UUID"));
               Achievement var10 = Achievement.fromId(var4.getString("Identifier"));
               if (var10 != null) {
                  PreparedStatement var11 = var1.prepareStatement(
                     "INSERT INTO `mbedwars_player_achievements`(player_uuid, id)SELECT * FROM (SELECT ?, ?) AS tmp WHERE NOT EXISTS (SELECT `player_uuid` FROM `mbedwars_player_achievements` WHERE `player_uuid` = ? AND `id` = ?) LIMIT 1"
                  );

                  try {
                     var11.setString(1, var20.toString());
                     var11.setString(2, var10.getModern().getId());
                     var11.setString(3, var20.toString());
                     var11.setString(4, var10.getModern().getId());
                     var11.execute();
                     var5++;
                     var6++;
                  } catch (Throwable var16) {
                     if (var11 != null) {
                        try {
                           var11.close();
                        } catch (Throwable var15) {
                           var16.addSuppressed(var15);
                        }
                     }

                     throw var16;
                  }

                  if (var11 != null) {
                     var11.close();
                  }
               }
            }

            var2.execute("DROP TABLE MBedwars_achievements");
            Console.info("Converted achievements of " + var5 + " players to the new format");
         } catch (Throwable var17) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var14) {
                  var17.addSuppressed(var14);
               }
            }

            throw var17;
         }

         if (var2 != null) {
            var2.close();
         }
      } catch (Throwable _st) {
         throw SQLHandlerAchievements._sneakyThrow(_st);
      }
   }

   public static final class AchievementsSaveTransaction extends DeltaSaveTransaction<OffsetDateTime> {
      public AchievementsSaveTransaction() {
         super("mbedwars_player_achievements", "id", "earn_date");
      }

      protected void bindValue(OffsetDateTime var1, PreparedStatement var2, int... var3) { try {
         Instant var4 = var1.atZoneSameInstant(ZoneOffset.UTC).toInstant();
         Timestamp var5 = Timestamp.from(var4);

         for (int var9 : var3) {
            var2.setTimestamp(var9, var5);
         }
       } catch (Throwable _st) { throw SQLHandlerAchievements._sneakyThrow(_st); } }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
