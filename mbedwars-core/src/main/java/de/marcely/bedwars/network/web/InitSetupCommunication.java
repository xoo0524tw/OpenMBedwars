package de.marcely.bedwars.network.web;

import de.marcely.bedwars.config.ConfigTypes.DateTimeFormatterPatterned;
import de.marcely.bedwars.config.ConfigTypes.PerformanceLevel;
import de.marcely.bedwars.api.MigrationProcess.Origin;
import de.marcely.bedwars.tools.Pair;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URL;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import de.marcely.bedwars.arena.spawner.Template;
import de.marcely.bedwars.arena.spawner.TemplateType;
import de.marcely.bedwars.config.Config;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.game.LanguageConfig;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.storage.StorageConnector;
import de.marcely.bedwars.storage.StorageType;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.network.web.packet.setup.WebSetupDownloadURLPacket;
import de.marcely.bedwars.network.web.packet.setup.WebSetupDownloadURLReplyPacket;
import de.marcely.bedwars.network.web.packet.setup.WebSetupFinish;
import de.marcely.bedwars.network.web.packet.setup.WebSetupFinishReply;
import de.marcely.bedwars.network.web.packet.setup.WebSetupInit;
import de.marcely.bedwars.network.web.packet.setup.WebSetupInitReply;
import de.marcely.bedwars.network.web.packet.setup.WebSetupTestStorage;
import de.marcely.bedwars.network.web.packet.setup.WebSetupTestStorageReply;

public final class InitSetupCommunication extends WebPacketReceiveHandler {
   private final InitSetupHandler handler;
   private WebConnection connection;
   private int sessionId;
   private boolean ok = false;
   private final Map<Byte, InitSetupCommunication.PendingDownload> pendingDownloads = new ConcurrentHashMap<>();

   public InitSetupCommunication(InitSetupHandler var1) {
      this.handler = var1;
   }

   public void sendSetupInit(WebConnection var1) {
      this.connection = var1;
      WebSetupInit var2 = new WebSetupInit();
      var2.sessionId = this.sessionId = ThreadLocalRandom.current().nextInt();
      var2.protocolVersion = 2;
      var2.storageTypes = StorageType.values();
      var2.templateTypes = TemplateType.values();
      var2.languages = Arrays.stream(LanguageConfig.getBundledLanguages()).map(var0 -> new Pair(var0, StringUtil.parseLocale(var0))).filter(var0 -> var0.getValue() != null).map(var0 -> {
         de.marcely.bedwars.network.web.packet.setup.WebSetupInit.LanguageEntry var1x = new de.marcely.bedwars.network.web.packet.setup.WebSetupInit.LanguageEntry();
         var1x.name = (String)var0.getKey();
         var1x.language = ((Locale)var0.getValue()).getLanguage();
         var1x.country = ((Locale)var0.getValue()).getCountry();
         var1x.completeness = LanguageConfig.getTranslationCompleteness((String)var0.getKey());
         return var1x;
      }).toArray(de.marcely.bedwars.network.web.packet.setup.WebSetupInit.LanguageEntry[]::new);
      var2.migrationOrigins = Origin.values();
      var2.collectedDataDescriptions = WebServiceCommunication.COLLECTED_DATA_DESCRIPTIONS;
      var1.getProtocolManager().sendPacket(var2);
   }

   public void onDisconnect(de.marcely.bedwars.network.web.WebConnection.DisconnectReason var1) {
      this.handler.onConnectionResult(true, null);
   }

   @Override
   public void handleSetupInitReply(WebSetupInitReply var1) {
      if (var1.sessionId == this.sessionId && var1.accepted) {
         this.handler.onConnectionResult(false, var1.setupUrl);
      } else {
         this.handler.onConnectionResult(true, null);
         this.connection.disconnect(de.marcely.bedwars.network.web.WebConnection.DisconnectReason.SELF_DISCONNECT);
      }
   }

