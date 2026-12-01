package de.marcely.bedwars.api.event;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.time.Duration;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ConfigsLoadEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final CommandSender initiator;
   private final Duration time;
   private final boolean isStartup;

   public ConfigsLoadEvent(@Nullable CommandSender var1, Duration var2, boolean var3) {
      this.initiator = var1;
      this.time = var2;
      this.isStartup = var3;
   }

   @Nullable
   public CommandSender getInitiator() {
      return this.initiator;
   }

   public Duration getTime() {
      return this.time;
   }

   public boolean isStartup() {
      return this.isStartup;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
