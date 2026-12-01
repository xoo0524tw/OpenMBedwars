package de.marcely.bedwars.event.player;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.network.packet.NettyInjection;

public final class PlayerQuit implements Listener {
   @EventHandler
   public void onPlayerQuit(PlayerQuitEvent var1) {
      Player var2 = var1.getPlayer();
      UUID var3 = var2.getUniqueId();
      NettyInjection var4 = (NettyInjection)Service.weakMetadataStore.get(var2, Key.NETTY_INJECTION);
      if (var4 != null) {
         var4.uninject();
      }

      if (!ConfigValue.server_joinquitmessage_enabled) {
         var1.setQuitMessage("");
      }

      Arena var5 = Service.arenasContainer.getArenaByPlayer(var2);
      if (var5 != null) {
         var5.getPlayersHandler().kickPlayer(var2, KickReason.SERVER_DISCONNECT);
         if (var5.getStatus() == ArenaStatus.RUNNING) {
            Service.playerAchievementsStorage.getOrLoadSync(var2, var0 -> var0.earn(DefaultPlayerAchievement.RAGE_QUIT));
         }
      }

      Service.spectatorsContainer.kickSpectator(var2, KickSpectatorReason.SERVER_DISCONNECT);
      Service.playerStatsStorage.saveIfDirty(var3);
      Service.playerAchievementsStorage.saveIfDirty(var3);
      Service.playerPropertiesStorage.saveIfDirty(var3);
      Service.setupGUIManager.clearSession(var2);
      Service.scoreboardHandler.hide(var2);
      Service.storageConnector.getGenericHandler().unlockPlayer(var2.getUniqueId());
      Service.rejoinManager.cancelSession(var2);
      Service.playerArmorInvisibilityHandler.removePlayer(var2);
      Service.teleportationProcessor.completeHubTeleport(var2);
      Service.weakMetadataStore.removeAll(var2);
   }
}
