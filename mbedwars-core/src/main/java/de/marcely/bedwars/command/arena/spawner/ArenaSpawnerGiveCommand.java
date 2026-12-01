package de.marcely.bedwars.command.arena.spawner;

import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class ArenaSpawnerGiveCommand extends BaseCommandHandler {
   private SubCommand subCommand;

   @Override
   public void onRegister(SubCommand var1) {
      super.onRegister(var1);
      this.subCommand = var1;
   }

   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length <= 2 && !(var1 instanceof Player)) {
         Message.of(Messages.Usage).withPlaceholder("usage", this.subCommand.getFullName(this.getBukkitLabel(var2)) + " <type> <amount> <target>").send(var1);
      } else if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         DropType var4 = DropType.findByNameOrId(var3[0], var1);
         if (var4 == null) {
            Message.of(Messages.Unknown_Spawner).withPlaceholder("spawner", var3[0]).send(var1);
         } else {
            Object var5 = null;
            Player var11;
            if (var3.length >= 3) {
               var11 = BukkitUtil.getPlayerByRealName(var3[2]);
               if (var11 == null) {
                  Message.of(Messages.NotFound_Player).withPlaceholder("player", var3[2]).send(var1);
                  return;
               }
            } else {
               var11 = (Player)var1;
            }

            int var6 = 1;
            if (var3.length >= 2 && StringUtil.isInt(var3[1])) {
               var6 = Integer.valueOf(var3[1]);
            }

            for (ItemStack var10 : var4.getDroppingMaterials()) {
               var10.setAmount(var10.getAmount() * var6);
               BukkitUtil.giveItem(var11, var10);
            }

            Message.of(Messages.Give_Spawner).withPlaceholder("amount", "" + var6).withPlaceholder("spawner", var4.getName()).withPlaceholder("target", var11.getName()).send(var11);
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeDropTypes();
      } else if (var2.length == 1) {
         return this.completeDropTypes(var2[0]);
      } else {
         return var2.length == 3 ? this.completePlayers(var2[2]) : Collections.emptyList();
      }
   }
}
