package de.marcely.bedwars.storage.mongodb;

import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.storage.player.PlayerDataCallback;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.api.player.AttributeChangeCause;
import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.libraries.com.mongodb.BasicDBObject;
import de.marcely.bedwars.libraries.com.mongodb.client.MongoCursor;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Aggregates;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Facet;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Filters;
import de.marcely.bedwars.libraries.com.mongodb.client.model.IndexOptions;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Indexes;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Projections;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Sorts;
import de.marcely.bedwars.libraries.com.mongodb.client.model.UpdateOneModel;
import de.marcely.bedwars.libraries.com.mongodb.client.model.UpdateOptions;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Updates;
import de.marcely.bedwars.libraries.com.mongodb.client.model.WindowOutputField;
import de.marcely.bedwars.libraries.com.mongodb.client.model.WindowOutputFields;
import de.marcely.bedwars.libraries.org.bson.Document;
import de.marcely.bedwars.libraries.org.bson.conversions.Bson;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.stream.Collectors;

final class MongoDBHandlerStats extends AbstractMongoDBHandler implements AbstractStorageHandler.StatsHandler {
   private final Set<String> ZF = FastUtil.newObjectSet();

   MongoDBHandlerStats(MongoDBStorage var1) {
      super(var1);
   }

   @Override
   public void loadStats(Either<UUID, String> var1, PlayerDataCallback<PlayerStats> var2) {
      Consumer<Boolean> var3 = var3x -> {
         PlayerStats var4 = null;
         boolean var5 = false;

         try {
            UUID var6 = null;
            Document var7 = null;
            Bson var8 = null;
            if (var1.hasLeft()) {
               var6 = (UUID)var1.left();
               var8 = Filters.eq("uuid", var6.toString());
            } else {
               var8 = Filters.eq("properties.bedwars:username", (String)var1.right());
            }

            var7 = this.a(var8, ConfigValue.ranking_sortation);
            if (var7 == null) {
               if (var6 != null) {
                  var4 = Service.playerStatsStorage.newStats(var6, !var3x);
                  var4.set("bedwars:cache_rank", this.nu().estimatedDocumentCount() + 1L, AttributeChangeCause.INITIALIZATION);
               }
            } else {
               var4 = this.c(var7, var6, !var3x);
               int var9 = var7.getInteger("rank");
               var4.set("bedwars:cache_rank", var9, AttributeChangeCause.INITIALIZATION);
            }
         } catch (Throwable var13) {
            var13.printStackTrace();
            var5 = true;
         } finally {
            var2.onDataLoad(var4, var5 || !var3x);
         }
      };
      if (var1.hasLeft()) {
         this.d((UUID)var1.left(), var3);
      } else {
         this.executeAsync(() -> var3.accept(false));
      }
   }

   PlayerStats c(Document var1, @Nullable UUID var2, boolean var3) {
      if (var2 == null) {
         var2 = UUID.fromString(var1.getString("uuid"));
      }

      Document var4 = (Document)var1.get("stats", Document.class);
      PlayerStats var5 = Service.playerStatsStorage.newStats(var2, var3);
      if (var4 == null) {
         return var5;
      }

      for (String var7 : var4.keySet()) {
         Number var8 = (Number)var4.get(var7, Number.class);
         var5.set(var7, var8, AttributeChangeCause.INITIALIZATION);
      }

      return var5;
   }

   @Nullable
   private Document a(Bson var1, PlayerStatSet var2) {
      Document var3 = (Document)this.nu().find(var1).first();
      if (var3 == null) {
         return null;
      }

      String var4 = "stats." + var2.getId();
      this.bz(var4);
      Document var5 = (Document)this.nu()
         .aggregate(
            Arrays.asList(
               Aggregates.match(Filters.exists(var4)),
               Aggregates.facet(
                  new Facet[]{
                     new Facet("count", new Bson[]{Aggregates.count()}),
                     new Facet(
                        "user",
                        Arrays.asList(
                           Aggregates.setWindowFields(null, Sorts.descending(new String[]{var4}), WindowOutputFields.rank("rank"), new WindowOutputField[0]),
                           Aggregates.match(var1),
                           Aggregates.limit(1),
                           Aggregates.project(Projections.include(new String[]{"rank"}))
                        )
                     )
                  }
               )
            )
         )
         .first();
      List var6 = var5.getList("user", Document.class);
      if (var6 != null && !var6.isEmpty()) {
         var3.put("rank", ((Document)var6.get(0)).get("rank"));
      } else {
         List var7 = var5.getList("count", Document.class);
         if (var7 != null && !var7.isEmpty()) {
            var3.put("rank", ((Document)var7.get(0)).getInteger("count") + 1);
         } else {
            var3.put("rank", 1);
         }
      }

      return var3;
   }

