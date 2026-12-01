package de.marcely.bedwars.command;

import de.marcely.bedwars.api.command.CommandHandlerWrappedSender;
import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.api.remote.RemoteServer;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.Validate;
import java.util.Arrays;
import java.util.function.Consumer;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;

public abstract class BaseCommandHandlerWrappedSender extends BaseCommandHandler implements CommandHandlerWrappedSender {
   private SubCommand subCommand;

   @Override
   public void onRegister(SubCommand var1) {
      this.subCommand = var1;
   }

   protected void resolveLocalOrForwardArena(CommandSenderWrapper var1, String[] var2, int var3, Consumer<Arena> var4) {
      RemoteArena var5 = Service.arenasContainer.resolveRemoteArena(var2[var3]);
      if (var5 == null) {
         Messages.sendArenaNotFound(var1, var2[var3]);
      } else if (!var5.isLocal()) {
         this.forwardToRemoteServer(var1, var5, var2, var3);
      } else {
         var4.accept((Arena)var5.getLocal().getNative());
      }
   }

   protected void forwardToRemoteServer(CommandSenderWrapper var1, RemoteArena var2, String[] var3, int var4) {
      this.forwardToRemoteServer(var1, var2, var3, var4, false);
   }

   protected void forwardToRemoteServer(CommandSenderWrapper var1, RemoteArena var2, String[] var3, int var4, boolean var5) {
      Validate.isTrue(var1.isLocal(), "sender is not local");
      Validate.isTrue(!var2.getRemoteServer().isLocal(), "arena is not remote");
      RemoteServer var6 = var2.getRemoteServer();
      if (var5) {
         String[] var7 = new String[var4 + 1];
         if (var4 > 0) {
            System.arraycopy(var3, 0, var7, 0, var4);
         }

         var7[var4] = var2.getRealName();
         var3 = var7;
      } else {
         var3[var4] = var2.getRealName();
      }

      String var12 = this.subCommand.getFullName("mbedwars");
      String[] var8 = StringUtil.split(var12.substring(1), ' ');
      String var9 = var8[0];
      String[] var10 = (String[])Util.concatArrays((String[])Arrays.copyOfRange(var8, 1, var8.length), var3);
      if (var1.isBukkitPlayer()) {
         RemotePlayer var11 = RemoteAPI.get().getOnlinePlayer(var1.getUniqueId());
         var6.executeBedwarsCommand(var11, var9, var10);
      } else if (var1.isConsole()) {
         var6.executeBedwarsCommandAsConsole(var9, var10);
      }
   }
}
