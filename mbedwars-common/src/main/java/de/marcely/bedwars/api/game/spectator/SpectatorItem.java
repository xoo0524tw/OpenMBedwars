package de.marcely.bedwars.api.game.spectator;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;

public interface SpectatorItem {
   default String getName() {
      return this.getName(null);
   }

   String getName(@Nullable CommandSender var1);

   String getConfigName();

   void setConfigName(String var1);

   int getSlot();

   ItemStack getItem();

   void setItem(ItemStack var1);

   @Nullable
   SpectatorItemHandler getHandler();

   @Nullable
   String getHandlerId();

   void setHandler(@Nullable SpectatorItemHandler var1);

   void setHandlerId(@Nullable String var1);

   List<String> getCommands();

   boolean isCommandsAsConsole();

   void setCommandsAsConsole(boolean var1);

   void addCommand(String var1);

   boolean removeCommand(String var1);
}
