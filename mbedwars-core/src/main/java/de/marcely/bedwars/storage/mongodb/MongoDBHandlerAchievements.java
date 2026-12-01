package de.marcely.bedwars.storage.mongodb;

import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.arena.stats.PlayerAchievements;
import de.marcely.bedwars.storage.player.PlayerDataCallback;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.libraries.com.mongodb.BasicDBObject;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Filters;
import de.marcely.bedwars.libraries.com.mongodb.client.model.UpdateOneModel;
import de.marcely.bedwars.libraries.com.mongodb.client.model.UpdateOptions;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Updates;
import de.marcely.bedwars.libraries.org.bson.Document;
import de.marcely.bedwars.libraries.org.bson.conversions.Bson;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

final class MongoDBHandlerAchievements extends AbstractMongoDBHandler implements AbstractStorageHandler.AchievementsHandler {
   MongoDBHandlerAchievements(MongoDBStorage var1) {
      super(var1);
   }

   @Override
   public void loadAchievements(UUID var1, PlayerDataCallback<PlayerAchievements> var2) {
      this.d(var1, var3 -> {
         PlayerAchievements var4 = null;
         boolean var5 = false;

         try {
            Document var6 = (Document)this.nu().find(Filters.eq("uuid", var1.toString())).first();
            if (var6 != null) {
               var4 = this.a(var6, var1, !var3);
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

   private PlayerAchievements a(Document var1, @Nullable UUID var2, boolean var3) {
      if (var2 == null) {
         var2 = UUID.fromString(var1.getString("uuid"));
      }

      Document var4 = (Document)var1.get("earned-achievements", Document.class);
      PlayerAchievements var5 = Service.playerAchievementsStorage.newAchievements(var2, var3);
      if (var4 == null) {
         return var5;
      }

      for (String var7 : var4.keySet()) {
         Object var8 = var4.get(var7);
         OffsetDateTime var9;
         if (var8 instanceof String) {
            var9 = DateTimeFormatter.ISO_OFFSET_DATE_TIME.parse((String)var8, OffsetDateTime::from);
         } else {
            var9 = ((Date)var8).toInstant().atOffset(OffsetDateTime.now().getOffset());
         }

         var5.earnById(var7, true, true);
         var5.setEarnDateById(var7, var9);
      }

      var5.setDirty(false);
      return var5;
   }

   @Override
   public void saveAchievements(PlayerAchievements var1, @Nullable Runnable var2) {
      this.executeAsync(
         () -> {
            try {
               Bson var3 = Updates.combine(
                  var1.getEarnedMap()
                     .entrySet()
                     .stream()
                     .map(var0 -> new BasicDBObject((String)var0.getKey(), DateTimeFormatter.ISO_OFFSET_DATE_TIME.format((TemporalAccessor)var0.getValue())))
                     .collect(Collectors.toList())
               );
               this.nu()
                  .updateOne(Filters.eq("uuid", var1.getPlayerUUID().toString()), Updates.set("earned-achievements", var3), new UpdateOptions().upsert(true));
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
   public void saveAllAchievements(Collection<PlayerAchievements> var1, @Nullable Runnable var2) {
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
                              var0.getEarnedMap()
                                 .entrySet()
                                 .stream()
                                 .map(
                                    var0x -> new BasicDBObject(
                                       (String)var0x.getKey(), DateTimeFormatter.ISO_OFFSET_DATE_TIME.format((TemporalAccessor)var0x.getValue())
                                    )
                                 )
                                 .collect(Collectors.toList())
                           );
                           return new UpdateOneModel(
                              Filters.eq("uuid", var0.getPlayerUUID().toString()), Updates.set("earned-achievements", var1xx), new UpdateOptions().upsert(true)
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
