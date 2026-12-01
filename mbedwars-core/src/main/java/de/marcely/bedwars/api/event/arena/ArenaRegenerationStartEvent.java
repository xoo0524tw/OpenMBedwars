package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ArenaRegenerationStartEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final CommandSenderWrapper sender;
   private ArenaRegenerationStartEvent.Result result;

   public ArenaRegenerationStartEvent(Arena var1, @Nullable CommandSenderWrapper var2, ArenaRegenerationStartEvent.Result var3) {
      this.arena = var1;
      this.sender = var2;
      this.result = var3;
   }

   @Nullable
   public CommandSender getSender() {
      return this.sender != null ? this.sender.getCommandSender() : null;
   }

   @Nullable
   public CommandSenderWrapper getSenderWrapped() {
      return this.sender;
   }

   public ArenaRegenerationStartEvent.Result getResult() {
      return this.result;
   }

   public void setResult(ArenaRegenerationStartEvent.Result var1) {
      Validate.notNull(var1, "result");
      this.result = var1;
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

   public enum Result {
      REGENERATE,
      DO_NOT_REGENERATE,
      CANCEL;
   }
}
