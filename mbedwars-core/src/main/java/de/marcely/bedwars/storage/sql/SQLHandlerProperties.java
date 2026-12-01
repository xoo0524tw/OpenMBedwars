package de.marcely.bedwars.storage.sql;

import de.marcely.bedwars.api.player.AttributeChangeCause;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Collection;
import java.util.UUID;
import de.marcely.bedwars.arena.regen.world.DeltaSaveTransaction;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.storage.player.PlayerDataCallback;

public final class SQLHandlerProperties extends AbstractSQLPlayerHandler<PlayerProperties, String, SQLHandlerProperties.PropertiesSaveTransaction> implements AbstractStorageHandler.PropertiesHandler {
   public SQLHandlerProperties(SQLStorage var1) {
      super(var1, SQLHandlerProperties.PropertiesSaveTransaction::new);
   }

   @Override
   public void saveProperties(PlayerProperties var1, @Nullable Runnable var2) {
      this.save(var1, var2);
   }

   @Override
   public void saveAllProperties(Collection<PlayerProperties> var1, @Nullable Runnable var2) {
      this.saveAll(var1, var2);
   }

   @Override
   public void loadProperties(UUID var1, PlayerDataCallback<PlayerProperties> var2) {
      this.acquirePlayerLock(var1, var3 -> {
         PlayerProperties var4 = null;
         boolean var5 = false;

         try {
            Connection var6 = this.getConnection();

            try {
               var4 = this.loadPropertiesSync(var1, var6, !var3);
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
            var2.onDataLoad(var4, var5 || !var3);
         }
      });
   }

   public PlayerProperties loadPropertiesSync(UUID var1, Connection var2, boolean var3) {
      try {
         PlayerProperties var4 = Service.playerPropertiesStorage.newProperties(var1, var3);
         PreparedStatement var5 = var2.prepareStatement(SQLQuery.PLAYER_PROPERTIES_GET.get("mbedwars_player_properties"));

         try {
            var5.setString(1, var1.toString());
            ResultSet var6 = var5.executeQuery();

            try {
               while (var6.next()) {
                  String var7 = var6.getString("id");
                  String var8 = var6.getString("value");
                  var4.set(var7, var8, AttributeChangeCause.INITIALIZATION);
               }
            } catch (Throwable var11) {
               if (var6 != null) {
                  try {
                     var6.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }
               }

               throw var11;
            }

            if (var6 != null) {
               var6.close();
            }
         } catch (Throwable var12) {
            if (var5 != null) {
               try {
                  var5.close();
               } catch (Throwable var9) {
                  var12.addSuppressed(var9);
               }
            }

            throw var12;
         }

         if (var5 != null) {
            var5.close();
         }

         return var4;
      } catch (Throwable _st) {
         throw SQLHandlerProperties._sneakyThrow(_st);
      }
   }

   public static final class PropertiesSaveTransaction extends DeltaSaveTransaction<String> {
      public PropertiesSaveTransaction() {
         super("mbedwars_player_properties", "id", "value");
      }

      protected void bindValue(String var1, PreparedStatement var2, int... var3) { try {
         for (int var7 : var3) {
            var2.setString(var7, var1);
         }
       } catch (Throwable _st) { throw SQLHandlerProperties._sneakyThrow(_st); } }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
