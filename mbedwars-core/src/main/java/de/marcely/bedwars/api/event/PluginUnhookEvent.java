package de.marcely.bedwars.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;

public class PluginUnhookEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Plugin plugin;

   public PluginUnhookEvent(Plugin var1) {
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
}
