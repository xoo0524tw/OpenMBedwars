package de.marcely.bedwars.storage.mongodb;

import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.storage.StorageConnector;
import de.marcely.bedwars.storage.StorageInfo;
import de.marcely.bedwars.libraries.com.mongodb.BasicDBObject;
import de.marcely.bedwars.libraries.com.mongodb.ConnectionString;
import de.marcely.bedwars.libraries.com.mongodb.MongoClientSettings;
import de.marcely.bedwars.libraries.com.mongodb.MongoCredential;
import de.marcely.bedwars.libraries.com.mongodb.MongoClientSettings.Builder;
import de.marcely.bedwars.libraries.com.mongodb.client.MongoClient;
import de.marcely.bedwars.libraries.com.mongodb.client.MongoClients;
import de.marcely.bedwars.libraries.com.mongodb.client.MongoCollection;
import de.marcely.bedwars.libraries.com.mongodb.client.MongoDatabase;
import de.marcely.bedwars.libraries.com.mongodb.client.model.IndexOptions;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Indexes;
import de.marcely.bedwars.libraries.org.bson.Document;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.libraries.org.slf4j.LoggerFactory;
import java.util.concurrent.TimeUnit;
import lombok.Generated;

public final class MongoDBStorage extends StorageConnector {
   private final MongoClient ZG;
   private final MongoDatabase ZH;
   private boolean closed = false;
   MongoCollection<Document> ZI;
   private final MongoDBHandlerGeneric ZJ;
   private final MongoDBHandlerStats ZK = new MongoDBHandlerStats(this);
   private final MongoDBHandlerAchievements ZL = new MongoDBHandlerAchievements(this);
   private final MongoDBHandlerProperties ZM = new MongoDBHandlerProperties(this);

   public MongoDBStorage(MongoClient var1, String var2, @Nullable String var3) {
      this.ZG = var1;
      this.ZH = var1.getDatabase(var2);
      this.ZJ = new MongoDBHandlerGeneric(this, var3);
   }

   @Override
   public StorageConnector.Category getCategory() {
      return StorageConnector.Category.MONGO_DB;
   }

   @Override
   public boolean connect(boolean var1) {
      if (this.closed) {
         return false;
      }

      if (var1) {
         this.ZH.runCommand(new BasicDBObject("ping", "1"));
         return true;
      }

      this.ZI = this.ZH.getCollection("playerData");
      this.ZI.createIndex(Indexes.ascending(new String[]{"uuid"}), new IndexOptions().unique(true));
      this.ZI.createIndex(Indexes.ascending(new String[]{"lockedByServer"}));
      this.ZI.createIndex(Indexes.ascending(new String[]{"properties.bedwars:username"}));

      try {
         this.ZI.dropIndex(Indexes.ascending(new String[]{"stats.$**"}));
         this.ZI.dropIndex(Indexes.ascending(new String[]{"earned-achievements.$**"}));
         this.ZI.dropIndex(Indexes.ascending(new String[]{"properties.$**"}));
      } catch (Exception var3) {
      }

      return true;
   }

   @Override
   public boolean closeConnection() {
      if (this.closed) {
         return false;
      }

      this.ZG.close();
      return this.closed = true;
   }

   @Override
   public boolean isConnected() {
      return !this.closed && this.ZI != null;
   }

   static MongoDBStorage construct(StorageInfo var0, @Nullable String var1) { try {
      ReflectionUtil.getDeclaredField(LoggerFactory.class, "INITIALIZATION_STATE").set(null, ReflectionUtil.getDeclaredMethodOrNull(LoggerFactory.class, "NOP_FALLBACK_INITIALIZATION", null));
      Builder var2 = MongoClientSettings.builder()
         .applyToSslSettings(var1x -> var1x.enabled(var0.isUseSSL()))
         .applyConnectionString(new ConnectionString("mongodb://" + var0.getHost() + ":" + var0.getPort()))
         .applyToSocketSettings(var0x -> var0x.connectTimeout(10L, TimeUnit.SECONDS).readTimeout(10L, TimeUnit.SECONDS))
         .applyToClusterSettings(var0x -> var0x.serverSelectionTimeout(10L, TimeUnit.SECONDS))
         .applicationName("MBedwars v" + MBedwars.getVersion());
      if (var0.isAuthenticate()) {
         var2.credential(MongoCredential.createCredential(var0.getUsername(), var0.getAuthDatabase(), var0.getPassword().toCharArray()));
      }

      return new MongoDBStorage(MongoClients.create(var2.build()), var0.getDatabase(), var1);
    } catch (Throwable _st) { throw MongoDBStorage._sneakyThrow(_st); } }

   @Generated
   public MongoDBHandlerGeneric nx() {
      return this.ZJ;
   }

   @Generated
   public MongoDBHandlerStats ny() {
      return this.ZK;
   }

   @Generated
   public MongoDBHandlerAchievements nz() {
      return this.ZL;
   }

   @Generated
   public MongoDBHandlerProperties nA() {
      return this.ZM;
   }

   @Override
   public de.marcely.bedwars.storage.AbstractStorageHandler.StatsHandler getStatsHandler() {
      return this.ny();
   }

   @Override
   public de.marcely.bedwars.storage.AbstractStorageHandler.AchievementsHandler getAchievementsHandler() {
      return this.nz();
   }

   @Override
   public de.marcely.bedwars.storage.AbstractStorageHandler.PropertiesHandler getPropertiesHandler() {
      return this.nA();
   }

   @Override
   public de.marcely.bedwars.storage.AbstractStorageHandler.GenericHandler getGenericHandler() {
      return this.nx();
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