   @Override
   public void handleSetupTestStorage(WebSetupTestStorage var1) {
      WebSetupTestStorageReply var2 = new WebSetupTestStorageReply();

      try {
         StorageConnector var3 = StorageConnector.create(var1.storageInfo);
         if (var3 != null && var3.connect(true)) {
            var2.success = true;
         } else {
            var2.success = false;
            var2.hasMessage = false;
            var2.hasStackTrace = false;
         }

         if (var3 != null) {
            var3.closeConnection();
         }
      } catch (Throwable var5) {
         if (var5.getMessage() != null) {
            var2.hasMessage = true;
            if (var1.storageInfo.getType() == StorageType.MICROSOFT_SQL
               && var5.getMessage().contains("Connection is not available, request timed out after")
               && var5.getCause() != null
               && var5.getCause().getMessage() != null) {
               var2.errorMessage = var5.getCause().getMessage();
            } else {
               var2.errorMessage = var5.getMessage();
            }
         }

         StringWriter var4 = new StringWriter();
         var5.printStackTrace(new PrintWriter(var4));
         var2.hasStackTrace = true;
         var2.stackTrace = var4.toString();
         var2.success = false;
      }

      var2.sessionId = var1.sessionId;
      this.connection.getProtocolManager().sendPacket(var2);
   }

   @Override
   public synchronized void handleSetupFinish(WebSetupFinish var1) {
      Consumer<String> var2 = var1x -> {
         if (this.ok) {
            WebSetupFinishReply var2x = new WebSetupFinishReply();
            var2x.result = var1x;
            this.connection.getProtocolManager().sendPacket(var2x);
            if (!var1x.equals("already_running")) {
               this.ok = false;
            }
         }
      };
      if (!this.ok && !Service.pluginConfigsLoader.isLoaded()) {
         this.ok = true;
         Console.info("Setup Wizard finished! We are now applying your changes...");
         Runnable var3 = () -> Service.synchronizer.runOnMainThread(() -> {
            try {
               this.handler.setCompleted(true);
               Service.pluginConfigsLoader.checkVersionAndBackup(null, false, false, true);
               ConfigValue.metrics = var1.metricsEnabled;
               ConfigValue.ip_display = var1.ipDisplay;
               ConfigValue.dateformat = DateTimeFormatterPatterned.of(var1.dateFormat.replace("mm", "MM"));
               ConfigValue.performance = PerformanceLevel.fromName(var1.performancePreset);
               if (ConfigValue.performance == null) {
                  ConfigValue.performance = PerformanceLevel.DEFAULT;
               }

               ConfigValue.language_file = var1.language.toLowerCase() + ".yml";
               ConfigValue.language_per_user = var1.languagePerUser;
               var1.storageInfo.saveToConfig();
               Config.save();
               var2.accept("success");
               this.handler.finishSetup();
            } catch (Exception var4x) {
               var4x.printStackTrace();
               var2.accept("error_misc");
            }
         });
         Template var4 = var1.templateType.createTemplate();
         if (var4 == null) {
            var3.run();
         } else {
            var4.applyAsync(this.handler, var2x -> {
               if (var2x) {
                  var3.run();
               } else {
                  var2.accept("error_template");
               }
            });
         }
      } else {
         var2.accept("already_running");
      }
   }

   @Override
   public void handleSetupDownloadUrlReply(WebSetupDownloadURLReplyPacket var1) {
      InitSetupCommunication.PendingDownload var2 = this.pendingDownloads.remove(var1.requestId);
      var2.data = var1.data;
      var2.latch.countDown();
   }

   public Optional<byte[]> downloadUrl(URL var1) { try {
      InitSetupCommunication.PendingDownload var2 = new InitSetupCommunication.PendingDownload();

      byte var3;
      do {
         var3 = (byte)ThreadLocalRandom.current().nextInt(255);
      } while (this.pendingDownloads.putIfAbsent(var3, var2) != null);

      WebSetupDownloadURLPacket var4 = new WebSetupDownloadURLPacket();
      var4.requestId = var3;
      var4.url = var1.toString();
      this.connection.getProtocolManager().sendPacket(var4);
      return !var2.latch.await(10L, TimeUnit.SECONDS) ? Optional.empty() : Optional.ofNullable(var2.data);
    } catch (Throwable _st) { throw InitSetupCommunication._sneakyThrow(_st); } }

   public static final class PendingDownload {
      private final CountDownLatch latch = new CountDownLatch(1);
      private volatile byte[] data;

      private PendingDownload() {
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
