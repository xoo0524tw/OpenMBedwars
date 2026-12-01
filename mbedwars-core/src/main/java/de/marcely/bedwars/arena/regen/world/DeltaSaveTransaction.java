package de.marcely.bedwars.arena.regen.world;

import de.marcely.bedwars.tools.Pair;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import lombok.Generated;
import de.marcely.bedwars.storage.player.AbstractPlayerData;

public abstract class DeltaSaveTransaction<V> implements de.marcely.bedwars.util.collection.Pool.Poolable {
   private final String upsertSql;
   private final String deleteSql;
   private final Collection<DeltaSaveTransaction.UpsertEntry<V>> upserts = new ArrayList<>();
   private final Collection<DeltaSaveTransaction.DeleteEntry> deletes = new ArrayList<>();

   protected DeltaSaveTransaction(String var1, String var2, String var3) {
      this.upsertSql = "INSERT INTO `" + var1 + "` VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE `" + var3 + "` = ?";
      this.deleteSql = "DELETE FROM `" + var1 + "` WHERE `player_uuid` = ? AND `" + var2 + "` = ?";
   }

   protected abstract void bindValue(V var1, PreparedStatement var2, int... var3);

   public void reset() {
      this.upserts.clear();
      this.deletes.clear();
   }

   protected boolean valuesEqual(V var1, V var2) {
      return var1.equals(var2);
   }

   public boolean isEmpty() {
      return this.upserts.isEmpty() && !this.deletes.isEmpty();
   }

   public void collectFromPlayerData(AbstractPlayerData<?, V> var1) {
      this.collectChanges(var1, new HashMap<>(var1.getEntries()));
   }

   public void collectChanges(AbstractPlayerData<?, V> var1, Map<String, V> var2) {
      UUID var3 = var1.getPlayerUUID();
      if (var1.getDeltaTransaction() != null) {
         Pair[] var4 = var1.getDeltaTransaction().entries;

         for (Pair var8 : var4) {
            String var9 = (String)var8.getKey();
            Object var10 = var2.remove(var9);
            if (var10 == null) {
               this.deletes.add(new DeltaSaveTransaction.DeleteEntry(var3, var9));
            } else {
               Object var11 = var8.getValue();
               if (!this.valuesEqual((V)var11, (V)var10)) {
                  this.upserts.add(new DeltaSaveTransaction.UpsertEntry<>(var3, var9, (V)var10));
               }
            }
         }
      }

      for (Entry var13 : var2.entrySet()) {
         this.upserts.add(new DeltaSaveTransaction.UpsertEntry<>(var3, (String)var13.getKey(), (V)var13.getValue()));
      }
   }

   public void execute(Connection var1, boolean var2) { try {
      try {
         var1.setAutoCommit(false);
         if (var2) {
            this.executeBatch(var1);
         } else {
            this.executeSequential(var1);
         }

         var1.commit();
      } finally {
         var1.setAutoCommit(true);
      }
    } catch (Throwable _st) { throw DeltaSaveTransaction._sneakyThrow(_st); } }

   private void executeBatch(Connection var1) { try {
      if (!this.upserts.isEmpty()) {
         PreparedStatement var2 = var1.prepareStatement(this.upsertSql);

         try {
            for (DeltaSaveTransaction.UpsertEntry var4 : this.upserts) {
               this.bindUpsert(var2, var4);
               var2.addBatch();
            }

            var2.executeBatch();
         } catch (Throwable var8) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var6) {
                  var8.addSuppressed(var6);
               }
            }

            throw var8;
         }

