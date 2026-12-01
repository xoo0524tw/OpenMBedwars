package de.marcely.bedwars.command;

import de.marcely.bedwars.api.command.CommandHandler;
import de.marcely.bedwars.api.command.CommandsCollection;
import de.marcely.bedwars.api.event.CommandExecuteEvent;
import java.util.List;
import lombok.Generated;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

public final class BaseCommandExecutor implements CommandExecutor, TabExecutor {
   private final CommandsCollection commandsCollection;
   private CommandHandler customHandler;

   public BaseCommandExecutor(CommandsCollection var1) {
      this.commandsCollection = var1;
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      CommandExecuteEvent var5 = new CommandExecuteEvent(var1, this.commandsCollection, var3, var4);
      if (var5.isCancelled()) {
         return true;
      }

      this.getHandler().onFire(var1, "/" + var3, var4);
      return true;
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      return this.getHandler().onAutocomplete(var1, var4);
   }

   private CommandHandler getHandler() {
      return this.customHandler != null ? this.customHandler : this.commandsCollection.getHandler();
   }

   @Generated
   public CommandsCollection getCommandsCollection() {
      return this.commandsCollection;
   }

   @Generated
   public CommandHandler getCustomHandler() {
      return this.customHandler;
   }

   @Generated
   public void setCustomHandler(CommandHandler var1) {
      this.customHandler = var1;
   }
}
