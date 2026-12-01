package de.marcely.bedwars.api.event.remote;

import de.marcely.bedwars.api.remote.RemoteAPI;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RemoteAPIChangeEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final RemoteAPI newAPI;

   public RemoteAPIChangeEvent(RemoteAPI var1) {
      this.newAPI = var1;
   }

   public RemoteAPI getNewAPI() {
      return this.newAPI;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
