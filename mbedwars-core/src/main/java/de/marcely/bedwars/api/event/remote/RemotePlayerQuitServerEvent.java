package de.marcely.bedwars.api.event.remote;

import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.api.remote.RemoteServer;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RemotePlayerQuitServerEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final RemotePlayer player;

   public RemotePlayerQuitServerEvent(RemotePlayer var1) {
      super(true);
      this.player = var1;
   }

   public RemotePlayer getPlayer() {
      return this.player;
   }

   public RemoteServer getServer() {
      return this.player.getServer();
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
