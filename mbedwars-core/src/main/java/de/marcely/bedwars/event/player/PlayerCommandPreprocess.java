package de.marcely.bedwars.event.player;

import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import java.util.Arrays;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class PlayerCommandPreprocess implements Listener {
   @EventHandler(priority = EventPriority.HIGH)
   public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent var1) {
      String var2 = StringUtil.split(var1.getMessage(), ' ')[0].toLowerCase();
      Player var3 = var1.getPlayer();
      if (ConfigValue.allowcommand_stats && var2.equals("/stats")) {
         if (ConfigValue.allowcommand_stats_global || Service.arenasContainer.isPlaying(var3)) {
            SubCommand var7 = Service.baseCommandExecutor.getCommandsCollection().getCommand("stats");
            if (var7 != null) {
               String[] var5 = StringUtil.split(var1.getMessage(), ' ');
               var5 = Arrays.copyOfRange(var5, 1, var5.length);
               var1.setCancelled(true);
               var7.getHandler().onFire(var3, "/mbedwars stats", var5);
            }
         }
      } else if (ConfigValue.hubcommands.contains(var2)) {
         Arena var6 = Service.arenasContainer.getArenaByPlayer(var3);
         if (var6 != null) {
            var6.getPlayersHandler().kickPlayer(var3, KickReason.LEAVE);
            var1.setCancelled(true);
         } else if (Service.spectatorsContainer.isSpectating(var3)) {
            Service.spectatorsContainer.kickSpectator(var3, KickSpectatorReason.LEAVE);
            var1.setCancelled(true);
         }
      } else {
         Runnable var4 = () -> {
            if (!Permissions.BYPASS_BLOCKED_COMANDS.has(var3)) {
               Message.of(Messages.Command_Blocked).send(var3);
               var1.setCancelled(true);
            }
         };
         switch (ConfigValue.blocked_commands_mode) {
            case BLACKLIST:
               if (ConfigValue.blocked_commands.contains(var2) && (Service.arenasContainer.isPlaying(var3) || Service.spectatorsContainer.isSpectating(var3))) {
                  var4.run();
                  return;
               }
               break;
            case WHITELIST:
               if (!ConfigValue.blocked_commands.contains(var2) && (Service.arenasContainer.isPlaying(var3) || Service.spectatorsContainer.isSpectating(var3))) {
                  var4.run();
                  return;
               }
         }
      }
   }
}
