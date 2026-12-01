package de.marcely.bedwars.api.event;

import de.marcely.bedwars.api.BedwarsAddon;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class AddonUnregisterEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final BedwarsAddon addon;

   public AddonUnregisterEvent(BedwarsAddon var1) {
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
}
