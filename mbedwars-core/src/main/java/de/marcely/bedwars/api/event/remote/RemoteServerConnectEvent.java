package de.marcely.bedwars.api.event.remote;

import de.marcely.bedwars.api.remote.RemoteServer;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RemoteServerConnectEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final RemoteServer server;

   public RemoteServerConnectEvent(RemoteServer var1) {
      super(true);
      this.server = var1;
   }

   public RemoteServer getServer() {
      return this.server;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
