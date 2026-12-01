package de.marcely.bedwars.command.arena.spawner;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.location.XYZ;
import java.util.Collections;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.arena.spawner.Spawner;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaSpawnerAddCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         DropType var4 = DropType.findByNameOrId(var3[0], var1);
         if (var4 == null) {
            Message.of(Messages.Unknown_Spawner).withPlaceholder("spawner", var3[0]).send(var1);
         } else {
            Location var5 = ((Player)var1).getLocation();
            List<Arena> var6 = Service.arenasContainer.getArenasAt(var5);
            if (var6.isEmpty()) {
               Message.of(Messages.NoArenaAtPos).send(var1);
            } else if (var6.size() >= 2) {
               Message.of(Messages.MultipleArenasAtPos).withPlaceholder("arenas", String.join(", ", var6.stream().map(var0 -> var0.getName()).toArray(String[]::new))).send(var1);
            } else {
               Arena var7 = (Arena)var6.get(0);
               if (!var7.getRegenerationType().isNormal()) {
                  Message.of(Messages.ArenaType_NotSupported).withPlaceholder("type", var7.getRegenerationType().name()).withPlaceholder("name", var7.getName()).send(var1);
               } else {
                  var7.addSpawner(Spawner.create(var4, var7, new XYZ(var5)));
                  var7.save();
                  Message.of(Messages.Added_Spawner).withPlaceholder("spawnertype", ChatColor.stripColor(var4.getName(var1))).withPlaceholder("arena", var7.getName()).send(var1);
               }
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completeDropTypes();
      } else {
         return var2.length == 1 ? this.completeDropTypes(var2[0]) : Collections.emptyList();
      }
   }
}
