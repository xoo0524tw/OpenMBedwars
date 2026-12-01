package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import lombok.Generated;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ArenaOutOfTimeEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private int newTime = 0;

   public ArenaOutOfTimeEvent(Arena var1) {
      this.arena = var1;
   }

   public void setNewTime(int var1) {
      this.newTime = var1;
   }

   public int getNewTime() {
      return this.newTime;
   }

   public void setEndlessTime() {
      this.newTime = Integer.MAX_VALUE;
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
