package de.marcely.bedwars.gui.item.handler;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.game.lobby.LobbyItem;
import de.marcely.bedwars.api.game.lobby.LobbyItemHandlerType;
import java.util.IdentityHashMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class LeaveItemHandler extends DefaultLobbyItemHandler {
   private final Map<Player, BukkitTask> pendingLeaveTasks = new IdentityHashMap<>();

   public LeaveItemHandler() {
      super(LobbyItemHandlerType.LEAVE);
   }

   @Override
   public void handleUse(Player var1, Arena var2, LobbyItem var3) {
      if (ConfigValue.lobby_leaveitem_time <= 0) {
         Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
            Sounds.LOBBY_LEAVE.play(var1);
            var2.kickPlayer(var1, KickReason.LEAVE);
         }, 1L);
      } else {
         BukkitTask var4;
         if ((var4 = this.pendingLeaveTasks.remove(var1)) != null) {
            var4.cancel();
            var1.sendMessage(Message.of(Messages.Lobby_Item_Leave_Cancel).done(var1));
         } else {
            var4 = Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
               if (this.pendingLeaveTasks.remove(var1) != null) {
                  if (Service.arenasContainer.getArenaByPlayer(var1) == var2.getNative()) {
                     if (var2.getStatus() == ArenaStatus.LOBBY) {
                        Sounds.LOBBY_LEAVE.play(var1);
                        var2.kickPlayer(var1, KickReason.LEAVE);
                     }
                  }
               }
            }, 20L * ConfigValue.lobby_leaveitem_time);
            this.pendingLeaveTasks.put(var1, var4);
            Message.of(Messages.Lobby_Item_Leave_Use).withPlaceholder("time", ConfigValue.lobby_leaveitem_time).send(var1);
         }
      }
   }

   @Override
   public boolean isVisible(Player var1, Arena var2, LobbyItem var3) {
      if (ConfigValue.lobby_leaveitem_time <= 0) {
         return true;
      }

      double var4 = var2.getLobbyTimeRemaining();
      return var4 == -1.0 || var4 > ConfigValue.lobby_leaveitem_time + 1;
   }
}
