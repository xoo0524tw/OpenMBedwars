package de.marcely.bedwars.network.web;

import de.marcely.bedwars.network.web.packet.login.WebLoginUserInfoPacket.PluginEntry;
import java.net.NetworkInterface;
import java.util.Enumeration;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.storage.StorageType;
import de.marcely.bedwars.network.web.packet.WebAvailableUpdateAnnouncementPacket;
import de.marcely.bedwars.network.web.packet.WebMessagePacket;
import de.marcely.bedwars.network.web.packet.library.WebDownloadLibraryReplyPacket;
import de.marcely.bedwars.network.web.packet.library.WebGetAvailableLibrariesReplyPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginReplyPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginState;
import de.marcely.bedwars.network.web.packet.login.WebLoginUserInfoPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginUserInfoReplyPacket;

public final class BasicWebPacketReceiveHandler extends WebPacketReceiveHandler {
   private final WebProtocolManager protocolManager;
   private boolean librariesHandled = false;

   public BasicWebPacketReceiveHandler(WebProtocolManager var1) {
      this.protocolManager = var1;
   }

   @Override
   public void handleLoginReply(WebLoginReplyPacket var1) {
      switch (var1.result) {
         case -1:
            this.protocolManager.setLoginState(WebLoginState.LOGIN_2);
            WebLoginUserInfoPacket var2 = new WebLoginUserInfoPacket();
            var2.metricsEnabled = ConfigValue.metrics && !Service.initSetupHandler.isSetupRequired();
            if (var2.metricsEnabled) {
               var2.bukkitVersion = Bukkit.getBukkitVersion();
               var2.mcVersionName = Version.getInfo().getVersion().name();
               var2.onlinePlayersCount = Bukkit.getOnlinePlayers().size();
               var2.playingPlayersCount = Service.arenasContainer.getPlayingPlayers().size();
               var2.maxPlayersCount = Bukkit.getMaxPlayers();
               var2.majorVersion = Version.getInfo().getMajorVersion();
               var2.patchVersion = Version.getInfo().getPatchVersion();
               var2.revision = Version.getInfo().getRevision();
               var2.arenasCount = Service.arenasContainer.getAll().size();
               var2.remoteStorage = ConfigValue.storage_type != StorageType.LOCAL;
               var2.storageType = ConfigValue.storage_type;
               var2.ipDisplay = ConfigValue.ip_display;
               var2.languageFile = ConfigValue.language_file;
               Plugin[] var3 = Bukkit.getPluginManager().getPlugins();
               var2.plugins = new PluginEntry[var3.length];

               for (int var4 = 0; var4 < var3.length; var4++) {
                  var2.plugins[var4] = PluginEntry.fromPlugin(var3[var4]);
               }

               try {
                  Enumeration var6 = NetworkInterface.getNetworkInterfaces();

                  while (var6.hasMoreElements()) {
                     var2.macAddress = ((NetworkInterface)var6.nextElement()).getHardwareAddress();
                     if (var2.macAddress != null) {
                        break;
                     }
                  }
               } catch (Exception var5) {
               }
            }

            this.protocolManager.sendPacket(var2);
            break;
         case 0:
         case 2:
         default:
            this.protocolManager.disconnect(de.marcely.bedwars.network.web.WebConnection.DisconnectReason.LOGIN_FAIL_ERROR);
            break;
         case 1:
            this.protocolManager.disconnect(de.marcely.bedwars.network.web.WebConnection.DisconnectReason.LOGIN_FAIL_UNSUPPORTED_PROTOCOL);
            break;
         case 3:
            this.protocolManager.disconnect(de.marcely.bedwars.network.web.WebConnection.DisconnectReason.LOGIN_FAIL_UNSUPPORTED_BEDWARS);
      }
   }

   @Override
   public void handleLoginUserInfoReply(WebLoginUserInfoReplyPacket var1) {
      switch (var1.result) {
         case -1:
            this.protocolManager.setLoginState(WebLoginState.CONNECTED);
            this.protocolManager.getConnection().onAuthenticated();
            break;
         case 1:
            this.protocolManager.disconnect(de.marcely.bedwars.network.web.WebConnection.DisconnectReason.LOGIN_FAIL_BANNED);
            break;
         default:
            this.protocolManager.disconnect(de.marcely.bedwars.network.web.WebConnection.DisconnectReason.LOGIN_FAIL_ERROR);
      }
   }

   @Override
   public void handleGetAvailableLibrariesReply(WebGetAvailableLibrariesReplyPacket var1) {
      if (!this.librariesHandled) {
         this.librariesHandled = true;
         this.protocolManager.getConnection().onAvailableModules(var1.modules);
      }
   }

   @Override
   public void handleDownloadLibraryReply(WebDownloadLibraryReplyPacket var1) {
      DownloadCallback var2 = (DownloadCallback)this.protocolManager.downloadCallbacks.get(var1.requestId);
      if (var2 != null) {
         this.protocolManager.downloadCallbacks.remove(var1.requestId);
         var2.onChunkReceived(var1.data, this.protocolManager.downloadCallbacks.size());
      }
   }

   @Override
   public void handleAvailableUpdateAnnouncement(WebAvailableUpdateAnnouncementPacket var1) {
      this.protocolManager.getConnection().onUpdateCheckResult(var1.name.length() > 1, var1.name);
   }

   @Override
   public void handleMessage(WebMessagePacket var1) {
      switch (var1.level) {
         case 0:
            Console.infoWebService("SERVER MESSAGE: " + var1.message);
            break;
         case 16:
            Console.warnWebService("SERVER MESSAGE: " + var1.message);
            break;
         case 17:
            Console.warnWebService("SERVER MESSAGE: " + var1.message);
      }
   }
}
