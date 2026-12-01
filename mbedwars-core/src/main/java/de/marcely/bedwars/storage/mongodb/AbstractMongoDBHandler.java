package de.marcely.bedwars.storage.mongodb;

import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.util.collection.ObjectLockageController;
import de.marcely.bedwars.libraries.com.mongodb.client.MongoCollection;
import de.marcely.bedwars.libraries.org.bson.Document;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Bukkit;

abstract class AbstractMongoDBHandler extends AbstractStorageHandler<MongoDBStorage> {
   AbstractMongoDBHandler(MongoDBStorage var1) {
      super(var1);
   }

   MongoCollection<Document> nu() {
      return this.connector.ZI;
   }

   ObjectLockageController<UUID> nv() {
      return this.connector.nx().ZB;
   }

   void d(UUID var1, Consumer<Boolean> var2) {
      if (Bukkit.getPlayer(var1) == null) {
         this.executeAsync(() -> var2.accept(this.isInstantSyncActive()));
      } else {
         this.nv().lock(var1, () -> this.executeAsync(() -> var2.accept(true)));
      }
   }
}
