package de.marcely.bedwars.command.player;

import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.List;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class JoinCommand extends BaseCommandHandlerWrappedSender {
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
         String var4 = String.join(" ", var3);
         int var5 = var4.lastIndexOf(37);
         String var6 = null;
         String var7 = null;
         if (var5 != -1) {
            if (var5 + 2 > var4.length()) {
               var6 = var4;
               var7 = null;
            } else {
               var6 = var4.substring(0, var5 + 1);
               var7 = var4.substring(var5 + 1);
               int var8 = var7.indexOf(32);
               if (var8 == -1) {
                  var6 = var6 + var7;
                  var7 = null;
               } else {
                  var6 = var6 + var7.substring(0, var8);
                  var7 = var7.substring(var8).trim();
                  if (var7.isEmpty()) {
                     var7 = null;
                  }
               }
            }
         } else if (var3.length >= 2) {
            var6 = var3[0];
            var7 = var3[1];
         } else {
            var6 = var3[0];
            var7 = null;
         }

         RemotePlayer var13 = null;
         if (var7 != null) {
            if (!var1.hasPermission(Permissions.ADMIN.get())) {
               Message.of(Messages.No_Permissions).send(var1);
               return;
            }

            var13 = RemoteAPI.get().getOnlinePlayer(var7);
            if (var13 == null) {
               Message.of(Messages.NotFound_Player).withPlaceholder("player", var7).send(var1);
               return;
            }
         } else if (var1.isBukkitPlayer()) {
            var13 = RemoteAPI.get().getOnlinePlayer(var1.getBukkitPlayer());
         } else {
            if (!var1.isRemotePlayer()) {
               Message.of(Messages.Usage).withPlaceholder("usage", this.subCommand.getFullName(this.getBukkitLabel(var2)) + " <arena> <player>").send(var1);
               return;
            }

            var13 = var1.getRemotePlayer();
         }

         Service.joinManager.joinByQuery(CommandSenderWrapper.wrap(var13), var6, AddPlayerCause.COMMAND);
      }
   }

   public String getOverridingUsage(CommandSenderWrapper var1) {
      if (!Permissions.ADMIN.has(var1.getCommandSender())) {
         return null;
      } else {
         return var1.isPlayer() ? "<arena> [player]" : "<arena> <player>";
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSenderWrapper var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenas();
      } else {
         return var2.length == 1 ? this.completeArenas(var2[0]) : this.completePlayers(var2[var2.length - 1]);
      }
   }
}
