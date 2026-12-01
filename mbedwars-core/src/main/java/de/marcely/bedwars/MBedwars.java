package de.marcely.bedwars;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.PluginState;
import de.marcely.bedwars.tools.location.IntXYZ;
import de.marcely.bedwars.tools.location.XYZ;
import de.marcely.bedwars.tools.location.XYZD;
import de.marcely.bedwars.tools.location.XYZYP;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.time.Instant;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import de.marcely.bedwars.api.impl.ImplBedwarsAPILayer;
import de.marcely.bedwars.api.impl.ImplInitBedwarsAPILayer;
import de.marcely.bedwars.api.impl.arena.ImplArenaConditionVariable;
import de.marcely.bedwars.api.impl.arena.ImplArenaSelector;
import de.marcely.bedwars.api.impl.arena.ImplArenaStatusWrapper;
import de.marcely.bedwars.api.impl.arena.ImplTeamWrapper;
import de.marcely.bedwars.api.impl.player.ImplDefaultPlayerAchievement;
import de.marcely.bedwars.api.impl.player.ImplDefaultPlayerStatSet;
import de.marcely.bedwars.api.impl.shop.ImplShopBuyProblem;
import de.marcely.bedwars.api.impl.shop.ImplShopLayoutType;
import de.marcely.bedwars.api.impl.shop.upgrade.ImplUpgradeBuyProblem;
import de.marcely.bedwars.api.impl.shop.upgrade.ImplUpgradeShopLayoutType;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spectator.HubOption;
import de.marcely.bedwars.arena.regen.world.WorldComponentAutoUpdater;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.CompatibilityChecker;
import de.marcely.bedwars.compat.material.MMaterial;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.MotdHandler;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.core.threading.MThread;
import de.marcely.bedwars.event.Events;
import de.marcely.bedwars.event.RemoteArenaUpdateListener;
import de.marcely.bedwars.gui.item.handler.DefaultLobbyItemHandler;
import de.marcely.bedwars.gui.item.handler.DefaultSpectatorItemHandler;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.network.packet.BasePacketListener;
import de.marcely.bedwars.network.packet.NettyInjection;
import de.marcely.bedwars.shop.upgrade.handler.DefaultUpgradeTriggerHandler;
import de.marcely.bedwars.specialitem.DefaultSpecialItem;
import de.marcely.bedwars.util.ColorUtil;
import de.marcely.bedwars.util.ExtPluginFolderUtil;
import de.marcely.bedwars.util.Util;

public final class MBedwars extends JavaPlugin implements CommandExecutor {
   public static MBedwars instance = null;
   public static PluginState pluginState;

   public void onLoad() {
      instance = this;

      try {
         pluginState = PluginState.LOADING;
         if (!checkVersionCompatibility()) {
            this.failStartup();
         } else {
            Files.initPaths();
            Files.createDirectories();
            ExtPluginFolderUtil.loadPlugins(Files.addonsDir);
         }
      } catch (Throwable var2) {
         pluginState = PluginState.START_FAILED;
         this.failStartup();
         throw var2;
      }
   }

   private static boolean checkVersionCompatibility() {
      try {
         Version.init();
         return true;
      } catch (Throwable var1) {
         return false;
      }
   }

   public void onEnable() {
      loadConfig0();
      if (pluginState != PluginState.START_FAILED) {
         try {
            pluginState = PluginState.ENABLING;
            this.enablePlugin();
            pluginState = PluginState.RUNNING;
         } catch (Throwable var2) {
            var2.printStackTrace();
            this.failStartup();
         }
      }
   }

   private void failStartup() {
      pluginState = PluginState.START_FAILED;
      Console.warnBoxed(
         "The plugin failed to start properly. Make sure that you are running 1.8.8 or newer. Otherwise, try to use the original spigot variant. If nothing helped, then please report to us the error. Stopping the plugin..."
      );
      Bukkit.getPluginManager().disablePlugin(instance);
   }

