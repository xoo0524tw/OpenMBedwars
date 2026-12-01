package de.marcely.bedwars.api.event.remote;

import de.marcely.bedwars.api.remote.RemoteServer;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RemoteCustomMessageReceiveEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final RemoteServer sender;
   private final String channel;
   private final byte[] payload;

   public RemoteCustomMessageReceiveEvent(RemoteServer var1, String var2, byte[] var3) {
      super(true);
      this.sender = var1;
      this.channel = var2;
      this.payload = var3;
   }

   public RemoteServer getSender() {
      return this.sender;
   }

   public String getChannel() {
      return this.channel;
   }

   public byte[] getPayload() {
      return this.payload;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
