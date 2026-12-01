package de.marcely.bedwars.message;

import de.marcely.bedwars.core.RejoinManager.RejoinSession;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.api.event.player.AsyncPlayerRejoinPullArenaEvent;
import java.util.LinkedHashSet;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.network.bungee.BungeecordManager;
import de.marcely.bedwars.network.bungee.RejoinReplyMessage;
import de.marcely.bedwars.network.bungee.RejoinRequestMessage;

public final class BaseMessageHandler implements MessageHandler {
   private final BungeecordManager bungeecordManager;

   public BaseMessageHandler(BungeecordManager var1) {
      this.bungeecordManager = var1;
   }

   public void handleRejoinReply(RejoinReplyMessage var1) {
      Player var2 = Bukkit.getPlayer(var1.playerUUID);
      if (var2 != null) {
         RejoinSession var3 = Service.rejoinManager.getSession(var2);
         if (var3 != null && var3.sessionId == var1.requestId) {
            var3.complete(var1.allowed ? null : var1.issue);
         }
      }
   }

   public void handleRejoinRequest(RejoinRequestMessage var1) {
      RejoinReplyMessage var2 = new RejoinReplyMessage();
      var2.playerUUID = var1.playerUUID;
      var2.requestId = var1.requestId;
      var2.allowed = false;

      try {
         Arena var3 = Service.arenasContainer.getArenaByExactName(var1.arenaName);
         if (var3 == null) {
            var2.issue = RejoinPlayerIssue.NOT_ACTIVE;
            return;
         }

         QuitPlayerMemory var4 = (QuitPlayerMemory)var3.getQuitPlayerMemories().get(var1.playerUUID);
         LinkedHashSet var5 = new LinkedHashSet(2);
         if (var3.getStatus() != ArenaStatus.RUNNING) {
            var5.add(RejoinPlayerIssue.NOT_ACTIVE);
         }

         if (var4 == null) {
            var5.add(RejoinPlayerIssue.NOT_VALID_PLAYER);
         } else if (!var4.isRejoinPermitted()) {
            var5.add(RejoinPlayerIssue.NOT_PERMITTED);
         }

         AsyncPlayerRejoinPullArenaEvent var6 = new AsyncPlayerRejoinPullArenaEvent(var1.playerUUID, var3.getApiArena(), var1.sourceServer, var5);
         Bukkit.getPluginManager().callEvent(var6);
         if (!var6.hasIssues()) {
            var2.allowed = true;
            Service.rejoinManager.queuePendingRemoteRejoin(var1.playerUUID, var1.arenaName, var1.cause, var1.sourceServer);
            return;
         }

         var2.issue = (RejoinPlayerIssue)var5.iterator().next();
      } finally {
         this.bungeecordManager.getTransmitter().sendMessage(var2, var1.sourceServer, 5L);
      }
   }

   public void sendRejoinRequest(String var1, RejoinSession var2) {
      RejoinRequestMessage var3 = new RejoinRequestMessage();
      var3.requestId = var2.sessionId;
      var3.playerUUID = var2.player.getUniqueId();
      var3.arenaName = var2.arenaName;
      var3.cause = var2.cause;
      this.bungeecordManager.getTransmitter().sendMessage(var3, var1, 5L);
   }
}
