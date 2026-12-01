package de.marcely.bedwars.event.player;

import de.marcely.bedwars.util.TeamInfo.VisibilityRule;
import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.tools.NMSHelper;
import java.time.Instant;
import java.util.Collections;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.HubOption;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.entity.NPC;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.network.packet.BasePacketListener;
import de.marcely.bedwars.network.packet.NettyInjection;
import de.marcely.bedwars.util.TeamInfo;

public final class PlayerJoin implements Listener {
   @EventHandler(priority = EventPriority.NORMAL)
   public void onPlayerJoin(PlayerJoinEvent var1) {
      Player var2 = var1.getPlayer();
      UUID var3 = var2.getUniqueId();
      if (!ConfigValue.server_joinquitmessage_enabled) {
         var1.setJoinMessage("");
      }

      if (var2.isOnline()) {
         NettyInjection var4 = new NettyInjection(var2, BasePacketListener.Wb);
         var4.inject();
         Service.weakMetadataStore.set(var2, Key.NETTY_INJECTION, var4);
         Service.bungeecordManager.requestServerName();
         if (Permissions.ADMIN.has(var2) && Service.webServiceCommunication.isUpdateAvailable()) {
            var2.sendMessage(Message.of(Messages.newUpdate).done(var2) + ChatColor.BLUE + " [" + Service.webServiceCommunication.getLatestVersion() + "]");
         }

         Service.playerStatsStorage.saveIfDirty(var3);
         Service.playerPropertiesStorage.saveIfDirty(var3);
         Service.playerAchievementsStorage.saveIfDirty(var3);
         Service.playerPropertiesStorage.getOrLoad(var2, var1x -> {
            var1x.set("bedwars:username", BukkitUtil.getRealName(var2));
            var1x.set("bedwars:last_login", "" + System.currentTimeMillis());
         });
         Service.weakMetadataStore.set(var2, Key.LOGIN_TIME, Instant.now());
         if (!NPC.isMannequinSupported()) {
            TeamInfo var5 = new TeamInfo();
            var5.setName(TeamInfo.formatTeamName("hn"));
            var5.setEntries(Collections.singleton("§4§2§0"));
            var5.setNameTagVisibility(VisibilityRule.NEVER);
            Version.getHandler().sendScoreboardTeam(Collections.singleton(var2), var5);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void onPlayerJoinLate(PlayerJoinEvent var1) {
      final Player var2 = var1.getPlayer();
      if (var2.isOnline()) {
         Service.inventoryDataProvider.restoreInventory(var2, HubOption.TELEPORT);
         Arena var3 = Service.arenasContainer.getArenaAt(var1.getPlayer().getLocation());
         if (var3 != null) {
            Service.teleportationProcessor.teleportToHub(var1.getPlayer(), false);
         }

         BukkitUtil.showToActivePlayers(var2);
         if (!Service.rejoinManager.handlePendingRemoteRejoin(var2)) {
            if (ConfigValue.autojoin_enabled && !ConfigValue.autojoin_only_send_back) {
               final Arena var4 = Service.arenasContainer.resolveLocalArena(ConfigValue.autojoin_arena);
               if (var4 != null) {
                  Bukkit.getScheduler().scheduleSyncDelayedTask(MBedwars.instance, new Runnable() {
                     @Override
                     public void run() {
                        if (var2.isOnline()) {
                           if (var2.isDead()) {
                              NMSHelper.get().simulatePlayerClickingRespawn(var2);
                           }

                           if (ConfigValue.autojoin_way == de.marcely.bedwars.config.ConfigTypes.KickBehaviour.Kick) {
                              String var1x = var4.tryJoinOrRejoin(var2, AddPlayerCause.AUTO_JOIN);
                              if (var1x != null) {
                                 var2.kickPlayer(var1x);
                              }
                           } else if (ConfigValue.autojoin_way == de.marcely.bedwars.config.ConfigTypes.KickBehaviour.BungeeCord) {
                              String var2x = var4.tryJoinOrRejoin(var2, AddPlayerCause.AUTO_JOIN);
                              if (var2x != null) {
                                 var2.sendMessage(var2x);
                                 Service.bungeecordManager.sendToServer(var2, ConfigValue.autojoin_way_bungeecord_lobby);
                              }
                           } else if (ConfigValue.autojoin_way == de.marcely.bedwars.config.ConfigTypes.KickBehaviour.Nothing) {
                              String var3x = var4.tryJoinOrRejoin(var2, AddPlayerCause.AUTO_JOIN);
                              if (var3x != null) {
                                 var2.sendMessage(var3x);
                              }
                           }
                        }
                     }
                  }, 10L);
               } else {
                  var2.kickPlayer(Message.of(Messages.NotFound_Arena).withPlaceholder("arena", ConfigValue.autojoin_arena).done(var2));
               }
            }
         }
      }
   }
}
