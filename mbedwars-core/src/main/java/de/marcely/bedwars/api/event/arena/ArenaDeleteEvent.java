package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import lombok.Generated;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ArenaDeleteEvent extends Event implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final CommandSenderWrapper sender;
   private boolean cancel = false;

   public ArenaDeleteEvent(Arena var1, @Nullable CommandSenderWrapper var2) {
      this.arena = var1;
      this.sender = var2;
   }

   @Nullable
   public CommandSender getSender() {
      return this.sender != null ? this.sender.getCommandSender() : null;
   }

   @Nullable
   public CommandSenderWrapper getSenderWrapped() {
      return this.sender;
   }

   public boolean isCancelled() {
      return this.cancel;
   }

   public void setCancelled(boolean var1) {
      this.cancel = var1;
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
