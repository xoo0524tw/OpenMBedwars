package de.marcely.bedwars.storage.player;

import de.marcely.bedwars.arena.regen.world.DeltaSaveTransaction.Snapshot;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;

public abstract class AbstractPlayerData<D extends AbstractPlayerData<D, V>, V> {
   protected final UUID playerUuid;
   protected final Map<String, V> entries = new ConcurrentHashMap<>();
   protected boolean readOnly;
   protected volatile boolean dirty = false;
   protected Snapshot<V> deltaTransaction;

   protected AbstractPlayerData(UUID var1, boolean var2) {
      this.playerUuid = var1;
      this.readOnly = var2;
   }

   protected AbstractPlayerData(UUID var1, boolean var2, Map<String, V> var3) {
      this(var1, var2);
      this.entries.putAll(var3);
   }

   protected abstract AbstractPlayerDataService<D, V> getService();

   public Optional<V> remove(String var1) {
      Object var2 = this.entries.remove(var1);
      if (var2 == null) {
         return Optional.empty();
      }

      this.dirty = true;
      return Optional.of((V)var2);
   }

   public void save() {
      this.save(null);
   }

   public void save(@Nullable Runnable var1) {
      if (this.dirty && !this.readOnly) {
         this.dirty = false;
         this.getService().saveData((D)this, var1);
      } else {
         if (var1 != null) {
            var1.run();
         }
      }
   }

   @Generated
   public UUID getPlayerUUID() {
      return this.playerUuid;
   }

   @Generated
   public Map<String, V> getEntries() {
      return this.entries;
   }

   @Generated
   public boolean isReadOnly() {
      return this.readOnly;
   }

   @Generated
   public boolean isDirty() {
      return this.dirty;
   }

   @Generated
   public Snapshot<V> getDeltaTransaction() {
      return this.deltaTransaction;
   }

   @Generated
   public void setReadOnly(boolean var1) {
      this.readOnly = var1;
   }

   @Generated
   public void setDirty(boolean var1) {
      this.dirty = var1;
   }

   @Generated
   public void setDeltaTransaction(Snapshot<V> var1) {
      this.deltaTransaction = var1;
   }
}
