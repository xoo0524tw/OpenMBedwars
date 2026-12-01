package de.marcely.bedwars.network.web;

import de.marcely.bedwars.network.web.WebServiceCommunication.ConnectReason;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.io.File;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.scheduler.BukkitRunnable;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.command.InitSetupCommandHandler;
import de.marcely.bedwars.config.Config;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.storage.local.LocalStorage;
import de.marcely.bedwars.util.io.IOUtil;

public final class InitSetupHandler {
   public static final byte STATE_UNINITIALIZED = 0;
   public static final byte STATE_NOT_REQUIRED = 1;
   public static final byte STATE_REQUIRED = 2;
   public static final byte auXX = 3;
   public static final byte STATE_READY = 4;
   public static final byte SETUP_PROTOCOL_VERSION = 2;
   private byte state = 0;
   private InitSetupCommunication communication;
   private CommandSender initiator;
   private String setupUrl;
   private boolean completed = false;

   public boolean isSetupRequired() {
      if (this.completed) {
         return false;
      }

      if (this.state != 0) {
         return this.state != 1;
      }

      if (!Files.pluginDir.exists()) {
         this.state = 2;
         this.updateWelcomeFile(true);
         return true;
      }

      for (File var4 : Files.pluginDir.listFiles()) {
         if (var4.isFile() && (var4.getName().endsWith(".yml") || var4.getName().endsWith(".cm2"))) {
            this.state = 1;
            this.updateWelcomeFile(false);
            return false;
         }
      }

      this.state = 2;
      this.updateWelcomeFile(true);
      return true;
   }

   private void updateWelcomeFile(boolean var1) {
      try {
         if (!var1) {
            Files.readMeFile.delete();
         } else {
            Files.pluginDir.mkdirs();
            IOUtil.saveResource("Welcome.txt", Files.readMeFile);
         }
      } catch (Exception var3) {
      }
   }

   public void init() {
      if (this.isSetupRequired()) {
         Service.storageConnector = new LocalStorage();
         Service.baseCommandExecutor.setCustomHandler(new InitSetupCommandHandler(this));
      }
   }

   public void startSetup(CommandSender var1) {
      this.startSetup(var1, false);
   }

   private void startSetup(CommandSender var1, boolean var2) {
      if (!var2 || this.state == 2) {
         this.state = 3;
         if (!var2) {
            Message.of(Messages.InitSetup_Connecting).send(var1);
         }

         this.communication = new InitSetupCommunication(this);
         this.initiator = var1;
         if (Service.webServiceCommunication.isRunning()) {
            Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> this.startSetup(var1, true), 10L);
         } else {
            Service.webServiceCommunication.start(ConnectReason.WEB_SETUP);
         }
      }
   }

   public void skipSetup(CommandSender var1) {
      this.initiator = var1;
      this.setCompleted(true);
      Config.load();
      this.finishSetup();
   }

   public void onConnectionResult(boolean var1, @Nullable String var2) {
      if (this.state == 3) {
         if (this.initiator == null) {
            return;
         }

         if (var1) {
            Message.of(Messages.InitSetup_Connection_Failure).send(this.initiator);
            this.state = 2;
            this.initiator = null;
            return;
         }

         this.setupUrl = var2;
         this.state = 4;
         Message.of(Messages.InitSetup_Ready).withPlaceholder("url", var2).send(this.initiator);
      } else if (this.state == 4) {
         if (!var1) {
            return;
         }

         this.state = (byte)(this.completed ? 1 : 2);
         this.setupUrl = null;
         this.initiator = null;
      }
   }

   public void finishSetup() {
      Service.pluginConfigsLoader.markLoaded();
      (new BukkitRunnable() {
         public void run() {
            if (MBedwars.instance.reload(null)) {
               this.cancel();
               InitSetupHandler var1 = InitSetupHandler.this;
               var1.completed = false;
               var1.state = 0;
               InitSetupHandler.this.isSetupRequired();
               Service.baseCommandExecutor.setCustomHandler(null);
               Console.info("Everything is done, we wish you a lot of fun with the plugin! For help, visit https://mbedwars.com/documentation/");
               if (var1.initiator != null) {
                  Message.of(Messages.InitSetup_Finish).withPlaceholder("url", "https://mbedwars.com/documentation/").send(var1.initiator);
                  var1.initiator = null;
               }
            }
         }
      }).runTaskTimer(MBedwars.instance, 10L, 10L);
   }

   @Generated
   public byte getState() {
      return this.state;
   }

   @Generated
   public InitSetupCommunication getCommunication() {
      return this.communication;
   }

   @Generated
   public String getSetupUrl() {
      return this.setupUrl;
   }

   @Generated
   public boolean isCompleted() {
      return this.completed;
   }

   @Generated
   public void setCompleted(boolean var1) {
      this.completed = var1;
   }
}
