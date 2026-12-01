package de.marcely.bedwars.api.event.remote;

import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.remote.RemotePlayer;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RemotePlayerQuitArenaEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final RemotePlayer player;
   private final RemoteArena arena;

   public RemotePlayerQuitArenaEvent(RemotePlayer var1, RemoteArena var2) {
      super(true);
      this.player = var1;
      this.arena = var2;
   }

   public RemotePlayer getPlayer() {
      return this.player;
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
