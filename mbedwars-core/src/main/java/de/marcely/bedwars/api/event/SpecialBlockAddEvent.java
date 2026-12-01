package de.marcely.bedwars.api.event;

import de.marcely.bedwars.api.world.block.SpecialBlock;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class SpecialBlockAddEvent extends Event implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final SpecialBlock block;
   private boolean cancel = false;

   public SpecialBlockAddEvent(SpecialBlock var1) {
      this.block = var1;
   }

   public SpecialBlock getBlock() {
      return this.block;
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
}
