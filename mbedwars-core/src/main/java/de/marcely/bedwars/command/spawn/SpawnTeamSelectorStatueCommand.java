package de.marcely.bedwars.command.spawn;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.gui.item.TeamSelectorController;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class SpawnTeamSelectorStatueCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 1) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = String.join(" ", var3);
         Team var5 = Team.getByName(var4);
         if (var5 == null) {
            Message.of(Messages.NotAvailable_Color).withPlaceholder("color", var4).send(var1);
         } else {
            Player var6 = (Player)var1;
            HologramEntity var7 = ((ImplWorldStorage)Registry.WORLD_STORAGE.get(var6.getWorld().getName()).get())
               .spawnHologram(HologramControllerType.TEAM_SELECTOR, var6.getLocation());
            TeamSelectorController var8 = (TeamSelectorController)var7.getController();
            var7.setPersistent(true);
            var8.setTeam(var5);
            var8.applyProperties();
            Message.of(Messages.Spawned_TeamSelectVillager).send(var1);
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return var2.length == 0 ? this.completeTeams(var1) : this.completeTeams(var1, String.join(" ", var2), var2.length - 1);
   }
}
