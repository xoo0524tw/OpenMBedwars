package de.marcely.bedwars.command.arena.setup;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.location.XYZYP;
import java.util.Collections;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaSetSpectatorSpawnCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      Location var4 = ((Player)var1).getLocation();
      List<Arena> var5 = Service.arenasContainer.getArenasAt(var4);
      if (var5.isEmpty()) {
         Message.of(Messages.NoArenaAtPos).send(var1);
      } else if (var5.size() >= 2) {
         Message.of(Messages.MultipleArenasAtPos).withPlaceholder("arenas", String.join(", ", var5.stream().map(var0 -> var0.getName()).toArray(String[]::new))).send(var1);
      } else {
         Player var6 = (Player)var1;
         Arena var7 = (Arena)var5.get(0);
         if (!var7.getRegenerationType().isNormal()) {
            Message.of(Messages.ArenaType_NotSupported).withPlaceholder("type", var7.getRegenerationType().name()).withPlaceholder("name", var7.getName()).send(var1);
         } else if (var7.getGameWorld() == null) {
            var7.sendWorldProblemHint(var6);
         } else if (!var6.getWorld().equals(var7.getGameWorld())) {
            Message.of(Messages.NotSameWorld_Arena).withPlaceholder("arena", var7.getName()).withPlaceholder("world", var7.getGameWorld().getName()).send(var6);
         } else {
            var7.setSpectatorLocation(new XYZYP(var6.getLocation()));
            var7.save();
            Message.of(Messages.Saved_Arena).withPlaceholder("arena", var7.getName()).send(var1);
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
