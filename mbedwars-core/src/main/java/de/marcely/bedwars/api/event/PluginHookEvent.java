package de.marcely.bedwars.api.event;

import lombok.Generated;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;

public class PluginHookEvent extends Event implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Plugin plugin;
   private boolean cancelled = false;

   public PluginHookEvent(Plugin var1) {
      this.plugin = var1;
   }

   public Plugin getPlugin() {
      return this.plugin;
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
