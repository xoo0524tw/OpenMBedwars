package de.marcely.bedwars.storage;

import de.marcely.bedwars.api.MigrationProcess.Origin;
import de.marcely.bedwars.tools.CloseableIterator;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Validate;
import java.util.UUID;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import lombok.Generated;
import de.marcely.bedwars.arena.stats.PlayerAchievements;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.storage.migration.AbstractMigrationProcess;

public final class StorageMigration extends AbstractMigrationProcess {
   private final Origin origin;

   public StorageMigration(Origin var1) {
      Validate.isTrue(var1.isStorage(), "Origin not a service");
      this.origin = var1;
   }

   public Origin getOrigin() {
      return this.origin;
   }

   public boolean isModifyingPlayerData() {
      return true;
   }

   @Override
   public void migrate() { try {
      if (this.origin == ConfigValue.storage_type.toMigrationOrigin()) {
         this.fail("You are trying to migrate from " + this.origin + " to " + this.origin);
      } else {
         this.getLogger().info("Opening service " + this.origin + "...");
         StorageConnector var1 = Service.storageConnector;
         short var2 = 200;
         Semaphore var3 = new Semaphore(200);
         AtomicInteger var4 = new AtomicInteger();
         StorageConnector var5 = null;
         CloseableIterator var6 = null;
         long var7 = -1L;

         try {
            var5 = StorageConnector.create(StorageType.fromMigrationOrigin(this.origin));
            if (var5 == null) {
               this.fail("We failed to open the source service");
            } else {
               try {
                  if (!var5.connect(false)) {
                     this.fail("An error occurred while we opened the source service");
                     return;
                  }
               } catch (Throwable var15) {
                  var15.printStackTrace();
                  this.fail("An error occurred while we opened the source service");
                  return;
               }

               this.getLogger().info("Counting all known players...");
               AtomicInteger var9 = new AtomicInteger(-2);
               var5.getGenericHandler().countPlayers(var9::set);

               while (var9.get() == -2) {
                  Thread.sleep(1L);
               }

               var6 = var5.getGenericHandler().iteratePlayerUuids();

               while (var6.hasNext()) {
                  UUID var10 = (UUID)var6.next();
                  if (!this.isRunning()) {
                     return;
                  }

                  do {
                     if (System.currentTimeMillis() - var7 > 1000L) {
                        int var11 = (int)Math.max((double)(var4.get() - 1) / (var9.get() - 1) * 100.0, 0.0);
                        var7 = System.currentTimeMillis();
                        this.getLogger().info("Processing player " + var4.get() + " of " + var9.get() + " (" + var11 + "%)");
                     }
                  } while (!var3.tryAcquire(3, 1L, TimeUnit.SECONDS));

                  this.loadPlayerBundle(var10, var5, var4x -> {
                     Registry.PLAYER_STATS_CACHE.putIfAbsent(var10, var4x.stats);
                     var1.getStatsHandler().saveStats(var4x.stats, () -> var3.release());
                     Registry.PLAYER_PROPERTIES_CACHE.putIfAbsent(var10, var4x.properties);
                     var1.getPropertiesHandler().saveProperties(var4x.properties, () -> var3.release());
                     Registry.PLAYER_ACHIEVEMENTS_CACHE.putIfAbsent(var10, var4x.achievements);
                     var1.getAchievementsHandler().saveAchievements(var4x.achievements, () -> var3.release());
                     var4.incrementAndGet();
                  });
               }

               this.getLogger().info("Almost done! We are just waiting until the service has processed everything...");
               var3.acquire(200);
               this.getLogger().info("Successfully migrated " + var4.get() + " players!");
            }
         } finally {
            if (var5 != null) {
               var5.shutdown();
            }

            if (var6 != null) {
               var6.close();
            }
         }
      }
    } catch (Throwable _st) { throw StorageMigration._sneakyThrow(_st); } }

   private void loadPlayerBundle(UUID var1, StorageConnector var2, Consumer<StorageMigration.PlayerDataBundle> var3) {
      AtomicReference var4 = new AtomicReference();
      AtomicReference var5 = new AtomicReference();
      AtomicReference var6 = new AtomicReference();
      AtomicInteger var7 = new AtomicInteger();
      Runnable var8 = () -> {
         if (var7.incrementAndGet() == 3 && this.isRunning()) {
            var3.accept(new StorageMigration.PlayerDataBundle((PlayerStats)var4.get(), (PlayerAchievements)var5.get(), (PlayerProperties)var6.get()));
         }
      };
      var2.getStatsHandler().loadStats(Either.left(var1), (var3x, var4x) -> {
         if (var3x == null) {
            var3x = Service.playerStatsStorage.newStats(var1, var4x);
         }

         var4.set(var3x);
         var8.run();
      });
      var2.getAchievementsHandler().loadAchievements(var1, (var3x, var4x) -> {
         if (var3x == null) {
            var3x = Service.playerAchievementsStorage.newAchievements(var1, var4x);
         }

         var5.set(var3x);
         var8.run();
      });
      var2.getPropertiesHandler().loadProperties(var1, (var3x, var4x) -> {
         if (var3x == null) {
            var3x = Service.playerPropertiesStorage.newProperties(var1, var4x);
         }

         var6.set(var3x);
         var8.run();
      });
   }

   public static final class PlayerDataBundle {
      public final PlayerStats stats;
      public final PlayerAchievements achievements;
      public final PlayerProperties properties;

      @Generated
      public PlayerDataBundle(PlayerStats var1, PlayerAchievements var2, PlayerProperties var3) {
         this.stats = var1;
         this.achievements = var2;
         this.properties = var3;
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
