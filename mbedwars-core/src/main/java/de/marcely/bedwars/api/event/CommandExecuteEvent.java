package de.marcely.bedwars.api.event;

import de.marcely.bedwars.api.command.SubCommand;
import java.util.Arrays;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class CommandExecuteEvent extends Event implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final CommandSender sender;
   private final SubCommand command;
   private final String label;
   private final String[] args;
   private boolean cancel = false;

   public CommandExecuteEvent(CommandSender var1, SubCommand var2, String var3, String[] var4) {
      this.sender = var1;
      this.command = var2;
      this.label = var3;
      this.args = var4;
   }

   public CommandSender getCommandSender() {
      return this.sender;
   }

   public SubCommand getCommand() {
      return this.command;
   }

   public String getLabel() {
      return this.label;
   }

   public String[] getArguments() {
      return Arrays.copyOf(this.args, this.args.length);
   }

   public void setCancelled(boolean var1) {
      this.cancel = var1;
   }

   public boolean isCancelled() {
      return this.cancel;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
