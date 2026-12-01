package de.marcely.bedwars.core;

import de.marcely.bedwars.api.event.ConfigsLoadEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicReference;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.ArenaData;
import de.marcely.bedwars.arena.BaseData;
import de.marcely.bedwars.arena.regen.world.LegacyWorldConverter;
import de.marcely.bedwars.arena.stats.OldRankingData;
import de.marcely.bedwars.config.game.AchievementsConfig;
import de.marcely.bedwars.config.BackupFile;
import de.marcely.bedwars.config.Config;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.game.HologramLinesConfig;
import de.marcely.bedwars.config.game.LanguageConfig;
import de.marcely.bedwars.config.game.LobbyHotbarConfig;
import de.marcely.bedwars.config.scoreboard.ScoreboardConfigs;
import de.marcely.bedwars.config.shop.ShopConfig;
import de.marcely.bedwars.config.shop.ShopLayoutsPropertiesConfig;
import de.marcely.bedwars.config.game.SoundsConfig;
import de.marcely.bedwars.config.game.SpawnerConfig;
import de.marcely.bedwars.config.game.SpectatorHotbarConfig;
import de.marcely.bedwars.config.game.TeamsConfig;
import de.marcely.bedwars.config.shop.UpgradeShopConfig;
import de.marcely.bedwars.event.Events;
import de.marcely.bedwars.gui.arenas.ArenasGUIStorage;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.storage.StorageConnector;
import de.marcely.bedwars.storage.local.LocalStorage;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;

public final class PluginConfigsLoader {
   private final AtomicReference<PluginConfigsLoader.LoadSession> activeSession = new AtomicReference<>();
   private volatile boolean loaded = false;

   public boolean isActive() {
      return this.activeSession.get() != null;
   }

   public boolean isReloading() {
      PluginConfigsLoader.LoadSession var1 = this.activeSession.get();
      return var1 != null && var1.reloading;
   }

   public boolean addCompletionCallback(Runnable var1) {
      PluginConfigsLoader.LoadSession var2 = this.activeSession.get();
      if (var2 == null) {
         return false;
      }

      var2.completionCallbacks.add(var1);
      return true;
   }

   public boolean isLoaded() {
      return this.loaded;
   }

   public void markLoaded() {
      this.loaded = true;
   }

   public boolean load(boolean var1, @Nullable CommandSender var2) {
      return this.loadInternal(var1, var2, Instant.now(), true);
   }

   public boolean load(boolean var1, @Nullable CommandSender var2, Instant var3) {
      return this.loadInternal(var1, var2, var3, true);
   }

   public boolean load(boolean var1, @Nullable CommandSender var2, boolean var3) {
      return this.loadInternal(var1, var2, Instant.now(), var3);
   }

   private boolean loadInternal(boolean var1, @Nullable CommandSender var2, Instant var3, boolean var4) {
      Files.createDirectories();
      PluginConfigsLoader.LoadSession var5 = new PluginConfigsLoader.LoadSession(var2, var1, var3);
      if (!this.activeSession.compareAndSet(null, var5)) {
         return false;
      }

      if (Service.initSetupHandler.isSetupRequired()) {
         LanguageConfig.reloadLanguages(true, true, true, true);
         this.activeSession.set(null);
         return false;
      }

      if (var4 && this.checkVersionAndBackup(var2, var1, true, false)) {
         this.activeSession.set(null);
         return false;
      }

      LanguageConfig.loadAndSaveAll(true);
      Service.arenaCloningManager.stop();
      if (ConfigValue.auto_cloning_enabled) {
         Service.arenaCloningManager.run();
      } else {
         Service.arenaCloningManager.cleanupOrphanedWorldFolders();
      }

      if (!this.loaded) {
         Service.placeholderManager.registerGlobalPlaceholders();
      }

      BaseData.load();
      SpawnerConfig.load();
      ShopConfig.load();
      UpgradeShopConfig.load();
      ShopLayoutsPropertiesConfig.load();
      ArenaData.loadAllAsync(this::onArenasLoaded);
      Service.synchronizer.runOnMainThread(() -> {
         if (!var1) {
            OldRankingData.migrateLegacyRankings();
            Events.registerChatListener();
         }
      });
      AchievementsConfig.load();
      ScoreboardConfigs.loadAll();
      LobbyHotbarConfig.load();
      HologramLinesConfig.load();
      SoundsConfig.load();
      SpectatorHotbarConfig.load();
      ArenasGUIStorage.loadAll(Files.arenasGuiLayoutsDir);
      TeamsConfig.load();
      Service.placeholderManager.reloadPlayerPickerPlaceholders();
      return true;
   }