   private void bz(String var1) {
      if (this.ZF.add(var1)) {
         this.nu().createIndex(Indexes.descending(new String[]{var1}), new IndexOptions().partialFilterExpression(Filters.exists(var1)));
      }
   }

   private Bson l(PlayerStats var1) {
      HashMap<String, Number> var2 = new HashMap<>(var1.getEntries());

      for (PlayerStatSet var4 : Registry.PLAYER_STAT_SET.getValues()) {
         Number var5 = var4.getValue(var1);
         if (!Util.isZero(var5)) {
            var2.put(var4.getId(), var5);
         }
      }

      var2.keySet().removeAll(de.marcely.bedwars.arena.stats.PlayerStats.PlayerStatsService.PROTECTED_KEYS);
      ArrayList<BasicDBObject> var7 = new ArrayList<>(var2.size());

      for (Entry<String, Number> var9 : var2.entrySet()) {
         Number var6 = var9.getValue();
         if (!var6.getClass().getName().startsWith("java")) {
            if (var6.doubleValue() % 1.0 == 0.0) {
               var6 = var6.longValue();
            } else {
               var6 = var6.doubleValue();
            }
         }

         if (var6.doubleValue() != 0.0) {
            var7.add(new BasicDBObject((String)var9.getKey(), var6));
         }
      }

      return Updates.combine(var7);
   }

   @Override
   public void saveStats(PlayerStats var1, @Nullable Runnable var2) {
      this.executeAsync(() -> {
         try {
            Bson var3 = this.l(var1);
            this.nu().updateOne(Filters.eq("uuid", var1.getPlayerUUID().toString()), Updates.set("stats", var3), new UpdateOptions().upsert(true));
         } catch (Throwable var7) {
            var7.printStackTrace();
         } finally {
            if (var2 != null) {
               var2.run();
            }
         }
      });
   }

   @Override
   public void saveAllStats(Collection<PlayerStats> var1, @Nullable Runnable var2) {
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
                        var1xx -> {
                           Bson var2xx = this.l(var1xx);
                           return new UpdateOneModel(
                              Filters.eq("uuid", var1xx.getPlayerUUID().toString()), Updates.set("stats", var2xx), new UpdateOptions().upsert(true)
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

   @Override
   public void fetchLeaderboard(PlayerStatSet var1, int var2, int var3, Consumer<Entry<PlayerStats, PlayerProperties>[]> var4) {
      this.executeAsync(() -> {
         if (var3 == 0) {
            var4.accept(new Entry[0]);
         } else {
            Entry[] var5 = new Entry[var3];
            String var6 = "stats." + var1.getId();

            try {
               this.bz(var6);
               MongoCursor var7 = this.nu().find().filter(Filters.exists(var6)).sort(Sorts.descending(new String[]{var6})).skip(var2).limit(var3).iterator();

               for (int var8 = 0; var8 < var3 && var7.hasNext(); var8++) {
                  Document var9 = (Document)var7.next();
                  PlayerStats var10 = this.c(var9, null, !this.isInstantSyncActive());
                  PlayerProperties var11 = this.connector.nA().b(var9, null, !this.isInstantSyncActive());
                  var10.set("bedwars:cache_rank", var8 + var2 + 1, AttributeChangeCause.INITIALIZATION);
                  var5[var8] = new SimpleEntry<>(var10, var11);
               }

               var7.close();
            } catch (Throwable var15) {
               var15.printStackTrace();
               Arrays.fill(var5, null);
            } finally {
               var4.accept(var5);
            }
         }
      });
   }

   @Override
   public void fetchLeaderboardPosition(UUID var1, PlayerStatSet var2, Consumer<Integer> var3) {
      this.executeAsync(() -> {
         int var4 = -1;

         try {
            Document var5 = this.a(Filters.eq("uuid", var1.toString()), var2);
            if (var5 != null) {
               var4 = var5.getInteger("rank");
            } else {
               var4 = (int)this.nu().estimatedDocumentCount() + 1;
            }
         } catch (Throwable var9) {
            var9.printStackTrace();
         } finally {
            var3.accept(var4);
         }
      });
   }
}
