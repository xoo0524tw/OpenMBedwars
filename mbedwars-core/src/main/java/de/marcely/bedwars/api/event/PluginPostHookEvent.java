package de.marcely.bedwars.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;

public class PluginPostHookEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Plugin plugin;
   private final boolean successful;

   public PluginPostHookEvent(Plugin var1, boolean var2) {
      this.plugin = var1;
      this.successful = var2;
   }

   public Plugin getPlugin() {
      return this.plugin;
   }

   public boolean wasSuccessful() {
      return this.successful;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
