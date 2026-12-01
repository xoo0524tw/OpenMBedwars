package de.marcely.bedwars.command.player;

import de.marcely.bedwars.api.arena.RejoinPlayerCause;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class RejoinCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      Player var4 = (Player)var1;
      BukkitTask var5 = Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> Message.of(Messages.Rejoin_Trying).send(var4), 1L);
      Service.rejoinManager.rejoinPlayer(var4, RejoinPlayerCause.COMMAND, var2x -> {
         var5.cancel();
         if (!var2x.isPresent()) {
            Message.of(Messages.Rejoin_Success).send(var4);
         } else {
            ((RejoinPlayerIssue)var2x.get()).getMessage().send(var4);
         }
      });
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }
}
