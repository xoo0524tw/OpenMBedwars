package de.marcely.bedwars.storage.mongodb;

import de.marcely.bedwars.storage.AbstractStorageHandler;
import de.marcely.bedwars.util.collection.ObjectLockageController;
import de.marcely.bedwars.libraries.com.mongodb.client.MongoCursor;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Filters;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Projections;
import de.marcely.bedwars.libraries.com.mongodb.client.model.UpdateOptions;
import de.marcely.bedwars.libraries.com.mongodb.client.model.Updates;
import de.marcely.bedwars.libraries.org.bson.Document;
import de.marcely.bedwars.libraries.org.bson.conversions.Bson;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CloseableIterator;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Bukkit;

final class MongoDBHandlerGeneric extends AbstractMongoDBHandler implements AbstractStorageHandler.GenericHandler {
   final ObjectLockageController<UUID> ZB;

   MongoDBHandlerGeneric(MongoDBStorage var1, @Nullable String var2) {
      super(var1);
      this.ZB = this.by(var2);
   }

   private ObjectLockageController<UUID> by(@Nullable String var1) {
      if (var1 == null) {
         var1 = ObjectLockageController.generateLockId();
      }

      return new ObjectLockageController<UUID>(this::executeAsync, var1) {
         protected boolean x(UUID var1) {
            try {
               Document var2 = (Document)MongoDBHandlerGeneric.this.nu().find(Filters.eq("uuid", var1.toString())).first();
               if (var2 == null) {
                  return false;
               }

               String var3 = var2.getString("lockedByServer");
               return var3 != null && !var3.equals(this.getReason());
            } catch (Throwable var4) {
               var4.printStackTrace();
               return true;
            }
         }

         protected void h(UUID var1, boolean var2) {
            try {
               MongoDBHandlerGeneric.this.nu()
                  .updateOne(
                     Filters.eq("uuid", var1.toString()),
                     var2 ? Updates.set("lockedByServer", this.getReason()) : Updates.unset("lockedByServer"),
                     new UpdateOptions().upsert(true)
                  );
            } catch (Throwable var4) {
               var4.printStackTrace();
            }
         }

         protected boolean y(UUID var1) {
            return Bukkit.getPlayer(var1) != null;
         }

         @Override
         public boolean isValid(UUID var1) {
            return this.y(var1);
         }

         @Override
         protected void onLockStateChange(UUID var1, boolean var2) {
            this.h(var1, var2);
         }

         @Override
         protected boolean shouldDelayLock(UUID var1) {
            return this.x(var1);
         }
      };
   }

   @Override
   public CloseableIterator<UUID> iteratePlayerUuids() {
      final MongoCursor var1 = this.nu().find().projection(Projections.include(new String[]{"uuid"})).iterator();
      return new CloseableIterator<UUID>() {
         UUID Zk = null;
         boolean closed = false;

         public void close() {
            var1.close();
            this.closed = true;
         }

         public boolean hasNext() {
            if (this.closed) {
               throw new IllegalStateException("Iterator has been closed");
            }

            if (this.Zk != null) {
               return true;
            }

            while (var1.hasNext()) {
               try {
                  this.Zk = UUID.fromString(((Document)var1.next()).getString("uuid"));
                  return true;
               } catch (Exception var2) {
                  var2.printStackTrace();
               }
            }

            return false;
         }

         public UUID nm() {
            if (this.closed) {
               throw new IllegalStateException("Iterator has been closed");
            }

            if (this.Zk == null && !this.hasNext()) {
               throw new NoSuchElementException();
            }

            UUID var1x = this.Zk;
            this.Zk = null;
            return var1x;
         }

         @Override
         public UUID next() {
            return this.nm();
         }
      };
   }

   @Override
   public void countPlayers(Consumer<Integer> var1) {
      this.executeAsync(() -> {
         int var2 = 0;

         try {
            var2 = (int)this.nu().estimatedDocumentCount();
         } catch (Throwable var7) {
            var7.printStackTrace();
         } finally {
            if (var1 != null) {
               var1.accept(var2);
            }
         }
      });
   }

   @Override
   public void findUuidByUsername(String var1, Consumer<Optional<UUID>> var2) {
      this.executeAsync(
         () -> {
            UUID var3 = null;

            try {
               Document var4 = (Document)this.nu()
                  .find(Filters.eq("properties.bedwars:username", var1))
                  .projection(Projections.fields(new Bson[]{Projections.include(new String[]{"uuid"})}))
                  .first();
               if (var4 != null) {
                  var3 = UUID.fromString(var4.getString("uuid"));
                  return;
               }
            } catch (Throwable var8) {
               var8.printStackTrace();
               return;
            } finally {
               var2.accept(Optional.ofNullable(var3));
            }
         }
      );
   }

   @Override
   public void unlockPlayer(UUID var1) {
      this.executeAsync(() -> this.ZB.unlock(var1));
   }

   @Override
   public void releaseAllLocks() {
      this.executeAsync(() -> {
         try {
            this.nu().updateMany(Filters.eq("lockedByServer", this.ZB.getReason()), Updates.unset("lockedByServer"));
         } catch (Throwable var2) {
            var2.printStackTrace();
         }
      });
   }

   @Override
   public void releaseServerLocks(String var1) {
      this.ZB.setReason(var1);
   }

   @Override
   public void purgePlayer(UUID var1, boolean var2, boolean var3, boolean var4, @Nullable Consumer<Boolean> var5) {
      this.executeAsync(() -> {
         boolean var6 = false;

         try {
            ArrayList var7 = new ArrayList(3);
            if (var2) {
               var7.add(Updates.unset("stats"));
            }

            if (var3) {
               var7.add(Updates.unset("achievements"));
            }

            if (var4) {
               var7.add(Updates.unset("properties"));
            }

            if (!var7.isEmpty()) {
               this.nu().updateOne(Filters.eq("uuid", var1.toString()), Updates.combine(var7));
            }

            var6 = true;
         } catch (Throwable var11) {
            var11.printStackTrace();
         } finally {
            if (var5 != null) {
               var5.accept(var6);
            }
         }
      });
   }

   @Override
   public void purgeAll(boolean var1, boolean var2, boolean var3, @Nullable Set<String> var4, @Nullable Consumer<Boolean> var5) {
      this.executeAsync(() -> {
         boolean var6 = false;

         try {
            ArrayList var7 = new ArrayList(3);
            if (var1) {
               if (var4 == null) {
                  var7.add(Updates.unset("stats"));
               } else {
                  for (String var9 : var4) {
                     var7.add(Updates.unset("stats." + var9));
                  }
               }
            }

            if (var2) {
               var7.add(Updates.unset("achievements"));
            }

            if (var3) {
               var7.add(Updates.unset("properties"));
            }

            if (!var7.isEmpty()) {
               this.nu().updateMany(Filters.empty(), Updates.combine(var7));
            }

            var6 = true;
         } catch (Throwable var13) {
            var13.printStackTrace();
         } finally {
            if (var5 != null) {
               var5.accept(var6);
            }
         }
      });
   }
}
