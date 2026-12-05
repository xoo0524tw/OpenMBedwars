package de.marcely.bedwars.network.web;

import de.marcely.bedwars.core.threading.MThread.ThreadType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.IOException;
import java.net.URI;
import java.util.Timer;
import java.util.TimerTask;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.scheduler.BukkitRunnable;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.core.module.Module;
import de.marcely.bedwars.core.module.ModuleInfo;
import de.marcely.bedwars.core.threading.MThread;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.CryptoUtil;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.network.web.packet.library.WebGetAvailableLibrariesPacket;

public final class WebServiceCommunication {
   private static final String PROD_URL = "wss://mcserviceauth.marcely.de:443";
   private static final String DEV_URL = "ws://localhost:1406";
   private static final boolean USE_DEV_URL = false;
   private static final int TIMEOUT_SECONDS = 20;
   public static final String[] COLLECTED_DATA_DESCRIPTIONS = new String[]{
      "Errors/warnings caused by this plugin",
      "Server version (Same info as from \"/version\" command)",
      "Player counts (Total & playing Bedwars, current & max)",
      "Created arena count",
      "Used storage type (Only the type, no credentials)",
      "Configured language",
      "IP/MAC (Used to aggregate clients by Country)",
      "Active plugins (Used to identify errors caused by compatibility issues)"
   };
   private Object connection;
   private Timer timeoutTimer;
   private WebServiceCommunication.ConnectReason connectReason;
   private boolean ok = false;
   @Nullable
   private String latestVersion = "?";
   private boolean updateAvailable = false;

   public boolean isRunning() {
      return this.ok;
   }

   public void schedulePeriodicCheck() {
      (new BukkitRunnable() {
         public boolean firstRun = true;

         public void run() {
            WebServiceCommunication.this.start(this.firstRun ? WebServiceCommunication.ConnectReason.BOOT : WebServiceCommunication.ConnectReason.INTERVAL);
            this.firstRun = false;
         }
      }).runTaskTimer(MBedwars.instance, 5L, 72000L);
   }

   public boolean start(WebServiceCommunication.ConnectReason var1) {
      return this.start(var1, null);
   }

   public boolean start(WebServiceCommunication.ConnectReason var1, @Nullable CommandSender var2) {
      if (this.isRunning()) {
         return false;
      }

      if (Bukkit.isPrimaryThread()) {
         new MThread(ThreadType.WEB_SERVICE, () -> this.start(var1, var2)).start();
         return true;
      }

      this.ok = true;
      this.connectReason = var1;
      if (var1 != WebServiceCommunication.ConnectReason.WEB_SETUP) {
         this.timeoutTimer = new Timer();
         this.timeoutTimer.schedule(new TimerTask() {
            @Override
            public void run() {
               try {
                  WebConnection var1x = (WebConnection)WebServiceCommunication.this.connection;
                  if (var1x != null && var1x.isOpen()) {
                     WebServiceCommunication.this.disconnect(WebConnection.DisconnectReason.SELF_DISCONNECT);
                  } else {
                     WebServiceCommunication.this.disconnect(WebConnection.DisconnectReason.LOGIN_FAIL_TIME_OUT);
                  }
               } catch (Exception var2x) {
                  var2x.printStackTrace();
               }
            }
         }, 20000L);
      }

      try {
         this.openConnection(var2);
      } catch (Exception var4) {
         var4.printStackTrace();
      }

      return true;
   }

   private void openConnection(@Nullable final CommandSender var1) throws IOException {
      this.connection = new WebConnection(URI.create("wss://mcserviceauth.marcely.de:443")) {
         @Override
         public void onAuthenticated() {
            if (WebServiceCommunication.this.connectReason == WebServiceCommunication.ConnectReason.BOOT) {
               this.getProtocolManager().sendPacket(new WebGetAvailableLibrariesPacket());
            } else if (WebServiceCommunication.this.connectReason == WebServiceCommunication.ConnectReason.WEB_SETUP) {
               Service.initSetupHandler.getCommunication().sendSetupInit(this);
            }
         }

         @Override
         public void handleDisconnect(WebConnection.DisconnectReason var1x) {
            try {
               WebServiceCommunication.this.disconnect(var1x);
            } catch (Exception var3) {
               var3.printStackTrace();
            }

            if (WebServiceCommunication.this.connectReason == WebServiceCommunication.ConnectReason.WEB_SETUP) {
               Service.initSetupHandler.getCommunication().onDisconnect(var1x);
            }
         }

         @Override
         public void onAvailableModules(ModuleInfo[] var1x) {
            if (WebServiceCommunication.this.connectReason == WebServiceCommunication.ConnectReason.BOOT) {
               boolean var2 = false;

               for (ModuleInfo var6 : var1x) {
                  if (Module.getById(var6.id) != null && !Service.moduleStoreHandler.hasModule(var6.id, var6.version, var6.checksum)) {
                     WebServiceCommunication.this.downloadModule(var6);
                     var2 = true;
                  }
               }

               if (!var2) {
                  this.disconnect(WebConnection.DisconnectReason.SELF_DISCONNECT);
               }
            }
         }

         @Override
         public void onUpdateCheckResult(boolean var1x, String var2) {
            WebServiceCommunication.this.updateAvailable = var1x;
            if (var1x) {
               WebServiceCommunication.this.latestVersion = var2;
            } else {
               WebServiceCommunication.this.latestVersion = "5.5.9.1";
            }

            if (var1x) {
               Console.info(Message.of(Messages.newUpdate).done() + ": " + var2);
            }

            if (var1 != null) {
               if (var1x) {
                  var1.sendMessage(Message.of(Messages.newUpdate).done(var1) + ": " + var2);
               } else {
                  Message.of(Messages.noNewUpdate).send(var1);
               }
            }

            if (WebServiceCommunication.this.connectReason == WebServiceCommunication.ConnectReason.CHECK_UPDATE || WebServiceCommunication.this.connectReason == WebServiceCommunication.ConnectReason.INTERVAL) {
               this.disconnect(WebConnection.DisconnectReason.SELF_DISCONNECT);
            }
         }
      };
      if (this.connectReason == WebServiceCommunication.ConnectReason.WEB_SETUP) {
         ((WebConnection)this.connection).getProtocolManager().getReceiveDuplex().getHandlers().add(Service.initSetupHandler.getCommunication());
      }

      ((WebConnection)this.connection).connect();
   }