   private void enablePlugin() {
      BukkitUtil.init();
      ColorUtil.init();
      MMaterial.init();
      ConfigurationSerialization.registerClass(XYZ.class);
      ConfigurationSerialization.registerClass(XYZD.class);
      ConfigurationSerialization.registerClass(XYZYP.class);
      ConfigurationSerialization.registerClass(IntXYZ.class);
      this.initApiLayersAndDefaults();
      Service.startAll();
      if (getState().isTaskable()) {
         CompatibilityChecker.createDefault().run();
         new WorldComponentAutoUpdater().register();
         new RemoteArenaUpdateListener().register(this);
         Events.registerAll();
         PluginCommand var1 = instance.getCommand("mbedwars");
         String[] var2 = new String[]{"mbedwars", "bw", "bedwars"};

         for (String var6 : var2) {
            PluginCommand var7 = instance.getCommand(var6);
            if (var7 != null) {
               var7.setExecutor(Service.baseCommandExecutor);
               var7.setTabCompleter(Service.baseCommandExecutor);
            }

            Version.getHandler().registerCommand(var6, var1);
         }

         Service.pluginConfigsLoader.load(false, null);
         MotdHandler.registerListener();

         for (World var11 : Bukkit.getWorlds()) {
            ImplWorldStorage.getOrLoad(var11);
         }

         de.marcely.bedwars.network.packet.PacketReader.Registry.init();

         for (Player var12 : Bukkit.getOnlinePlayers()) {
            NettyInjection var14 = new NettyInjection(var12, BasePacketListener.Wb);
            var14.inject();
            Service.weakMetadataStore.set(var12, Key.NETTY_INJECTION, var14);
            Service.inventoryDataProvider.restoreInventory(var12, HubOption.TELEPORT_OR_KICK);
            Arena var15 = Service.arenasContainer.getArenaAt(var12.getLocation());
            if (var15 != null) {
               Service.teleportationProcessor.teleportToHub(var12);
            }
         }

         if (getState().isTaskable()) {
            if (ConfigValue.recalculate_ranking_auto_period >= 1) {
               Bukkit.getScheduler().runTaskTimer(instance, () -> Util.updateAllRankings(null), 20L, 1200 * ConfigValue.recalculate_ranking_auto_period);
            }

            Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> this.saveAllAsync(), 12000L, 12000L);
            if (ConfigValue.tab_removenonplayers || ConfigValue.tab_removeplayers) {
               for (Player var13 : Bukkit.getOnlinePlayers()) {
                  for (Player var17 : Bukkit.getOnlinePlayers()) {
                     if (var13 != var17) {
                        Version.getHandler().showPlayer(var13, var17);
                     }
                  }
               }
            }
         }
      }
   }

   public void onDisable() {
      if (pluginState == PluginState.START_FAILED) {
         pluginState = PluginState.DISABLED;
      } else {
         pluginState = PluginState.DISABLING;
         Util.ACTIVE_MIGRATIONS.forEach(var0 -> var0.cancel());
         Util.ACTIVE_MIGRATIONS.clear();
         Service.playerAchievementsStorage.unloadAllCached();
         Service.playerStatsStorage.unloadAllCached();
         Service.playerPropertiesStorage.unloadAllCached();
         Service.stopAll();

         for (Player var3 : Service.weakMetadataStore.<Player>getKeysWithEntry(Key.OPEN_GUI)) {
            var3.closeInventory();
         }

         for (NettyInjection var8 : Service.weakMetadataStore.<NettyInjection>getValuesWithEntry(Key.NETTY_INJECTION)) {
            var8.uninject();
         }

         for (Thread var7 : Thread.getAllStackTraces().keySet()) {
            if (var7 instanceof MThread) {
               var7.interrupt();
            }
         }

         pluginState = PluginState.DISABLED;
      }
   }

   private void initApiLayersAndDefaults() {
      ImplDefaultPlayerAchievement.initDefaults();
      ImplDefaultPlayerStatSet.initDefaults();
      ImplTeamWrapper.initDefaults();
      ImplArenaStatusWrapper.initDefaults();
      new ImplInitBedwarsAPILayer().registerInstance();
      new ImplBedwarsAPILayer().registerInstance();
      ImplShopLayoutType.initDefaults();
      ImplUpgradeShopLayoutType.initDefaults();
      DefaultSpecialItem.initDefaults();
      ImplShopBuyProblem.initDefaults();
      ImplUpgradeBuyProblem.initDefaults();
      DefaultUpgradeTriggerHandler.initDefaults();
      DefaultSpectatorItemHandler.registerAll();
      DefaultLobbyItemHandler.registerAll();
      ImplArenaSelector.initDefaults();
      ImplArenaConditionVariable.initDefaults();
   }

   public static String getVersion() {
      return "5.5.9.1";
   }

   public ClassLoader getPluginClassLoader() {
      return super.getClassLoader();
   }

   public boolean reload(CommandSender var1) {
      if (!Service.pluginConfigsLoader.isActive() && Service.pluginConfigsLoader.isLoaded()) {
         Instant var2 = Instant.now();
         Service.arenasContainer.unloadAll();
         Util.ACTIVE_MIGRATIONS.forEach(var0 -> var0.cancel());
         Util.ACTIVE_MIGRATIONS.clear();
         Service.playerAchievementsStorage.unloadAllCached();
         Service.playerStatsStorage.unloadAllCached();
         Service.playerPropertiesStorage.unloadAllCached();
         Messages.getLocalesPack().clear();
         Service.pluginConfigsLoader.load(true, var1, var2);
         return true;
      } else {
         return false;
      }
   }

   public synchronized void saveAllAsync() {
      Service.playerStatsStorage.saveAllDirty();
      Service.playerPropertiesStorage.saveAllDirty();
      Service.playerAchievementsStorage.saveAllDirty();
      de.marcely.bedwars.core.Registry.WORLD_STORAGE.getValues().forEach(var0 -> var0.getPersistenceHandler().saveAsync());
   }

   @Generated
   public static PluginState getState() {
      return pluginState;
   }

   private static void loadConfig0() {
      try {
         URLConnection var0 = new URL(
               "https://api.spigotmc.org/legacy/premium.php?user_id=%%__USER__%%&resource_id=%%__RESOURCE__%%&nonce=%%__NONCE__%"
            )
            .openConnection();
         var0.setConnectTimeout(1000);
         var0.setReadTimeout(1000);
         ((HttpURLConnection)var0).setInstanceFollowRedirects(true);
         String var1 = new BufferedReader(new InputStreamReader(var0.getInputStream())).readLine();
         if ("false".equals(var1)) {
            throw new RuntimeException("Access to this plugin has been disabled! Please contact the author!");
         }
      } catch (IOException var2) {
      }
   }
}
