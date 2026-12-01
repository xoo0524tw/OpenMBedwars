package de.marcely.bedwars.command.admin;

import de.marcely.bedwars.api.arena.KickReason;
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

public final class KickCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length == 0) {
         Message.of(Messages.Usage).withPlaceholder("usage", var2).send(var1);
      } else {
         Player var4 = BukkitUtil.getPlayerByRealName(var3[0]);
         if (var4 == null) {
            Message.of(Messages.NotFound_Player).withPlaceholder("player", var3[0]).send(var1);
         } else {
            Arena var5 = Service.arenasContainer.getArenaByPlayer(var4);
            if (var5 == null) {
               Message.of(Messages.Not_Ingame_Player).withPlaceholder("player", var4.getName()).send(var1);
            } else {
               var5.getPlayersHandler().kickPlayer(var4, KickReason.KICK);
               Message.of(Messages.Kicked_Player).withPlaceholder("player", var4.getName()).withPlaceholder("arena", var5.getName()).send(var1);
               Message.of(Messages.Kicked_Player_ToPlayer).send(var4);
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completePlayers();
      } else {
         return var2.length == 1 ? this.completePlayers(var2[0]) : Collections.emptyList();
      }
   }
}
