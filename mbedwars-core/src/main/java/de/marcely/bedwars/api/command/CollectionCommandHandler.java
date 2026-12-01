package de.marcely.bedwars.api.command;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.event.CommandExecuteEvent;
import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.bukkit.plugin.Plugin;

public class CollectionCommandHandler implements CommandHandlerWrappedSender {
   private CommandsCollection collection;

   @Deprecated
   public CollectionCommandHandler() {
   }

   public Plugin getPlugin() {
      return BedwarsAPI.getPlugin();
   }

   public void onRegister(SubCommand var1) {
      this.collection = (CommandsCollection)var1;
   }

   public void onFire(CommandSenderWrapper var1, String var2, String[] var3) {
      Integer var4 = 1;
      if (var3.length >= 1) {
         var4 = BedwarsAPI.getHelper().parseInt(var3[0]);
         if (var4 == null) {
            SubCommand var9 = this.collection.getCommand(var3[0]);
            if (var9 == null) {
               Message.buildByKey("Unknown_Argument").placeholder("arg", var3[0]).send(var1);
               return;
            }

            if (var9.getPermission() != null && !var1.hasPermission(var9.getPermission())) {
               Message.buildByKey("Unknown_Argument").placeholder("arg", var3[0]).send(var1);
               return;
            }

            if (!var9.isOnlyForPlayers() || var1.isBukkitPlayer() || var9.getHandler() instanceof CommandHandlerWrappedSender && var1.isRemotePlayer()) {
               String[] var6 = Arrays.copyOfRange(var3, 1, var3.length);
               if (var1.getCommandSender() != null) {
                  CommandExecuteEvent var7 = new CommandExecuteEvent(var1.getCommandSender(), var9, var3[0], var6);
                  if (var7.isCancelled()) {
                     return;
                  }
               }

               String var10 = var9.getUsage(var1);
               String var8 = var9.getFullName(this.getBukkitLabel(var2)) + (var10.isEmpty() ? "" : " " + var10);
               if (var9.getHandler() instanceof CommandHandlerWrappedSender) {
                  ((CommandHandlerWrappedSender)var9.getHandler()).onFire(var1, var8, var6);
               } else {
                  if (var1.getCommandSender() == null) {
                     Message.buildByKey("RemoteArena_UnsupportedOperation").send(var1);
                     return;
                  }

                  var9.getHandler().onFire(var1.getCommandSender(), var8, var6);
               }

               return;
            }

            Message.buildByKey("OnlyAs_Player").send(var1);
            return;
         }
      }

      CommandHandler var5 = this.collection.getHelpCommand();
      if (var5 instanceof CommandHandlerWrappedSender) {
         ((CommandHandlerWrappedSender)this.collection.getHelpCommand()).onFire(var1, var2, new String[]{"" + var4});
      } else {
         if (var1.getCommandSender() == null) {
            Message.buildByKey("RemoteArena_UnsupportedOperation").send(var1);
            return;
         }

         this.collection.getHelpCommand().onFire(var1.getCommandSender(), var2, new String[]{"" + var4});
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSenderWrapper var1, String[] var2) {
      Predicate<SubCommand> var3 = var1x -> {
         if (!var1x.isVisible()) {
            return false;
         } else {
            return !var1x.isOnlyForPlayers() || var1.isBukkitPlayer() || var1x.getHandler() instanceof CommandHandlerWrappedSender && var1.isRemotePlayer()
               ? var1x.getPermission() == null || var1.hasPermission(var1x.getPermission())
               : false;
         }
      };
      if (var2.length == 0) {
         return this.collection.getCommands().stream().filter(var3).map(var0 -> var0.getName()).collect(Collectors.toList());
      } else if (var2.length == 1) {
         String var5 = var2[0].toLowerCase();
         return this.collection
            .getCommands()
            .stream()
            .filter(var2x -> var2x.getName().startsWith(var5) && var3.test(var2x))
            .map(var0 -> var0.getName())
            .collect(Collectors.toList());
      } else {
         SubCommand var4 = this.collection.getCommand(var2[0], true);
         if (var4 == null) {
            return Collections.emptyList();
         } else if (var4.getHandler() instanceof CommandHandlerWrappedSender) {
            return ((CommandHandlerWrappedSender)var4.getHandler()).onAutocomplete(var1, Arrays.copyOfRange(var2, 1, var2.length));
         } else {
            return var1.getCommandSender() == null
               ? Collections.emptyList()
               : var4.getHandler().onAutocomplete(var1.getCommandSender(), Arrays.copyOfRange(var2, 1, var2.length));
         }
      }
   }
}
