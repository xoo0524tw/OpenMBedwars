package de.marcely.bedwars.api.command;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;

public interface CommandsCollection extends SubCommand {
   Collection<SubCommand> getCommands();

   @Nullable
   SubCommand addCommand(String var1);

   @Nullable
   CommandsCollection addCommandsCollection(String var1);

   boolean removeCommand(SubCommand var1);

   @Nullable
   SubCommand getCommand(String var1, boolean var2);

   @Nullable
   default SubCommand getCommand(String var1) {
      return this.getCommand(var1, true);
   }

   CommandHandler getHelpCommand();

   void setHelpCommand(CommandHandler var1);
}
