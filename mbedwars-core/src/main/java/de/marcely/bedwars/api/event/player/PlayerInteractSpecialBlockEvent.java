package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.world.block.SpecialBlock;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerInteractSpecialBlockEvent extends PlayerEvent implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final SpecialBlock block;
   private boolean cancelled = false;

   public PlayerInteractSpecialBlockEvent(Player var1, SpecialBlock var2) {
      super(var1);
      this.block = var2;
   }

   public SpecialBlock getBlock() {
      return this.block;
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
