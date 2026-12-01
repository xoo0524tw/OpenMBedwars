package de.marcely.bedwars.command.arena.team;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.location.XYZYP;
import java.util.Arrays;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaTeamTPSpawnCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 2) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         Arena var4 = Service.arenasContainer.resolveLocalArena(var3[0]);
         if (var4 == null) {
            Messages.sendArenaNotFound(var1, var3[0]);
         } else {
            String var5 = String.join(" ", Arrays.copyOfRange(var3, 1, var3.length));
            Team var6 = Team.getByName(var5);
            if (var6 == null) {
               Message.of(Messages.NotAvailable_Color).withPlaceholder("color", var5).send(var1);
            } else if (!var4.getRegenerationType().isNormal()) {
               Message.of(Messages.ArenaType_NotSupported).withPlaceholder("type", var4.getRegenerationType().name()).withPlaceholder("name", var4.getName()).send(var1);
            } else if (var4.getGameWorld() == null) {
               var4.sendWorldProblemHint(var1);
            } else if (!var4.getTeamsHandler().getEnabledTeams().contains(var6)) {
               Message.of(Messages.Team_NotAddedYet).withPlaceholder("team", var6.getDisplayName(var1)).withPlaceholder("teamcolor", "" + var6.getBungeeChatColor()).withPlaceholder("arena", var4.getName()).send(var1);
            } else {
               XYZYP var7 = var4.getTeamsHandler().getSpawnLocation(var6);
               if (var7 == null) {
                  Message.of(Messages.TeamSpawn_NotYet).withPlaceholder("team", var6.getDisplayName(var1)).withPlaceholder("arena", var4.getName()).send(var1);
               } else {
                  ((Player)var1).teleport(var7.toLocation(var4.getGameWorld()));
               }
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeArenas();
      } else {
         return var2.length == 1 ? this.completeArenas(var2[0]) : this.completeTeams(var1, String.join(" ", Arrays.copyOfRange(var2, 1, var2.length)), var2.length - 1);
      }
   }
}
