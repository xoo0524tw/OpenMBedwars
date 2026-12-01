package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

public class PlayerTeleportOutOfArenaEvent extends PlayerEvent implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final Location from;
   private final TeleportCause cause;
   private Location to;
   private boolean cancel = false;

   public PlayerTeleportOutOfArenaEvent(Player var1, Arena var2, Location var3, Location var4, TeleportCause var5) {
      super(var1);
      this.arena = var2;
      this.from = var3;
      this.to = var4;
      this.cause = var5;
   }

   public Location getFrom() {
      return this.from;
   }

   public Location getTo() {
      return this.to;
   }

   public void setTo(Location var1) {
      Validate.notNull(var1, "to");
      this.to = var1;
   }

   public TeleportCause getCause() {
      return this.cause;
   }

   public void setCancelled(boolean var1) {
      this.cancel = var1;
   }

   public boolean isCancelled() {
      return this.cancel;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   @Generated
   public Arena getArena() {
      return this.arena;
   }
}
