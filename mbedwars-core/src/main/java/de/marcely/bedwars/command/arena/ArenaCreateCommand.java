package de.marcely.bedwars.command.arena;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ArenaCreateCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length < 2) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         String var4 = var3[0];
         if (!Arena.isValidName(var4)) {
            Message.of(Messages.ArenaName_Contains_IllegalChars).send(var1);
         } else if (BedwarsAPI.getGameAPI().getArenaByExactName(var4) != null) {
            Message.of(Messages.Exists_Arena).withPlaceholder("arena", var4).send(var1);
         } else {
            RegenerationType var5 = RegenerationType.fromId(var3[1]);
            if (var5 == null) {
               Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
            } else {
               Player var6 = (Player)var1;
               Arena var7 = new Arena();
               var7.setName(var4);
               var7.setRegenerationType(var5);
               Service.setupGUIManager.openConfigurePage(var6, var7, null, true, () -> {
                  if (BedwarsAPI.getGameAPI().getArenaByExactName(var7.getName()) != null) {
                     Message.of(Messages.Exists_Arena).withPlaceholder("arena", var7.getName()).send(var1);
                  } else {
                     Service.arenasContainer.registerArena(var7, var6);
                     var7.save();
                     Message.of(Messages.Create_Arena).withPlaceholder("arena", var7.getName()).send(var1);
                  }
               });
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return var2.length == 2 ? this.completeOptions(var2[1], "region", "world", "voting") : Collections.emptyList();
   }
}