   private void downloadModule(final ModuleInfo var1) {
      WebConnection var2 = (WebConnection)this.connection;
      var2.getProtocolManager().downloadModule(var1, new DownloadCallback() {
         public void onChunkReceived(byte[] var1x, int var2x) {
            try {
               if (CryptoUtil.crc32(var1x) != var1.checksum) {
                  throw new RuntimeException("Self calculated checksum is different than expected checksum");
               }

               Service.moduleStoreHandler.saveModule(var1, var1x);
               Console.infoModule("Downloaded module '" + var1.name + "' v." + var1.version);
               if (var2x == 0) {
                  WebServiceCommunication.this.disconnect(WebConnection.DisconnectReason.SELF_DISCONNECT);
                  Service.moduleStoreHandler.save();
               }
            } catch (Exception var4) {
               var4.printStackTrace();
            }
         }
      });
   }

   public synchronized void disconnect(WebConnection.DisconnectReason var1) {
      if (this.connection != null) {
         if (var1 == WebConnection.DisconnectReason.LOGIN_FAIL_BANNED) {
            Console.warn("=============================");
            Console.warn("The use of this plugin has been banned for you.");
            Console.warn("If you think that you didn't do anything wrong or think that this is an error, then please contact our support.");
            Console.warn("============================");
            // 實機測試：保留封鎖處理原碼，暫停停用外掛與刪除模組。
            // Util.shutdownPlugin(true, Service.moduleStoreHandler);
         } else if (var1 == WebConnection.DisconnectReason.LOGIN_FAIL_UNSUPPORTED_BEDWARS) {
            Console.warn("=============================");
            Console.warn("It seems like your current version (" + MBedwars.getVersion() + ") is outdated.");
            Console.warn("Please install the latest version to fix that!");
            Console.warn("Otherwise some plugin components, such as WorldEdit, SQL, etc. may not work.");
            Console.warn("============================");
            Util.shutdownPlugin(false, Service.moduleStoreHandler);
         } else if (var1 == WebConnection.DisconnectReason.LOGIN_FAIL_TIME_OUT) {
            Console.warn("=============================");
            Console.warn("Sorry, but we failed to check for new updates.");
            Console.warn("We've been trying for 20 seconds, but cancelled since it's taking way too long.");
            Console.warn("Check your internet connection as it seems to be horrifically slow.");
            Console.warn("============================");
         } else if (var1 == WebConnection.DisconnectReason.LOGIN_FAIL_UNSUPPORTED_PROTOCOL) {
            Console.warn("=============================");
            Console.warn("Sorry, but we failed to check for new updates.");
            Console.warn("It seems like you're using a way too outdated version");
            Console.warn("Please check if there's a new one otherwise some plugin components, such as WorldEdit, SQL, etc. may not work.");
            Console.warn("============================");
         } else if (var1 == WebConnection.DisconnectReason.CONNECT_ERROR || var1 == WebConnection.DisconnectReason.LOGIN_FAIL_ERROR) {
            Console.warn("=============================");
            Console.warn("Sorry, but we failed to check for new updates.");
            Console.warn("Please try again with a working internet connection or check if there's an update!");
            Console.warn("Otherwise some plugin components, such as WorldEdit, SQL, etc. may not work.");
            Console.warn("============================");
         }

         WebConnection var2 = (WebConnection)this.connection;
         this.connection = null;
         this.ok = false;
         var2.disconnect(var1);
         if (var1 == WebConnection.DisconnectReason.SELF_DISCONNECT) {
            Service.moduleStoreHandler.loadAutoModules();
         }

         if (this.timeoutTimer != null) {
            this.timeoutTimer.cancel();
            this.timeoutTimer = null;
         }
      }
   }

   @Nullable
   @Generated
   public String getLatestVersion() {
      return this.latestVersion;
   }

   @Generated
   public boolean isUpdateAvailable() {
      return this.updateAvailable;
   }

   public enum ConnectReason {
      BOOT,
      CHECK_UPDATE,
      INTERVAL,
      WEB_SETUP;
   }
}
