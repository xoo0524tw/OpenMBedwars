package de.marcely.bedwars.command.arena.team;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaTeamGetBedCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = String.join(" ", var3);
         Team var5 = Team.getByName(var4);
         if (var5 == null) {
            Message.of(Messages.NotAvailable_Color).withPlaceholder("color", var4).send(var1);
         } else {
            BukkitUtil.giveItem((Player)var1, var5.newItemInstance(var1));
            Message.of(Messages.Get_Bed).withPlaceholder("color", var5.getDisplayName(var1)).withPlaceholder("colorcode", "" + var5.getBungeeChatColor()).send(var1);
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return var2.length == 0 ? this.completeTeams(var1) : this.completeTeams(var1, String.join(" ", var2), var2.length - 1);
   }
}
