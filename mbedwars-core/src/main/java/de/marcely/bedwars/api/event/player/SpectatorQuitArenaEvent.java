package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.api.game.spectator.Spectator;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class SpectatorQuitArenaEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Spectator spectator;
   private final KickSpectatorReason reason;

   public SpectatorQuitArenaEvent(Spectator var1, KickSpectatorReason var2) {
      super(var1.getPlayer());
      this.spectator = var1;
      this.reason = var2;
   }

   public Spectator getSpectator() {
      return this.spectator;
   }

   public KickSpectatorReason getReason() {
      return this.reason;
   }

   public Arena getArena() {
      return this.spectator.getArena();
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
