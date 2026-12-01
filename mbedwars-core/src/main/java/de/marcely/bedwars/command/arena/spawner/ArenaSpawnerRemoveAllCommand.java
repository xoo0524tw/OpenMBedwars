package de.marcely.bedwars.command.arena.spawner;

import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.arena.spawner.Spawner;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class ArenaSpawnerRemoveAllCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         Arena var4 = Service.arenasContainer.resolveLocalArena(var3[0]);
         if (var4 == null) {
            Messages.sendArenaNotFound(var1, var3[0]);
         } else if (!var4.getRegenerationType().isNormal()) {
            Message.of(Messages.ArenaType_NotSupported).withPlaceholder("type", var4.getRegenerationType().name()).withPlaceholder("name", var4.getName()).send(var1);
         } else if (var4.getGameWorld() == null) {
            String var9 = var4.getRegenerationType() == RegenerationType.REGION ? "setcorners" : "setworld";
            Message.of(Messages.Problem_Arena_World).withPlaceholder("arena", var4.getName()).send(var1);
            var1.sendMessage(Message.of(Messages.FixProblemWith).done(var1) + "/" + this.getBukkitLabel(var2) + " arena " + var9 + " " + var4.getName());
         } else {
            int var5 = 0;
            if (var3.length >= 2) {
               DropType var6 = DropType.findByNameOrId(var3[1], var1);
               if (var6 == null) {
                  Message.of(Messages.Unknown_Spawner).withPlaceholder("spawner", var3[0]).send(var1);
                  return;
               }

               for (Spawner var8 : new ArrayList<>(var4.getSpawners())) {
                  if (var8.getInternalDropType() == var6) {
                     var8.remove();
                     var5++;
                  }
               }
            } else {
               var5 = var4.getSpawners().size();

               for (Spawner var11 : new ArrayList<>(var4.getSpawners())) {
                  var11.remove();
               }
            }

            var4.save();
            Message.of(Messages.Removed_Spawners).withPlaceholder("number", StringUtil.formatNumber(var5)).withPlaceholder("arena", var4.getName()).send(var1);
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
