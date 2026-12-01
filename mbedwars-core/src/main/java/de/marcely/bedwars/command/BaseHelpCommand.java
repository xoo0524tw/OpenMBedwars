package de.marcely.bedwars.command;

import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.List;
import org.bukkit.command.CommandSender;

public final class BaseHelpCommand extends BaseCommandHandler {
   private SubCommand subCommand;

   @Override
   public void onRegister(SubCommand var1) {
      this.subCommand = var1;
   }

   public void onFire(CommandSender var1, String var2, String[] var3) {
      this.subCommand.getParent().getHelpCommand().onFire(var1, var2, var3);
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return this.subCommand.getParent().getHelpCommand().onAutocomplete(var1, var2);
   }
}
