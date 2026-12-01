package de.marcely.bedwars.command.arena.setup;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Collections;
import java.util.List;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class ArenaSetMinPlayersCommand extends BaseCommandHandlerWrappedSender {
   public void onFire(CommandSenderWrapper var1, String var2, String[] var3) {
      if (var3.length < 2) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         this.resolveLocalOrForwardArena(var1, var3, 0, var2x -> {
            if (!StringUtil.isInt(var3[1])) {
               Message.of(Messages.Number_NotOne).withPlaceholder("number", var3[1]).send(var1);
            } else {
               var2x.setMinPlayers(Math.max(1, Integer.parseInt(var3[1])));
               var2x.save();
               Message.of(Messages.Saved_Arena).withPlaceholder("arena", var2x.getName()).send(var1);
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
