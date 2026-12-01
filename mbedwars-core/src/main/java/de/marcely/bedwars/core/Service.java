package de.marcely.bedwars.core;

import de.marcely.bedwars.arena.stats.PlayerAchievements.PlayerAchievementsService;
import de.marcely.bedwars.api.game.scoreboard.ScoreboardHandler;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.clone.ArenaCloningManager;
import de.marcely.bedwars.arena.ArenasContainer;
import de.marcely.bedwars.arena.spectator.SpectatorsContainer;
import de.marcely.bedwars.arena.regen.world.ChunksPermaLoader;
import de.marcely.bedwars.arena.regen.RegenerationQueue;
import de.marcely.bedwars.command.BaseCommandExecutor;
import de.marcely.bedwars.command.RootCommandsCollection;
import de.marcely.bedwars.core.module.ModuleStoreHandler;
import de.marcely.bedwars.core.threading.AsyncSpontaneousProcessor;
import de.marcely.bedwars.core.threading.Synchronizer;
import de.marcely.bedwars.core.threading.ThreadedTicker;
import de.marcely.bedwars.event.player.PlayerArmorInvisibilityHandler;
import de.marcely.bedwars.gui.arenas.ArenasGUIRenderer;
import de.marcely.bedwars.gui.editor.SetupGUIManager;
import de.marcely.bedwars.gui.hud.scoreboard.DefaultScoreboardHandler;
import de.marcely.bedwars.gui.hud.LocatorBarHandler;
import de.marcely.bedwars.gui.setup.SetupToolManager;
import de.marcely.bedwars.hologram.packet.PacketHologramsContainer;
import de.marcely.bedwars.hook.HookManager;
import de.marcely.bedwars.hook.placeholder.PlaceholderManager;
import de.marcely.bedwars.network.bungee.BungeecordManager;
import de.marcely.bedwars.network.http.SkinFetcher;
import de.marcely.bedwars.network.web.InitSetupHandler;
import de.marcely.bedwars.network.web.WebConnection;
import de.marcely.bedwars.network.web.WebServiceCommunication;
import de.marcely.bedwars.storage.inventory.InventoryDataProvider;
import de.marcely.bedwars.storage.ParallelFileIO;
import de.marcely.bedwars.storage.StorageConnector;
import de.marcely.bedwars.util.TeleportationProcessor;
import de.marcely.bedwars.util.collection.WeakMetadataStore;

public final class Service {
   public static final ParallelFileIO parallelFileIO = new ParallelFileIO();
   public static final Synchronizer synchronizer = new Synchronizer();
   public static final ThreadedTicker threadedTicker = new ThreadedTicker();
   public static final AsyncSpontaneousProcessor asyncSpontaneousProcessor = new AsyncSpontaneousProcessor();
   public static final PlayerAchievementsService playerAchievementsStorage = new PlayerAchievementsService();
   public static final de.marcely.bedwars.arena.stats.PlayerProperties.PlayerPropertiesService playerPropertiesStorage = new de.marcely.bedwars.arena.stats.PlayerProperties.PlayerPropertiesService();
   public static final de.marcely.bedwars.arena.stats.PlayerStats.PlayerStatsService playerStatsStorage = new de.marcely.bedwars.arena.stats.PlayerStats.PlayerStatsService();
   public static final SetupGUIManager setupGUIManager = new SetupGUIManager();
   public static final SetupToolManager setupToolManager = new SetupToolManager();
   public static final ArenasGUIRenderer arenasGUIRenderer = new ArenasGUIRenderer();
   public static final ArenasContainer arenasContainer = new ArenasContainer(MBedwars.instance);
   public static final ArenaCloningManager arenaCloningManager = new ArenaCloningManager();
   public static final RegenerationQueue regenerationQueue = new RegenerationQueue();
   public static final SpectatorsContainer spectatorsContainer = new SpectatorsContainer();
   public static final RejoinManager rejoinManager = new RejoinManager();
   public static final JoinManager joinManager = new JoinManager();
   public static final PacketHologramsContainer packetHologramsContainer = new PacketHologramsContainer();
   public static final PlaceholderManager placeholderManager = new PlaceholderManager();
   public static final HookManager hookManager = new HookManager();
   public static final ModuleStoreHandler moduleStoreHandler = new ModuleStoreHandler();
   public static final InventoryDataProvider inventoryDataProvider = InventoryDataProvider.createDefault();
   public static final BungeecordManager bungeecordManager = new BungeecordManager();
   public static final WebServiceCommunication webServiceCommunication = new WebServiceCommunication();
   public static final SkinFetcher skinFetcher = new SkinFetcher();
   public static final InitSetupHandler initSetupHandler = new InitSetupHandler();
   public static final ScoreboardHandler defaultScoreboardHandler = new DefaultScoreboardHandler();
   public static final ChunksPermaLoader chunksPermaLoader = new ChunksPermaLoader();
   public static final WeakMetadataStore weakMetadataStore = new WeakMetadataStore();
   public static final BaseCommandExecutor baseCommandExecutor = new BaseCommandExecutor(new RootCommandsCollection());
   public static final TeleportationProcessor teleportationProcessor = new TeleportationProcessor();
   public static final PlayerArmorInvisibilityHandler playerArmorInvisibilityHandler = new PlayerArmorInvisibilityHandler();
   public static final LocatorBarHandler locatorBarHandler = LocatorBarHandler.create();
   public static final PluginConfigsLoader pluginConfigsLoader = new PluginConfigsLoader();
   public static ScoreboardHandler scoreboardHandler = defaultScoreboardHandler;
   public static StorageConnector storageConnector;

   public static void startAll() {
      bungeecordManager.register();
      bungeecordManager.requestServerName();
      threadedTicker.run();
      packetHologramsContainer.start(threadedTicker.getTickerThread());
      setupGUIManager.register();
      arenasGUIRenderer.register();
      placeholderManager.register();
      initSetupHandler.init();
      hookManager.init();
      asyncSpontaneousProcessor.run();
      moduleStoreHandler.run();
      moduleStoreHandler.loadAutoModules();
      webServiceCommunication.schedulePeriodicCheck();
   }

   public static void stopAll() {
      arenasContainer.unloadAll();

      try {
         webServiceCommunication.disconnect(WebConnection.DisconnectReason.SELF_DISCONNECT);
      } catch (Exception var1) {
         var1.printStackTrace();
      }

      threadedTicker.stop();
      packetHologramsContainer.stop();
      moduleStoreHandler.save();
      arenaCloningManager.stop();
      asyncSpontaneousProcessor.stop();
      Registry.WORLD_STORAGE.getValues().forEach(var0 -> var0.getPersistenceHandler().saveAsync());
      bungeecordManager.unregister();
      if (storageConnector != null) {
         storageConnector.shutdown();
      }

      parallelFileIO.shutdown();
      hookManager.unhookAll(true);
      moduleStoreHandler.scheduleCloseClassLoaders(15000L);
   }
}
