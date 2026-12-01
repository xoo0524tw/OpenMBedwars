package de.marcely.bedwars.command.arena.spawner;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaSpawnerListCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = String.join(" ", var3);
         Arena var5 = Service.arenasContainer.resolveLocalArena(var4);
         if (var5 == null) {
            Messages.sendArenaNotFound(var1, var4);
         } else if (!var5.getRegenerationType().isNormal()) {
            Message.of(Messages.ArenaType_NotSupported).withPlaceholder("type", var5.getRegenerationType().name()).withPlaceholder("name", var5.getName()).send(var1);
         } else {
            Message.of(Messages.List_Spawners)
               .withPlaceholder("arena", var5.getName())
               .withPlaceholder(
                  "spawners",
                  String.join(
                     ", ",
                     Registry.DROP_TYPE
                        .getValues()
                        .stream()
                        .map(var2x -> ChatColor.stripColor(var2x.getName(var1)) + " [" + var5.getSpawnersByType(var2x).length + "]")
                        .toArray(String[]::new)
                  )
               )
               .send(var1);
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

   public Integer getContentAmount(CommandSender var1) {
      return Registry.DROP_TYPE.size();
   }
}
