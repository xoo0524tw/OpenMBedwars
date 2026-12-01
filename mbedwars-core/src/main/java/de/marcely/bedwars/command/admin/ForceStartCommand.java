package de.marcely.bedwars.command.admin;

import de.marcely.bedwars.api.arena.ArenaStatus;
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

public final class ForceStartCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      Arena var4 = Service.arenasContainer.getArenaByPlayer((Player)var1);
      if (var4 == null) {
         Message.of(Messages.Not_Ingame).send(var1);
      } else if (var4.getStatus() == ArenaStatus.RUNNING) {
         Message.of(Messages.JoinMessage_running).withPlaceholder("arena", var4.getName()).send(var1);
      } else if (var4.getStatus() != ArenaStatus.LOBBY) {
         Message.of(Messages.JoinMessage_stopped).withPlaceholder("arena", var4.getName()).send(var1);
      } else {
         var4.forceStart((Player)var1);
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
