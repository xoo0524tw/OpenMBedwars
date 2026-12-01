package de.marcely.bedwars.api.event.remote;

import de.marcely.bedwars.api.remote.RemoteServer;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RemoteServerDisconnectEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final RemoteServer server;
   private final RemoteServerDisconnectEvent.Cause cause;

   public RemoteServerDisconnectEvent(RemoteServer var1, RemoteServerDisconnectEvent.Cause var2) {
      super(true);
      this.server = var1;
      this.cause = var2;
   }

   public RemoteServer getServer() {
      return this.server;
   }

   public RemoteServerDisconnectEvent.Cause getCause() {
      return this.cause;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   public enum Cause {
      TIMEOUT,
      SELF_TIMEOUT,
      SHUTDOWN,
      RECONNECT;
   }
}
