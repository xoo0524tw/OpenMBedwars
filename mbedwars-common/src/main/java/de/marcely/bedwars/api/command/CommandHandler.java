package de.marcely.bedwars.api.command;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;

public interface CommandHandler {
   Plugin getPlugin();

   void onRegister(SubCommand var1);

   @Nullable
   default String getOverridingUsage(CommandSenderWrapper var1) {
      return null;
   }

   void onFire(CommandSender var1, String var2, String[] var3);

   @Nullable
   List<String> onAutocomplete(CommandSender var1, String[] var2);

   @Nullable
   default Integer getContentAmount(CommandSender var1) {
      return 0;
   }

   default String getBukkitLabel(String var1) {
      return var1.substring(1, var1.indexOf(32) != -1 ? var1.indexOf(32) : var1.length());
   }

   class Silent implements CommandHandler {
      public static final CommandHandler INSTANCE = new CommandHandler.Silent();

      private Silent() {
      }

      @Override
      public Plugin getPlugin() {
         return BedwarsAPI.getPlugin();
      }

      @Override
      public void onRegister(SubCommand var1) {
      }

      @Override
      public void onFire(CommandSender var1, String var2, String[] var3) {
         throw new RuntimeException("No handler has been set");
      }

      @Override
      public List<String> onAutocomplete(CommandSender var1, String[] var2) {
         return Collections.emptyList();
      }
   }
}
