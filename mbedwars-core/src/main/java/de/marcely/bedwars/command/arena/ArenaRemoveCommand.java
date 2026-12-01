package de.marcely.bedwars.command.arena;

import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Collections;
import java.util.List;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.gui.editor.page.RemoveArenaPage;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaRemoveCommand extends BaseCommandHandlerWrappedSender {
   public void onFire(CommandSenderWrapper var1, String var2, String[] var3) {
      if (var3.length < 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      }

      String var4 = String.join(" ", var3);
      RemoteArena var5 = Service.arenasContainer.resolveRemoteArena(var4);
      if (var5 == null) {
         Messages.sendArenaNotFound(var1, var4);
      } else {
         if (var1.isBukkitPlayer()) {
            Service.setupGUIManager.openPage(new RemoveArenaPage(var1.getBukkitPlayer(), var5, null));
         } else if (var5.isLocal()) {
            Arena var6 = (Arena)var5.getLocal().getNative();
            var6.delete(var1, true);
            Message.of(Messages.Remove_Arena).withPlaceholder("arena", var6.getName()).send(var1);
         } else {
            this.forwardToRemoteServer(var1, var5, var3, 0, true);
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
