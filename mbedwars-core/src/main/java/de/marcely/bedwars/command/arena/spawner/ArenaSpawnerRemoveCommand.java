package de.marcely.bedwars.command.arena.spawner;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spawner.Spawner;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class ArenaSpawnerRemoveCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      Location var4 = ((Player)var1).getLocation();
      List<Arena> var5 = Service.arenasContainer.getArenasAt(var4);
      if (var5.isEmpty()) {
         Message.of(Messages.NoArenaAtPos).send(var1);
      } else if (var5.size() >= 2) {
         Message.of(Messages.MultipleArenasAtPos).withPlaceholder("arenas", String.join(", ", var5.stream().map(var0 -> var0.getName()).toArray(String[]::new))).send(var1);
      } else {
         Arena var6 = (Arena)var5.get(0);
         if (!var6.getRegenerationType().isNormal()) {
            Message.of(Messages.ArenaType_NotSupported).withPlaceholder("type", var6.getRegenerationType().name()).withPlaceholder("name", var6.getName()).send(var1);
         } else {
            Spawner[] var7 = var6.getSpawnersAt(var4);
            Arrays.stream(var7).forEach(var0 -> var0.remove());
            var6.save();
            Message.of(Messages.Removed_Spawners).withPlaceholder("number", StringUtil.formatNumber(var7.length)).withPlaceholder("arena", var6.getName()).send(var1);
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
