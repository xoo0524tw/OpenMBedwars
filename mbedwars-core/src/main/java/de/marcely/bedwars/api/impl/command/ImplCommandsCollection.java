package de.marcely.bedwars.api.impl.command;

import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.api.command.CollectionCommandHandler;
import de.marcely.bedwars.api.command.CommandHandler;
import de.marcely.bedwars.api.command.CommandsCollection;
import de.marcely.bedwars.api.command.HelpCommandHandler;
import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.command.BaseHelpCommand;

public class ImplCommandsCollection extends ImplSubCommand implements CommandsCollection {
   private final Map<String, SubCommand> commands = new LinkedHashMap<>();
   private CommandHandler helpCommand = null;

   public ImplCommandsCollection(String var1, @Nullable CommandsCollection var2) {
      super(var1, var2);
      this.setHandler(new CollectionCommandHandler());
      this.registerSubCommand("help", false, "[page]", new BaseHelpCommand()).setVisible(false);
   }

   public Collection<SubCommand> getCommands() {
      return Collections.unmodifiableCollection(this.commands.values());
   }

   public SubCommand addCommand(String var1) {
      if (this.getCommand(var1, false) != null) {
         return null;
      }

      var1 = var1.toLowerCase();
      ImplSubCommand var2 = new ImplSubCommand(var1, this);
      this.commands.put(var1, var2);
      return var2;
   }

   @Nullable
   public CommandsCollection addCommandsCollection(String var1) {
      if (this.getCommand(var1, false) != null) {
         return null;
      }

      var1 = var1.toLowerCase();
      ImplCommandsCollection var2 = new ImplCommandsCollection(var1, this);
      this.commands.put(var1.toLowerCase(), var2);
      return var2;
   }

   public boolean removeCommand(SubCommand var1) {
      return this.commands.remove(var1.getName().toLowerCase(), var1);
   }

   @Nullable
   public SubCommand getCommand(String var1, boolean var2) {
      String var10;
      SubCommand var3 = this.commands.get(var10 = var1.toLowerCase());
      if (var3 == null && var2) {
         for (SubCommand var5 : this.commands.values()) {
            for (String var9 : var5.getAliases()) {
               if (var9.toLowerCase().equals(var10)) {
                  return var5;
               }
            }
         }

         return null;
      } else {
         return var3;
      }
   }

   public CommandHandler getHelpCommand() {
      if (this.helpCommand == null || !this.helpCommand.getPlugin().isEnabled()) {
         this.setHelpCommand(new HelpCommandHandler() {
            public Plugin getPlugin() {
               return MBedwars.instance;
            }
         });
      }

      return this.helpCommand;
   }

   public void setHelpCommand(CommandHandler var1) {
      Validate.notNull(var1, "cmd");

      try {
         var1.onRegister(this);
      } catch (Throwable var3) {
         var3.printStackTrace();
      }

      this.helpCommand = var1;
   }

   public String getUsage() {
      return "";
   }

   public SubCommand registerSubCommand(String var1, boolean var2, String var3, CommandHandler var4, String... var5) {
      return this.registerSubCommand(var1, null, var2, var3, var4, var5);
   }

   public SubCommand registerSubCommand(String var1, @Nullable Permissions var2, boolean var3, String var4, CommandHandler var5, String... var6) {
      SubCommand var7 = this.addCommand(var1);
      if (var7 == null) {
         throw new RuntimeException("Command \"" + var1 + "\" is already taken");
      }

      var7.setPermission(var2 != null ? var2.get() : null);
      var7.setOnlyForPlayers(var3);
      var7.setHandler(var5);
      var7.setAliases(var6);
      var7.setUsage(var4);
      return var7;
   }

   public ImplCommandsCollection registerCommandsCollection(String var1, boolean var2, String... var3) {
      return this.registerCommandsCollection(var1, null, var2, var3);
   }

   public ImplCommandsCollection registerCommandsCollection(String var1, @Nullable Permissions var2, boolean var3, String... var4) {
      CommandsCollection var5 = this.addCommandsCollection(var1);
      if (var5 == null) {
         throw new RuntimeException("CommandsCollection \"" + var1 + "\" is already taken");
      }

      var5.setPermission(var2 != null ? var2.get() : null);
      var5.setOnlyForPlayers(var3);
      var5.setAliases(var4);
      return (ImplCommandsCollection)var5;
   }
}
