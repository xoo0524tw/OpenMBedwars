package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.tools.Validate;
import java.time.Duration;
import lombok.Generated;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ArenaLobbyCountdownStartEvent extends Event implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private Duration duration;
   private boolean cancelled = false;

   public ArenaLobbyCountdownStartEvent(Arena var1, Duration var2) {
      this.arena = var1;
      this.duration = var2;
   }

   public Duration getDuration() {
      return this.duration;
   }

   public void setDuration(Duration var1) {
      Validate.notNull(var1, "duration");
      this.duration = var1;
   }

   public Arena getArena() {
      return this.arena;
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
