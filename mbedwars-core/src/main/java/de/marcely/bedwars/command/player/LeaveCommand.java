package de.marcely.bedwars.command.player;

import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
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

public final class LeaveCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      Player var4 = (Player)var1;
      Arena var5 = Service.arenasContainer.getArenaByPlayer(var4);
      if (var5 != null) {
         var5.getPlayersHandler().kickPlayer((Player)var1, KickReason.LEAVE);
      } else if (Service.spectatorsContainer.isSpectating(var4)) {
         Service.spectatorsContainer.kickSpectator(var4, KickSpectatorReason.LEAVE);
      } else {
         Message.of(Messages.Not_Ingame).send(var1);
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
