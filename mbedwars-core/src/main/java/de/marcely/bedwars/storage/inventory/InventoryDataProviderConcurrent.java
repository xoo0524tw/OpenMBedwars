package de.marcely.bedwars.storage.inventory;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.spectator.HubOption;
import de.marcely.bedwars.core.Service;

public final class InventoryDataProviderConcurrent extends InventoryDataProvider {
   private final InventoryDataProvider delegate;
   private final Map<UUID, InventoryDataProviderConcurrent.PendingSave> pendingSaves = new ConcurrentHashMap<>(2);

   @Override
   public InventoryData create(UUID var1) {
      return this.delegate.create(var1);
   }

   @Nullable
   @Override
   public InventoryData get(UUID var1) {
      InventoryDataProviderConcurrent.PendingSave var2 = this.pendingSaves.get(var1);
      return var2 != null ? var2.data : this.delegate.get(var1);
   }

   @Override
   public void save(InventoryData var1) {
      InventoryDataProviderConcurrent.PendingSave var2 = this.pendingSaves.get(var1.getId());
      if (var2 == null || !var2.updateIfPending(var1)) {
         final InventoryDataProviderConcurrent.PendingSave var2f = new InventoryDataProviderConcurrent.PendingSave(var1, false);
         InventoryDataProviderConcurrent.PendingSave var3 = this.pendingSaves.putIfAbsent(var1.getId(), var2f);
         if (var2f == var3) {
            Service.parallelFileIO.execute(() -> {
               try {
                  this.delegate.save(var2f.markSavingAndGet());
               } finally {
                  this.pendingSaves.remove(var1.getId(), var2f);
               }
            });
         }
      }
   }

   @Override
   public void restoreInventory(Player var1, HubOption var2, boolean var3) {
      this.delegate.restoreInventory(var1, var2, var3);
   }

   @Override
   public void backupInventory(Player var1, boolean var2) {
      this.delegate.backupInventory(var1, var2);
   }

   @Generated
   public InventoryDataProviderConcurrent(InventoryDataProvider var1) {
      this.delegate = var1;
   }

   public static final class PendingSave {
      private volatile InventoryData data;
      private volatile boolean saving;

      public synchronized boolean updateIfPending(InventoryData var1) {
         if (this.saving) {
            return false;
         }

         this.data = var1;
         this.saving = true;
         return true;
      }

      public synchronized InventoryData markSavingAndGet() {
         this.saving = true;
         return this.data;
      }

      @Generated
      public PendingSave(InventoryData var1, boolean var2) {
         this.data = var1;
         this.saving = var2;
      }
   }
}
