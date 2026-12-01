package de.marcely.bedwars.command.arena.setup;

import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Collections;
import java.util.List;
import org.bukkit.ChatColor;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaAuthorCommand extends BaseCommandHandlerWrappedSender {
   private SubCommand subCommand;

   @Override
   public void onRegister(SubCommand var1) {
      super.onRegister(var1);
      this.subCommand = var1;
   }

   public void onFire(CommandSenderWrapper var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         this.resolveLocalOrForwardArena(var1, var3, 0, var4 -> {
            Runnable var5 = () -> {
               String var4x = ChatColor.DARK_AQUA + this.subCommand.getFullName(this.getBukkitLabel(var2)) + " " + var4.getName();
               ChatColor var5x = var4.getAuthors().isEmpty() ? ChatColor.RED : ChatColor.GOLD;
               var1.sendMessage(ChatColor.YELLOW + Message.of(Messages.Authors).done(var1) + ": " + var5x + var4.getDisplayedAuthors(var1));
               var1.sendMessage("");
               var1.sendMessage(var4x + " add " + ChatColor.AQUA + "<name>");
               var1.sendMessage(var4x + " remove " + ChatColor.AQUA + "<name>");
               var1.sendMessage(var4x + " removeall ");
            };
            if (var3.length < 2) {
               var5.run();
            } else {
               switch (var3[1].toLowerCase()) {
                  case "add":
                     if (var3.length < 3) {
                        var5.run();
                        return;
                     }

                     var4.addAuthors(Collections.singleton(var3[2]));
                     var4.save();
                     Message.of(Messages.Saved_Arena).withPlaceholder("arena", var4.getName()).send(var1);
                     break;
                  case "remove":
                     if (var3.length < 3) {
                        var5.run();
                        return;
                     }

                     if (var4.removeAuthor(var3[2])) {
                        var4.save();
                        Message.of(Messages.Saved_Arena).withPlaceholder("arena", var4.getName()).send(var1);
                     } else {
                        Message.of(Messages.NotFound_Author).withPlaceholder("author", var3[2]).send(var1);
                     }
                     break;
                  case "removeall":
                     var4.clearAuthors();
                     var4.save();
                     Message.of(Messages.Saved_Arena).withPlaceholder("arena", var4.getName()).send(var1);
                     break;
                  default:
                     Message.of(Messages.Unknown_Argument).withPlaceholder("arg", var3[1]).send(var1);
               }
            }
         });
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSenderWrapper var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenas();
      }

      if (var2.length == 1) {
         return this.completeArenas(var2[0]);
      }

      if (var2.length == 2) {
         return this.completeOptions(var2[1], "add", "remove", "removeall");
      }

      if (var2.length == 3) {
         Arena var3 = Service.arenasContainer.resolveLocalArena(var2[0]);
         if (var3 == null) {
            return Collections.emptyList();
         }

         if (var2[1].equalsIgnoreCase("add")) {
            return this.completePlayers(var2[2]);
         }

         if (var2[1].equalsIgnoreCase("remove")) {
            return this.completeOptions(var2[2], var3.getAuthors().stream().toArray(String[]::new));
         }
      }

      return Collections.emptyList();
   }
}
