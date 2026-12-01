package de.marcely.bedwars.storage.mongodb;

import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.storage.player.PlayerDataCallback;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.api.player.AttributeChangeCause;
import de.marcely.bedwars.libraries.com.mongodb.BasicDBObject;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Filters;
import de.marcely.bedwars.libraries.com.mongodb.client.model.UpdateOneModel;
import de.marcely.bedwars.libraries.com.mongodb.client.model.UpdateOptions;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Updates;
import de.marcely.bedwars.libraries.org.bson.Document;
import de.marcely.bedwars.libraries.org.bson.conversions.Bson;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

final class MongoDBHandlerProperties extends AbstractMongoDBHandler implements AbstractStorageHandler.PropertiesHandler {
   MongoDBHandlerProperties(MongoDBStorage var1) {
      super(var1);
   }

   @Override
   public void loadProperties(UUID var1, PlayerDataCallback<PlayerProperties> var2) {
      this.d(var1, var3 -> {
         PlayerProperties var4 = null;
         boolean var5 = false;

         try {
            Document var6 = (Document)this.nu().find(Filters.eq("uuid", var1.toString())).first();
            if (var6 != null) {
               var4 = this.b(var6, var1, !var3);
               return;
            }
         } catch (Throwable var10) {
            var10.printStackTrace();
            var5 = true;
            return;
         } finally {
            var2.onDataLoad(var4, var5 || !var3);
         }
      });
   }

   PlayerProperties b(Document var1, @Nullable UUID var2, boolean var3) {
      if (var2 == null) {
         var2 = UUID.fromString(var1.getString("uuid"));
      }

      Document var4 = (Document)var1.get("properties", Document.class);
      PlayerProperties var5 = Service.playerPropertiesStorage.newProperties(var2, var3);
      if (var4 == null) {
         return var5;
      }

      for (String var7 : var4.keySet()) {
         String var8 = var4.getString(var7);
         var5.set(var7, var8, AttributeChangeCause.INITIALIZATION);
      }

      return var5;
   }

   @Override
   public void saveProperties(PlayerProperties var1, @Nullable Runnable var2) {
      this.executeAsync(
         () -> {
            try {
               Bson var3 = Updates.combine(
                  var1.getStoredKeys().stream().map(var1xx -> new BasicDBObject(var1xx, var1.get(var1xx).get())).collect(Collectors.toList())
               );
               this.nu().updateOne(Filters.eq("uuid", var1.getPlayerUUID().toString()), Updates.set("properties", var3), new UpdateOptions().upsert(true));
            } catch (Throwable var7) {
               var7.printStackTrace();
            } finally {
               if (var2 != null) {
                  var2.run();
               }
            }
         }
      );
   }

   @Override
   public void saveAllProperties(Collection<PlayerProperties> var1, @Nullable Runnable var2) {
      if (var1.isEmpty()) {
         if (var2 != null) {
            var2.run();
         }
      } else {
         this.executeAsync(
            () -> {
               try {
                  List var3 = var1.stream()
                     .map(
                        var0 -> {
                           Bson var1xx = Updates.combine(
                              var0.getStoredKeys().stream().map(var1xxx -> new BasicDBObject(var1xxx, var0.get(var1xxx).get())).collect(Collectors.toList())
                           );
                           return new UpdateOneModel(
                              Filters.eq("uuid", var0.getPlayerUUID().toString()), Updates.set("properties", var1xx), new UpdateOptions().upsert(true)
                           );
                        }
                     )
                     .collect(Collectors.toList());
                  this.nu().bulkWrite(var3);
               } catch (Throwable var7) {
                  var7.printStackTrace();
               } finally {
                  if (var2 != null) {
                     var2.run();
                  }
               }
            }
         );
      }
   }
}
