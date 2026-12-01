package de.marcely.bedwars.command.arena.setup;

import de.marcely.bedwars.api.arena.ArenaTimeType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaSetTimeTypeCommand extends BaseCommandHandlerWrappedSender {
   public void onFire(CommandSenderWrapper var1, String var2, String[] var3) {
      if (var3.length < 2) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         this.resolveLocalOrForwardArena(var1, var3, 0, var2x -> {
            try {
               ArenaTimeType var3x = ArenaTimeType.valueOf(var3[1].toUpperCase());
               var2x.setTimeType(var3x);
               var2x.save();
               Message.of(Messages.Saved_Arena).withPlaceholder("arena", var2x.getName()).send(var1);
            } catch (IllegalArgumentException var4) {
               Message.of(Messages.Unknown_Argument).send(var1);
            }
         });
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSenderWrapper var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenas();
      } else {
         return var2.length == 1
            ? Arrays.stream(ArenaTimeType.values()).map(var0 -> var0.name().toLowerCase()).collect(Collectors.toList())
            : Collections.emptyList();
      }
   }
}
