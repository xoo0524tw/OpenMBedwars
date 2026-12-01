package de.marcely.bedwars.storage.sql;

import de.marcely.bedwars.tools.ThrowingRunnable;
import java.sql.Connection;
import java.sql.SQLSyntaxErrorException;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.storage.StorageType;
import de.marcely.bedwars.util.collection.ObjectLockageController;

public abstract class AbstractSQLHandler extends AbstractStorageHandler<SQLStorage> {
   public static final String TABLE_PLAYER_STATS = "mbedwars_player_stats";
   public static final String TABLE_PLAYER_ACHIEVEMENTS = "mbedwars_player_achievements";
   public static final String TABLE_PLAYER_PROPERTIES = "mbedwars_player_properties";
   public static final String TABLE_PLAYER_USERNAMES = "mbedwars_player_usernames";
   public static final String TABLE_PLAYER_LOCKS = "mbedwars_player_locks";

   public AbstractSQLHandler(SQLStorage var1) {
      super(var1);
   }

   public Connection getConnection() {
      return this.connector.dataSource.getConnection();
   }

   public void evictConnection(Connection var1) {
      this.connector.dataSource.evictConnection(var1);
   }

   public StorageType getStorageType() {
      return this.connector.storageType;
   }

   public boolean supportsBatchUpdates() {
      return this.connector.supportsBatchUpdates;
   }

   public void handleSqlException(Exception var1) {
      String var2 = var1.getMessage();
      if (var2 != null && var2.startsWith("Access denied for use '")) {
         this.connector
            .getLogger()
            .warning(
               "SQL possibly doesn't work because you are missing either of the following permissions for the database: ALTER, ALTER_ROUTINE, CREATE, CREATE_ROUTINE, CREATE_TEMPORARY_TABLES, DELETE, EXECUTE, INDEX, INSERT, SELECT, UPDATE"
            );
      }

      var1.printStackTrace();
   }

   public ObjectLockageController<UUID> getLockController() {
      return this.connector.getSqlGenericHandler().lockController;
   }

   public void acquirePlayerLock(UUID var1, Consumer<Boolean> var2) {
      if (Bukkit.getPlayer(var1) == null) {
         this.executeAsync(() -> var2.accept(this.isInstantSyncActive()));
      } else {
         this.getLockController().lock(var1, () -> this.executeAsync(() -> var2.accept(true)));
      }
   }

   public void retryOnProcedureError(ThrowingRunnable var1) { try {
      byte var2 = 5;
      short var3 = 50;

      while (true) {
         try {
            var1.run();
            return;
         } catch (Exception var6) {
            if (--var2 == 0) {
               throw new SQLSyntaxErrorException("Even failed with multiple attempts", var6);
            }

            String var5 = var6.getMessage();
            if (var5 == null || !var5.contains("PROCEDURE") || !var5.contains("does not exist") && !var5.contains("already exists")) {
               throw var6;
            }

            Thread.sleep(var3);
            var3 = (short)(var3 * 2);
         }
      }
    } catch (Throwable _st) { throw AbstractSQLHandler._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
