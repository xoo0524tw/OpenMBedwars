package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import lombok.Generated;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RoundStartEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private boolean givingItems;

   public RoundStartEvent(Arena var1, boolean var2) {
      this.arena = var1;
      this.givingItems = var2;
   }

   public boolean isGivingItems() {
      return this.givingItems;
   }

   public void setGivingItems(boolean var1) {
      this.givingItems = var1;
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
