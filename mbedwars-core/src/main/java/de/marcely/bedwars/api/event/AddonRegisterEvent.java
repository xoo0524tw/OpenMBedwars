package de.marcely.bedwars.api.event;

import de.marcely.bedwars.api.BedwarsAddon;
import lombok.Generated;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class AddonRegisterEvent extends Event implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final BedwarsAddon addon;
   private boolean cancelled = false;

   public AddonRegisterEvent(BedwarsAddon var1) {
      this.addon = var1;
   }

   public BedwarsAddon getAddon() {
      return this.addon;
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