   public boolean checkVersionAndBackup(CommandSender var1, boolean var2, boolean var3, boolean var4) {
      String var5 = Config.load(var4);
      boolean var6 = var5 != null;
      if (var6 && var3) {
         this.backupAndReload(var5, () -> this.load(var2, var1, false));
      }

      this.initStorage();
      return var6;
   }

   private void backupAndReload(@Nullable String var1, Runnable var2) {
      Service.parallelFileIO.execute(() -> {
         String var2x = "u-" + (var1 != null ? var1 : "unknown");
         BackupFile var3 = new BackupFile(var2x);
         Console.infoBackup("New version detected! Creating backup of your folder... (" + Util.getRelativeDataPath(var3.getFile()) + ")");
         Long var4 = var3.create();
         if (var4 != null) {
            Console.infoBackup("Finished in " + StringUtil.formatDuration(var4));
         } else {
            Console.infoBackup("Failed! (Maybe a file with the name already exists?)");
         }

         Config.save();
         var2.run();
      });
   }

   public void initStorage() {
      if (Service.storageConnector != null) {
         Service.storageConnector.shutdown();
      }

      Service.storageConnector = StorageConnector.createFromConfig();
      if (Service.storageConnector == null) {
         Service.storageConnector = new LocalStorage();
      }

      Runnable var1 = () -> {
         Service.storageConnector.getLogger().warning("Fatal error. Failed to even start local service. Shutting down the plugin");
         Bukkit.getPluginManager().disablePlugin(MBedwars.instance);
      };
      Runnable var2 = () -> {
         if (Service.storageConnector.getCategory() == de.marcely.bedwars.storage.StorageConnector.Category.LOCAL) {
            var1.run();
         } else {
            try {
               Service.storageConnector.getLogger().warning("Failed to start the service. Falling back to local");
               (Service.storageConnector = new LocalStorage()).connect(false);
            } catch (Throwable var2x) {
               var2x.printStackTrace();
               var1.run();
            }
         }
      };

      try {
         if (!Service.storageConnector.connect(false)) {
            var2.run();
         }
      } catch (Throwable var4) {
         var4.printStackTrace();
         var2.run();
      }

      Service.storageConnector.getLogger().info("Successfully established a connection with the storage");
   }

   private void onArenasLoaded() {
      PluginConfigsLoader.LoadSession var1 = this.activeSession.get();
      if (var1 != null) {
         if (MBedwars.getState().isTaskable()) {
            Service.synchronizer.runOnMainThread(() -> {
               this.loaded = true;

               for (ImplWorldStorage var3 : Registry.WORLD_STORAGE.getValues()) {
                  var3.flushPendingHolograms();
               }

               LegacyWorldConverter.run();

               for (Runnable var8 : var1.completionCallbacks) {
                  try {
                     var8.run();
                  } catch (Throwable var5) {
                     var5.printStackTrace();
                  }
               }

               Duration var7 = Duration.between(var1.startTime, Instant.now());
               if (var1.sender != null) {
                  Message.of(Messages.Configurations_Reload_End).withPlaceholder("time", "" + var7.toMillis() / 1000.0).send(var1.sender);
               }

               this.activeSession.set(null);
               Bukkit.getPluginManager().callEvent(new ConfigsLoadEvent(var1.sender, var7, !var1.reloading));
            });
         }
      }
   }

   public static final class LoadSession {
      @Nullable
      private final CommandSender sender;
      private final boolean reloading;
      private final Instant startTime;
      private final Queue<Runnable> completionCallbacks = new ArrayDeque<>();

      @Generated
      public LoadSession(@Nullable CommandSender var1, boolean var2, Instant var3) {
         this.sender = var1;
         this.reloading = var2;
         this.startTime = var3;
      }
   }
}
