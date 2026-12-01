package de.marcely.bedwars.storage.sql;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.sql.Connection;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import de.marcely.bedwars.arena.regen.world.DeltaSaveTransaction;
import de.marcely.bedwars.storage.player.AbstractPlayerData;
import de.marcely.bedwars.util.collection.Pool;

public abstract class AbstractSQLPlayerHandler<D extends AbstractPlayerData<?, V>, V, T extends DeltaSaveTransaction<V>> extends AbstractSQLHandler {
   protected final Pool<T> transactionPool;

   public AbstractSQLPlayerHandler(SQLStorage var1, Supplier<T> var2) {
      super(var1);
      this.transactionPool = new Pool(var2);
   }

   protected Map<String, V> snapshotEntries(D var1) {
      return new HashMap<>(var1.getEntries());
   }

   public void save(D var1, @Nullable Runnable var2) {
      this.executeAsync(() -> {
         T var3 = this.transactionPool.acquire();

         try {
            var3.collectChanges(var1, this.snapshotEntries((D)var1));
            if (!var3.isEmpty()) {
               Connection var4 = this.getConnection();

               try {
                  var3.execute(var4, this.supportsBatchUpdates());
               } catch (Throwable var13) {
                  if (var4 != null) {
                     try {
                        var4.close();
                     } catch (Throwable var12) {
                        var13.addSuppressed(var12);
                     }
                  }

                  throw var13;
               }

               if (var4 != null) {
                  var4.close();
               }

               return;
            }
         } catch (Exception var14) {
            this.handleSqlException(var14);
            return;
         } finally {
            this.transactionPool.release(var3);
            if (var2 != null) {
               var2.run();
            }
         }
      });
   }

   public void saveSync(D var1, Connection var2) {
      T var3 = this.transactionPool.acquire();

      try {
         var3.collectChanges(var1, this.snapshotEntries((D)var1));
         var3.execute(var2, this.supportsBatchUpdates());
      } finally {
         this.transactionPool.release(var3);
      }
   }

   public void saveAll(Collection<D> var1, @Nullable Runnable var2) {
      if (var1.isEmpty()) {
         if (var2 != null) {
            var2.run();
         }
      } else {
         this.executeAsync(() -> {
            T var3 = this.transactionPool.acquire();

            try {
               for (AbstractPlayerData var5 : var1) {
                  var3.collectChanges(var5, this.snapshotEntries((D)var5));
               }

               if (!var3.isEmpty()) {
                  Connection var16 = this.getConnection();

                  try {
                     var3.execute(var16, this.supportsBatchUpdates());
                  } catch (Throwable var13) {
                     if (var16 != null) {
                        try {
                           var16.close();
                        } catch (Throwable var12) {
                           var13.addSuppressed(var12);
                        }
                     }

                     throw var13;
                  }

                  if (var16 != null) {
                     var16.close();
                  }

                  return;
               }
            } catch (Exception var14) {
               this.handleSqlException(var14);
               return;
            } finally {
               this.transactionPool.release(var3);
               if (var2 != null) {
                  var2.run();
               }
            }
         });
      }
   }
}
