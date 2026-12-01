package de.marcely.bedwars.storage.migration;

import com.andrei1058.bedwars.BedWars;
import com.andrei1058.bedwars.database.Database;
import com.andrei1058.bedwars.database.MySQL;
import com.andrei1058.bedwars.database.SQLite;
import de.marcely.bedwars.api.MigrationProcess.Origin;
import de.marcely.bedwars.tools.ThrowingSupplier;
import java.sql.Connection;
import java.util.concurrent.atomic.AtomicReference;
import javax.sql.DataSource;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.ReflectionUtil;

public final class Bedwars1058Migration extends BaseBedwars1058Migration {
   public Origin getOrigin() {
      return Origin.BEDWARS1058;
   }

   @Override
   public String getPluginName() {
      return "BedWars1058";
   }

   @Override
   protected Connection openDatabaseConnection() { try {
      Database var1 = BedWars.getRemoteDatabase();
      if (!(var1 instanceof MySQL) && !(var1 instanceof SQLite)) {
         this.getLogger().warning("Failed to inject into the plugin's database as we couldn't identify its type");
         return null;
      }

      ThrowingSupplier var2 = () -> {
         if (var1 instanceof MySQL) {
            DataSource var2x = (DataSource)ReflectionUtil.getDeclaredFieldValue(MySQL.class, "dataSource", var1);
            if (var2x == null) {
               if (!((MySQL)var1).connect()) {
                  return null;
               }

               var1.init();
            }

            return var2x.getConnection();
         } else if (var1 instanceof SQLite) {
            AtomicReference var1x = new AtomicReference();
            Service.synchronizer.runOnMainThreadAndWait(() -> {
               try {
                  ReflectionUtil.getDeclaredMethod(SQLite.class, "checkConnection", new Class[0]).invoke(var1);
                  var1x.set((Connection)ReflectionUtil.getDeclaredFieldValue(SQLite.class, "connection", var1));
               } catch (Exception var3x) {
                  var3x.printStackTrace();
               }
            });
            return (Connection)var1x.get();
         } else {
            return null;
         }
      };
      Connection var3 = (Connection)var2.get();
      if (var3 == null || var3.isClosed()) {
         this.getLogger().info("Obtained its database handler, but it's not connected. Trying to connect ourselves...");
         var1.init();
         var3 = (Connection)var2.get();
         if (var3 == null || var3.isClosed()) {
            this.getLogger().warning("We tried to connect with the database of the plugin, but failed.");
            return null;
         }
      }

      return var3;
    } catch (Throwable _st) { throw Bedwars1058Migration._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
