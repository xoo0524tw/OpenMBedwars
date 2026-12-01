package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.world.hologram.HologramEntity;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerInteractHologramEntityEvent extends PlayerEvent implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final HologramEntity entity;
   private final boolean punch;
   private boolean cancelled = false;

   public PlayerInteractHologramEntityEvent(Player var1, HologramEntity var2, boolean var3) {
      super(var1);
      this.entity = var2;
      this.punch = var3;
   }

   public HologramEntity getEntity() {
      return this.entity;
   }

   public boolean isPunch() {
      return this.punch;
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
