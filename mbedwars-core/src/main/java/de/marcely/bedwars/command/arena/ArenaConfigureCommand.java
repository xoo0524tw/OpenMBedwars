package de.marcely.bedwars.command.arena;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Collections;
import java.util.List;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaConfigureCommand extends BaseCommandHandlerWrappedSender {
   public void onFire(CommandSenderWrapper var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = String.join(" ", var3);
         Arena var5 = Service.arenasContainer.resolveLocalArena(var4);
         if (var5 == null) {
            Messages.sendArenaNotFound(var1, var4);
         } else if (var5.getStatus() != ArenaStatus.STOPPED) {
            Message.of(Messages.Arena_HasToBeStopped).withPlaceholder("arena", var5.getName()).withPlaceholder("command", "/bw arena setenabled " + var5.getName() + " false").send(var1);
         } else {
            if (var1.getBukkitPlayer() != null) {
               Service.setupGUIManager.openConfigurePage(var1.getBukkitPlayer(), var5, null, false);
            } else {
               Message.of(Messages.OnlyAs_Player).send(var1);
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
