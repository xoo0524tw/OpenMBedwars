package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.spectator.Spectator;
import de.marcely.bedwars.api.game.spectator.SpectatorItem;
import lombok.Generated;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class SpectatorItemUseEvent extends PlayerEvent implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Spectator spectator;
   private final SpectatorItem item;
   private boolean cancelled = false;

   public SpectatorItemUseEvent(Spectator var1, SpectatorItem var2) {
      super(var1.getPlayer());
      this.spectator = var1;
      this.item = var2;
   }

   public Arena getArena() {
      return this.spectator.getArena();
   }

   public Spectator getSpectator() {
      return this.spectator;
   }

   public SpectatorItem getItem() {
      return this.item;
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
