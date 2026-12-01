package de.marcely.bedwars.command.arena;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Collections;
import java.util.List;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaRenameCommand extends BaseCommandHandlerWrappedSender {
   public void onFire(CommandSenderWrapper var1, String var2, String[] var3) {
      if (var3.length < 2) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         this.resolveLocalOrForwardArena(var1, var3, 0, var2x -> {
            if (!Arena.isValidName(var3[0])) {
               Message.of(Messages.ArenaName_Contains_IllegalChars).send(var1);
            } else {
               if (var2x.rename(var3[1])) {
                  Message.of(Messages.Saved_Arena).withPlaceholder("arena", var2x.getName()).send(var1);
               } else {
                  Message.of(Messages.Exists_Arena).withPlaceholder("arena", Service.arenasContainer.resolveLocalArena(var3[0]).getName()).send(var1);
               }
            }
         });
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
