package de.marcely.bedwars.storage.player;

import de.marcely.bedwars.arena.regen.world.DeltaSaveTransaction.Snapshot;
import de.marcely.bedwars.storage.StorageConnector.Category;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import org.bukkit.OfflinePlayer;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.FastUtil;

public abstract class AbstractPlayerDataService<D extends AbstractPlayerData<D, V>, V> {
   private final Map<UUID, Queue<Consumer<D>>> pendingLoads = new ConcurrentHashMap<>();

   public abstract D createEmpty(UUID var1, boolean var2);

   protected abstract D createFromMap(UUID var1, boolean var2, Map<String, V> var3);

   protected abstract Registry<UUID, D> getCacheRegistry();

   protected abstract void saveData(D var1, @Nullable Runnable var2);

   protected abstract void saveAllData(Collection<D> var1, @Nullable Runnable var2);

   protected abstract void loadData(UUID var1, PlayerDataCallback<D> var2);

   protected Collection<String> getProtectedKeys() {
      return Collections.emptyList();
   }

   protected void onDataLoaded(D var1) {
   }

   public void saveIfDirty(UUID var1) {
      Optional var2 = this.getCacheRegistry().remove(var1);
      if (var2.isPresent() && ((AbstractPlayerData)var2.get()).dirty) {
         ((AbstractPlayerData)var2.get()).save();
      }
   }

   public void unloadAllCached() {
      this.unloadAllCached((IntConsumer)null);
   }

   public void unloadAllCached(@Nullable IntConsumer var1) {
      Service.storageConnector.executeAsync(() -> {
         int var2 = this.getCacheRegistry().size();
         this.saveAllDirty(() -> {
            if (var1 != null) {
               var1.accept(var2);
            }
         });
         this.getCacheRegistry().clear();
      });
   }

   public void saveAllDirty() {
      this.saveAllDirty(null);
   }

   public void saveAllDirty(@Nullable Runnable var1) {
      Set<D> var2 = this.getCacheRegistry().getValues().stream().filter(var0 -> var0.dirty && !var0.readOnly).collect(FastUtil.toSetCollector());
      var2.forEach(var0 -> var0.dirty = false);
      if (!var2.isEmpty()) {
         this.saveAllData(var2, var1);
      } else if (var1 != null) {
         var1.run();
      }
   }

   public Optional<D> getCached(OfflinePlayer var1) {
      return this.getCacheRegistry().get(var1.getUniqueId());
   }

   public Optional<D> getCached(UUID var1) {
      return this.getCacheRegistry().get(var1);
   }

   public void getOrLoadSync(OfflinePlayer var1, Consumer<D> var2) {
      this.getOrLoad(var1.getUniqueId(), Service.synchronizer.wrapConsumer(var2));
   }

   public void getOrLoad(OfflinePlayer var1, Consumer<D> var2) {
      this.getOrLoad(var1.getUniqueId(), var2);
   }

   public void getOrLoadSync(UUID var1, Consumer<D> var2) {
      this.getOrLoad(var1, Service.synchronizer.wrapConsumer(var2));
   }

   public void getOrLoad(UUID var1, Consumer<D> var2) {
      Optional<D> var3 = this.getCacheRegistry().get(var1);
      if (var3.isPresent()) {
         var2.accept(var3.get());
      } else {
         AtomicBoolean var4 = new AtomicBoolean(false);
         this.pendingLoads.compute(var1, (var2x, var3x) -> {
            if (var3x == null) {
               var3x = new ConcurrentLinkedQueue<>();
               var4.set(true);
            }

            var3x.add(var2);
            return var3x;
         });
         if (var4.get()) {
            this.loadData(var1, (var2x, var3x) -> {
               if (var2x == null) {
                  var2x = this.createEmpty(var1, var3x);
               }

               if (var3x && !var2x.readOnly) {
                  var2x = this.createFromMap(var1, true, var2x.entries);
               }

               this.prepareData((D)var2x);
               this.getCacheRegistry().put(var1, var2x);
               this.onDataLoaded((D)var2x);
               Queue<Consumer<D>> var4x = this.pendingLoads.remove(var1);
               if (var4x != null) {
                  for (Consumer<D> var6 : var4x) {
                     try {
                        var6.accept(var2x);
                     } catch (Throwable var8) {
                        var8.printStackTrace();
                     }
                  }
               }
            });
         }
      }
   }

   public void prepareData(D var1) {
      if (RemoteAPI.get().isPerformingPlayerMigration()) {
         var1.setReadOnly(true);
      }

      if (Service.storageConnector.getCategory() == Category.SQL) {
         var1.deltaTransaction = Snapshot.snapshotExcluding(var1, this.getProtectedKeys());
      }
   }

   public void validateKey(String var1) {
      byte[] var2 = var1.getBytes();
      if (var2.length > 50) {
         throw new IllegalStateException("Key is longer than allowed (" + var2.length + "/50)");
      }

      if (!var1.matches("^([a-z_0-9:_])*$")) {
         throw new IllegalStateException("Key contains illegal characters");
      }
   }
}
