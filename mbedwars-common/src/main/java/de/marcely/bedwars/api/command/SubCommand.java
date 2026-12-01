package de.marcely.bedwars.api.command;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;

public interface SubCommand {
   String getName();

   @Nullable
   CommandsCollection getParent();

   default String getFullName(String var1) {
      CommandsCollection var2 = this.getParent();
      return var2 != null ? var2.getFullName(var1) + " " + this.getName() : "/" + var1;
   }

   String[] getAliases();

   void setAliases(String... var1);

   @Nullable
   String getPermission();

   void setPermission(@Nullable String var1);

   default String getUsage() {
      return this.getUsage(null);
   }

   String getUsage(@Nullable CommandSenderWrapper var1);

   void setUsage(String var1);

   CommandHandler getHandler();

   void setHandler(CommandHandler var1);

   boolean isOnlyForPlayers();

   void setOnlyForPlayers(boolean var1);

   boolean isVisible();

   void setVisible(boolean var1);

   boolean hasContentAmount();

   void setHasContentAmount(boolean var1);
}
