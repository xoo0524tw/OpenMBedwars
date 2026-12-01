package de.marcely.bedwars.command.arena;

import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Collections;
import java.util.List;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaTeleportCommand extends BaseCommandHandlerWrappedSender {
   public void onFire(CommandSenderWrapper var1, String var2, String[] var3) {
      if (var3.length < 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = String.join(" ", var3);
         RemoteArena var5 = Service.arenasContainer.resolveRemoteArena(var4);
         if (var5 == null) {
            Messages.sendArenaNotFound(var1, var4);
         } else if (!var5.isLocal()) {
            this.forwardToRemoteServer(var1, var5, var3, 0);
         } else {
            Arena var6 = (Arena)var5.getLocal().getNative();
            if (var6.getRegenerationType().isNormal() && var6.getGameWorld() == null) {
               String var7 = var6.getRegenerationType() == RegenerationType.REGION ? "setcorners" : "setworld";
               Message.of(Messages.Problem_Arena_World).withPlaceholder("arena", var6.getName()).send(var1);
               var1.sendMessage(Message.of(Messages.FixProblemWith).done(var1) + "/mbedwars arena " + var7 + " " + var6.getName());
            } else {
               if (var1.isBukkitPlayer()) {
                  var6.teleportHere(var1.getBukkitPlayer(), true);
               } else {
                  var6.getApiArena().asRemote().teleportHere(var1.getRemotePlayer(), true, var1x -> Message.of(var1x ? Messages.Connecting_Server : Messages.RemoteTeleport_Fail).send(var1));
               }
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSenderWrapper var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenas();
      } else {
         return var2.length == 1 ? this.completeArenas(var2[0]) : Collections.emptyList();
      }
   }
}
