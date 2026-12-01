package de.marcely.bedwars.api.command;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.List;
import org.bukkit.command.CommandSender;

public interface CommandHandlerWrappedSender extends CommandHandler {
   void onFire(CommandSenderWrapper var1, String var2, String[] var3);

   default void onFire(CommandSender var1, String var2, String[] var3) {
      this.onFire(CommandSenderWrapper.wrap(var1), var2, var3);
   }

   @Nullable
   List<String> onAutocomplete(CommandSenderWrapper var1, String[] var2);

   default List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return this.onAutocomplete(CommandSenderWrapper.wrap(var1), var2);
   }

   @Nullable
   default Integer getContentAmount(CommandSenderWrapper var1) {
      return 0;
   }

   @Nullable
   default Integer getContentAmount(CommandSender var1) {
      return this.getContentAmount(CommandSenderWrapper.wrap(var1));
   }
}
