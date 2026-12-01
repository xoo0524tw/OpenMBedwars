package de.marcely.bedwars.arena.regen;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.RegenerationType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;
import lombok.Generated;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;

public final class RegenerationQueue {
   private final Queue<RegenerationQueue.QueuedEntry> pendingQueue = new ConcurrentLinkedQueue<>();
   private final List<RegenerationQueue.QueuedEntry> activeEntries = Collections.synchronizedList(new ArrayList<>());

   public boolean isQueuedOrRunning(Arena var1) {
      return this.pendingQueue.stream().anyMatch(var1x -> var1x.arena == var1) || this.activeEntries.stream().anyMatch(var1x -> var1x.arena == var1);
   }

   public synchronized void enqueue(Arena var1, Regenerator var2) {
      if (var1.getStatus() == ArenaStatus.RESETTING) {
         if (!this.isQueuedOrRunning(var1)) {
            this.pendingQueue.add(new RegenerationQueue.QueuedEntry(var1, var2));
            this.processQueue();
         }
      }
   }

   public boolean cancel(Arena var1) {
      if (this.pendingQueue.removeIf(var1x -> var1x.arena == var1)) {
         return true;
      }

      synchronized (this.activeEntries) {
         Iterator var3 = this.activeEntries.iterator();

         while (var3.hasNext()) {
            RegenerationQueue.QueuedEntry var4 = (RegenerationQueue.QueuedEntry)var3.next();
            if (var4.arena == var1) {
               var3.remove();
               this.processQueue();

               boolean var10000;
               try {
                  var10000 = var4.regenerator.cancel();
               } catch (Throwable var7) {
                  var7.printStackTrace();
                  return true;
               }

               return var10000;
            }
         }

         return false;
      }
   }

   public void remove(Arena var1) {
      if (var1.getStatus() != ArenaStatus.RESETTING) {
         if (!this.pendingQueue.removeIf(var1x -> var1x.arena == var1) && this.activeEntries.removeIf(var1x -> var1x.arena == var1)) {
            this.processQueue();
         }
      }
   }

   private void processQueue() {
      if (!this.pendingQueue.isEmpty()) {
         this.startNext(() -> Optional.ofNullable(this.pendingQueue.poll()));
      }
   }

   private synchronized void startNext(Supplier<Optional<RegenerationQueue.QueuedEntry>> var1) {
      while (this.hasAvailableSlot()) {
         synchronized (this.activeEntries) {
            if (!this.activeEntries.stream().anyMatch(var0 -> var0.arena.getRegenerationType() == RegenerationType.WORLD)) {
               RegenerationQueue.QueuedEntry var3 = (RegenerationQueue.QueuedEntry)((Optional)var1.get()).orElse(null);
               if (var3 != null) {
                  if (var3.arena.getStatus() == ArenaStatus.RESETTING) {
                     this.activeEntries.add(var3);

                     try {
                        if (!var3.regenerator.run()) {
                           throw new IllegalStateException("Regenerator#run() returns false");
                        }
                     } catch (Throwable var6) {
                        var6.printStackTrace();
                        var3.arena.setStatus(ArenaStatus.STOPPED);
                     }
                  }
                  continue;
               }
            }
            break;
         }
      }
   }

   private boolean hasAvailableSlot() {
      int var1 = ConfigValue.regeneration_amount_at_the_same_time;
      return var1 <= 0 || this.activeEntries.size() < var1;
   }

   @Generated
   public Queue<RegenerationQueue.QueuedEntry> getPendingQueue() {
      return this.pendingQueue;
   }

   @Generated
   public List<RegenerationQueue.QueuedEntry> getActiveEntries() {
      return this.activeEntries;
   }

   public static final class QueuedEntry {
      public final Arena arena;
      public final Regenerator regenerator;

      @Generated
      public QueuedEntry(Arena var1, Regenerator var2) {
         this.arena = var1;
         this.regenerator = var2;
      }

      @Generated
      public Arena getArena() {
         return this.arena;
      }

      @Generated
      public Regenerator getRegenerator() {
         return this.regenerator;
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         } else if (!(var1 instanceof RegenerationQueue.QueuedEntry)) {
            return false;
         } else {
            RegenerationQueue.QueuedEntry var2 = (RegenerationQueue.QueuedEntry)var1;
            Arena var3 = this.getArena();
            Arena var4 = var2.getArena();
            if (var3 == null ? var4 == null : var3.equals(var4)) {
               Regenerator var5 = this.getRegenerator();
               Regenerator var6 = var2.getRegenerator();
               return var5 == null ? var6 == null : var5.equals(var6);
            } else {
               return false;
            }
         }
      }

      @Generated
      @Override
      public int hashCode() {
         byte var1 = 59;
         int var2 = 1;
         Arena var3 = this.getArena();
         var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
         Regenerator var4 = this.getRegenerator();
         return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      }

      @Generated
      @Override
      public String toString() {
         return "RegenerationQueue.QueuedEntry(arena=" + this.getArena() + ", regenerator=" + this.getRegenerator() + ")";
      }
   }
}
