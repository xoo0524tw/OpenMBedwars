package de.marcely.bedwars.api.event.remote;

import de.marcely.bedwars.api.remote.RemoteArena;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RemoteArenaRemoveEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final RemoteArena arena;

   public RemoteArenaRemoveEvent(RemoteArena var1) {
      super(true);
      this.arena = var1;
   }

   public RemoteArena getArena() {
      return this.arena;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
