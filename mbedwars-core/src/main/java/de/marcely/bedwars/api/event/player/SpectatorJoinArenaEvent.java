package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.game.spectator.Spectator;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class SpectatorJoinArenaEvent extends PlayerEvent implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Spectator spectator;
   private boolean cancel = false;

   public SpectatorJoinArenaEvent(Spectator var1) {
      super(var1.getPlayer());
      this.spectator = var1;
   }

   public Arena getArena() {
      return this.spectator.getArena();
   }

   public Spectator getSpectator() {
      return this.spectator;
   }

   public SpectateReason getReason() {
      return this.spectator.getReason();
   }

   public boolean isCancelled() {
      return this.cancel;
   }

   public void setCancelled(boolean var1) {
      this.cancel = var1;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
