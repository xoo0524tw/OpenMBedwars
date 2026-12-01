package de.marcely.bedwars.command.arena.team;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaTeamGetAllBedsCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = String.join(" ", var3);
         Arena var5 = Service.arenasContainer.resolveLocalArena(var4);
         if (var5 == null) {
            Messages.sendArenaNotFound(var1, var4);
         } else {
            Player var6 = (Player)var1;

            for (Team var8 : var5.getTeamsHandler().getEnabledTeams()) {
               BukkitUtil.giveItem(var6, var8.newItemInstance(var6));
            }

            Message.of(Messages.GetAllBeds).withPlaceholder("arena", var5.getName()).send(var1);
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenas();
      } else {
         return var2.length == 1 ? this.completeArenas(var2[0]) : Collections.emptyList();
      }
   }
}