         if (var2 != null) {
            var2.close();
         }
      }

      if (!this.deletes.isEmpty()) {
         PreparedStatement var9 = var1.prepareStatement(this.deleteSql);

         try {
            for (DeltaSaveTransaction.DeleteEntry var11 : this.deletes) {
               this.bindDelete(var9, var11);
               var9.addBatch();
            }

            var9.executeBatch();
         } catch (Throwable var7) {
            if (var9 != null) {
               try {
                  var9.close();
               } catch (Throwable var5) {
                  var7.addSuppressed(var5);
               }
            }

            throw var7;
         }

         if (var9 != null) {
            var9.close();
         }
      }
    } catch (Throwable _st) { throw DeltaSaveTransaction._sneakyThrow(_st); } }

   private void executeSequential(Connection var1) { try {
      if (!this.upserts.isEmpty()) {
         PreparedStatement var2 = var1.prepareStatement(this.upsertSql);

         try {
            for (DeltaSaveTransaction.UpsertEntry var4 : this.upserts) {
               this.bindUpsert(var2, var4);
               var2.executeUpdate();
            }
         } catch (Throwable var8) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var6) {
                  var8.addSuppressed(var6);
               }
            }

            throw var8;
         }

         if (var2 != null) {
            var2.close();
         }
      }

      if (!this.deletes.isEmpty()) {
         PreparedStatement var9 = var1.prepareStatement(this.deleteSql);

         try {
            for (DeltaSaveTransaction.DeleteEntry var11 : this.deletes) {
               this.bindDelete(var9, var11);
               var9.executeUpdate();
            }
         } catch (Throwable var7) {
            if (var9 != null) {
               try {
                  var9.close();
               } catch (Throwable var5) {
                  var7.addSuppressed(var5);
               }
            }

            throw var7;
         }

         if (var9 != null) {
            var9.close();
         }
      }
    } catch (Throwable _st) { throw DeltaSaveTransaction._sneakyThrow(_st); } }

   private void bindUpsert(PreparedStatement var1, DeltaSaveTransaction.UpsertEntry<V> var2) { try {
      var1.setString(1, var2.playerUuid.toString());
      var1.setString(2, var2.key);
      this.bindValue(var2.value, var1, 3, 4);
    } catch (Throwable _st) { throw DeltaSaveTransaction._sneakyThrow(_st); } }

   private void bindDelete(PreparedStatement var1, DeltaSaveTransaction.DeleteEntry var2) { try {
      var1.setString(1, var2.playerUuid.toString());
      var1.setString(2, var2.key);
    } catch (Throwable _st) { throw DeltaSaveTransaction._sneakyThrow(_st); } }

   public static final class DeleteEntry {
      public final UUID playerUuid;
      public final String key;

      @Generated
      public DeleteEntry(UUID var1, String var2) {
         this.playerUuid = var1;
         this.key = var2;
      }
   }

   public static final class UpsertEntry<V> {
      public final UUID playerUuid;
      public final String key;
      public final V value;

      @Generated
      public UpsertEntry(UUID var1, String var2, V var3) {
         this.playerUuid = var1;
         this.key = var2;
         this.value = (V)var3;
      }
   }

   public static final class Snapshot<V> {
      private final Pair<String, V>[] entries;

      public static <V> DeltaSaveTransaction.Snapshot<V> snapshot(AbstractPlayerData<?, V> var0) {
         Map<String, V> var1 = var0.getEntries();
         return new DeltaSaveTransaction.Snapshot<>(var1.entrySet().stream().map(var0x -> new Pair<>(var0x.getKey(), var0x.getValue())).toArray(Pair[]::new));
      }

      public static <V> DeltaSaveTransaction.Snapshot<V> snapshotExcluding(AbstractPlayerData<?, V> var0, Collection<String> var1) {
         if (var1.isEmpty()) {
            return snapshot(var0);
         }

         Map<String, V> var2 = var0.getEntries();
         return new DeltaSaveTransaction.Snapshot<>(
            var2.entrySet()
               .stream()
               .map(var0x -> new Pair<>(var0x.getKey(), var0x.getValue()))
               .filter(var1x -> !var1.contains(var1x.getKey()))
               .toArray(Pair[]::new)
         );
      }

      @Generated
      private Snapshot(Pair<String, V>[] var1) {
         this.entries = var1;
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
