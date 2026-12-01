package de.marcely.bedwars.command.arena.team;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.location.XYZYP;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaTeamSetSpawnCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = String.join(" ", var3);
         Team var5 = Team.getByName(var4);
         if (var5 == null) {
            Message.of(Messages.NotAvailable_Color).withPlaceholder("color", var4).send(var1);
         } else {
            Location var6 = ((Player)var1).getLocation();
            List<Arena> var7 = Service.arenasContainer.getArenasAt(var6);
            if (var7.isEmpty()) {
               Message.of(Messages.NoArenaAtPos).send(var1);
            } else if (var7.size() >= 2) {
               Message.of(Messages.MultipleArenasAtPos).withPlaceholder("arenas", String.join(", ", var7.stream().map(var0 -> var0.getName()).toArray(String[]::new))).send(var1);
            } else {
               Arena var8 = (Arena)var7.get(0);
               if (!var8.getRegenerationType().isNormal()) {
                  Message.of(Messages.ArenaType_NotSupported).withPlaceholder("type", var8.getRegenerationType().name()).withPlaceholder("name", var8.getName()).send(var1);
               } else if (!var8.getTeamsHandler().getEnabledTeams().contains(var5)) {
                  Message.of(Messages.Team_NotAddedYet)
                     .withPlaceholder("team", var5.getDisplayName(var1))
                     .withPlaceholder("teamcolor", "" + var5.getBungeeChatColor())
                     .withPlaceholder("arena", var8.getName())
                     .send(var1);
               } else {
                  var8.getTeamsHandler().setSpawnLocation(new XYZYP(var6), var5);
                  var8.save();
                  Message.of(Messages.Changed_TeamSpawn).withPlaceholder("color", var5.getDisplayName(var1)).withPlaceholder("colorcode", "" + var5.getBungeeChatColor()).send(var1);
               }
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return var2.length == 0 ? this.completeTeams(var1) : this.completeTeams(var1, String.join(" ", var2), var2.length - 1);
   }
}
