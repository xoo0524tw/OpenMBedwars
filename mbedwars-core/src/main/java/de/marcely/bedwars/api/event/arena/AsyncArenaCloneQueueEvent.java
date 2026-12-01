package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.QueuedCloningArena;
import de.marcely.bedwars.tools.Validate;
import java.util.Queue;
import lombok.Generated;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class AsyncArenaCloneQueueEvent extends Event implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Queue<QueuedCloningArena> addingQueue;
   private boolean cancelled = false;

   public AsyncArenaCloneQueueEvent(Queue<QueuedCloningArena> var1) {
      super(true);
      this.addingQueue = var1;
   }

   public Queue<QueuedCloningArena> getAddingQueue() {
      return this.addingQueue;
   }

   public void setAddingQueue(Queue<QueuedCloningArena> var1) {
      Validate.notNull(var1, "Adding queue can't be null");
      this.addingQueue.clear();
      this.addingQueue.addAll(var1);
   }

   public void addToAddingQueue(QueuedCloningArena var1) {
      Validate.notNull(var1, "Arena can't be null");
      this.addingQueue.add(var1);
   }

   public boolean removeFromAddingQueue(QueuedCloningArena var1) {
      Validate.notNull(var1, "Arena can't be null");
      return this.addingQueue.remove(var1);
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   @Generated
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Generated
   public void setCancelled(boolean var1) {
      this.cancelled = var1;
   }
}
