package de.marcely.bedwars.command.arena.setup;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.command.BaseCommandHandlerWrappedSender;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaSetIconCommand extends BaseCommandHandlerWrappedSender {
   public void onFire(CommandSenderWrapper var1, String var2, String[] var3) {
      if (var3.length < 2) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         this.resolveLocalOrForwardArena(var1, var3, 0, var2x -> {
            String var3x = String.join(" ", Arrays.copyOfRange(var3, 1, var3.length));
            ItemStack var4 = ItemStackUtil.parseItemStack(var3x);
            if (var4 != null && var4.getItemMeta() != null) {
               var2x.setIcon(var4);
               var2x.save();
               Message.of(Messages.Saved_Arena).withPlaceholder("arena", var2x.getName()).send(var1);
            } else {
               Message.of(Messages.Unknown_Block).withPlaceholder("block", var3x).send(var1);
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
