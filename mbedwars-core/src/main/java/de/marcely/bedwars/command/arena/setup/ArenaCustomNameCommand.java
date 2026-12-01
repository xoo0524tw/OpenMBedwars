package de.marcely.bedwars.command.arena.setup;

import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.bukkit.ChatColor;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class ArenaCustomNameCommand extends BaseCommandHandlerWrappedSender {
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
               var1.sendMessage(ChatColor.YELLOW + Message.of(Messages.DisplayingName).done(var1) + ": " + ChatColor.GOLD + var4.getDisplayName());
               var1.sendMessage(ChatColor.YELLOW + Message.of(Messages.CustomName_IsEnabled).done(var1) + ": " + ChatColor.GOLD + var4.hasCustomName());
               var1.sendMessage(ChatColor.YELLOW + Message.of(Messages.CustomName).done(var1) + ": " + ChatColor.GOLD + var4.getCustomName());
               var1.sendMessage("");
               var1.sendMessage(var4x + " setenabled " + ChatColor.AQUA + "<true / false>");
               var1.sendMessage(var4x + " set " + ChatColor.AQUA + "<name>");
            };
            if (var3.length < 2) {
               var5.run();
            } else {
               switch (var3[1].toLowerCase()) {
                  case "setenabled":
                     if (var3.length < 3) {
                        var5.run();
                        return;
                     }

                     if (!StringUtil.isBoolean(var3[2])) {
                        Message.of(Messages.Use_TrueOrFalse).send(var1);
                        return;
                     }

                     var4.setHasCustomName(Boolean.parseBoolean(var3[2]));
                     var4.save();
                     Message.of(Messages.Saved_Arena).withPlaceholder("arena", var4.getName()).send(var1);
                     break;
                  case "set":
                     if (var3.length < 3) {
                        var5.run();
                        return;
                     }

                     var4.setCustomName(String.join(" ", Arrays.copyOfRange(var3, 2, var3.length)));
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
         return this.completeOptions(var2[1], "setenabled", "set");
      }

      if (var2.length == 3) {
         Arena var3 = Service.arenasContainer.resolveLocalArena(var2[0]);
         if (var3 == null) {
            return Collections.emptyList();
         }

         if (var2[1].equalsIgnoreCase("setenabled")) {
            return this.completeOptions(var2[2], "true", "false");
         }
      }

      return Collections.emptyList();
   }
}
