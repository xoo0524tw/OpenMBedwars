package de.marcely.bedwars.hook.misc;

import com.djrapitops.plan.capability.CapabilityService;
import com.djrapitops.plan.component.Component;
import com.djrapitops.plan.component.ComponentService;
import com.djrapitops.plan.extension.CallEvents;
import com.djrapitops.plan.extension.Caller;
import com.djrapitops.plan.extension.DataExtension;
import com.djrapitops.plan.extension.ExtensionService;
import com.djrapitops.plan.extension.FormatType;
import com.djrapitops.plan.extension.annotation.ComponentProvider;
import com.djrapitops.plan.extension.annotation.NumberProvider;
import com.djrapitops.plan.extension.annotation.PluginInfo;
import com.djrapitops.plan.extension.annotation.StringProvider;
import com.djrapitops.plan.extension.extractor.ExtensionExtractor;
import com.djrapitops.plan.extension.icon.Color;
import com.djrapitops.plan.extension.icon.Family;
import de.marcely.bedwars.annotation.DontObfuscate.b;
import de.marcely.bedwars.api.event.arena.ArenaStatusChangeEvent;
import de.marcely.bedwars.api.event.player.PlayerJoinArenaEvent;
import de.marcely.bedwars.api.event.player.PlayerQuitArenaEvent;
import de.marcely.bedwars.api.event.player.SpectatorJoinArenaEvent;
import de.marcely.bedwars.api.event.player.SpectatorQuitArenaEvent;
import de.marcely.bedwars.api.event.remote.RemoteArenaPropertiesChangeEvent;
import de.marcely.bedwars.api.event.remote.RemotePlayerJoinArenaEvent;
import de.marcely.bedwars.api.event.remote.RemotePlayerJoinServerEvent;
import de.marcely.bedwars.api.event.remote.RemotePlayerQuitArenaEvent;
import de.marcely.bedwars.api.event.remote.RemotePlayerQuitServerEvent;
import de.marcely.bedwars.api.event.remote.RemoteArenaPropertiesChangeEvent.Property;
import de.marcely.bedwars.api.player.DefaultPlayerStatSet;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.api.remote.RemotePlayer;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.stats.PlayerStats;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.PluginHook;

public final class Plan extends PluginHook implements Listener {
   private Plan.BedwarsDataExtension dataExtension;
   private Caller caller;

   @Override
   public HookTarget getTarget() {
      return HookTarget.Plan;
   }

   @Override
   public void onEnable(Plugin var1) {
      CapabilityService var2 = CapabilityService.getInstance();
      String[] var3 = new String[]{"DATA_EXTENSION_VALUES"};

      for (String var7 : var3) {
         if (!var2.hasCapability(var7)) {
            Console.warnHook("Plan is missing capability " + var7 + ", MBedwars integration has been disabled.");
            return;
         }
      }

      try {
         Bukkit.getServer().getPluginManager().registerEvents(this, MBedwars.instance);
         this.caller = (Caller)ExtensionService.getInstance().register(this.dataExtension = new Plan.BedwarsDataExtension()).get();
      } catch (Exception var9) {
         Console.warnHook("Failed to hook into Plan, data extensions has an implementation error (likely not caused by MBedwars)");
         throw new RuntimeException(var9);
      }

      try {
         new ExtensionExtractor(this.dataExtension).validateAnnotations();
      } catch (Exception var8) {
         Console.warnHook("Failed to hook into Plan, it seems like as if MBedwars isn't implementing something correctly");
         throw new RuntimeException(var8);
      }
   }

   @Override
   public void onDisable() {
      HandlerList.unregisterAll(this);
      if (this.dataExtension != null) {
         ExtensionService.getInstance().unregister(this.dataExtension);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void onPlayerJoinArena(PlayerJoinArenaEvent var1) {
      if (!var1.hasIssues()) {
         Player var2 = var1.getPlayer();
         if (this.caller != null) {
            this.caller.updatePlayerData(var2.getUniqueId(), BukkitUtil.getRealName(var2));
         }
      }
   }

   @EventHandler
   public void onPlayerQuitArena(PlayerQuitArenaEvent var1) {
      Player var2 = var1.getPlayer();
      if (this.caller != null) {
         this.caller.updatePlayerData(var2.getUniqueId(), BukkitUtil.getRealName(var2));
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onSpectatorJoinArena(SpectatorJoinArenaEvent var1) {
      Player var2 = var1.getPlayer();
      if (this.caller != null) {
         this.caller.updatePlayerData(var2.getUniqueId(), BukkitUtil.getRealName(var2));
      }
   }

   @EventHandler
   public void onSpectatorQuitArena(SpectatorQuitArenaEvent var1) {
      Player var2 = var1.getPlayer();
      if (this.caller != null) {
         this.caller.updatePlayerData(var2.getUniqueId(), BukkitUtil.getRealName(var2));
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onArenaStatusChange(ArenaStatusChangeEvent var1) {
      if (this.caller != null) {
         for (Player var3 : var1.getArena().getPlayers()) {
            this.caller.updatePlayerData(var3.getUniqueId(), BukkitUtil.getRealName(var3));
         }
      }
   }

   @EventHandler
   public void onRemotePlayerJoinArena(RemotePlayerJoinArenaEvent var1) {
      RemotePlayer var2 = var1.getPlayer();
      if (this.caller != null) {
         this.caller.updatePlayerData(var2.getUniqueId(), var2.getName());
      }
   }

   @EventHandler
   public void onRemotePlayerQuitArena(RemotePlayerQuitArenaEvent var1) {
      RemotePlayer var2 = var1.getPlayer();
      if (this.caller != null) {
         this.caller.updatePlayerData(var2.getUniqueId(), var2.getName());
      }
   }

   @EventHandler
   public void onRemotePlayerJoinServer(RemotePlayerJoinServerEvent var1) {
      RemotePlayer var2 = var1.getPlayer();
      if (this.caller != null) {
         this.caller.updatePlayerData(var2.getUniqueId(), var2.getName());
      }
   }

   @EventHandler
   public void onRemotePlayerQuitServer(RemotePlayerQuitServerEvent var1) {
      RemotePlayer var2 = var1.getPlayer();
      if (this.caller != null) {
         this.caller.updatePlayerData(var2.getUniqueId(), var2.getName());
      }
   }

   @EventHandler
   public void onRemoteArenaPropertiesChange(RemoteArenaPropertiesChangeEvent var1) {
      if (this.caller != null && var1.getProperties().contains(Property.STATUS)) {
         for (RemotePlayer var3 : var1.getArena().getRemotePlayers()) {
            this.caller.updatePlayerData(var3.getUniqueId(), var3.getName());
         }
      }
   }

   @PluginInfo(name = "MBedwars", iconName = "bed", iconFamily = Family.SOLID, color = Color.LIGHT_BLUE)
   @b
   public static final class BedwarsDataExtension implements DataExtension, Listener {
      private BedwarsDataExtension() {
      }

      public CallEvents[] callExtensionMethodsOn() {
         return new CallEvents[]{CallEvents.MANUAL, CallEvents.PLAYER_JOIN, CallEvents.PLAYER_LEAVE};
      }

      @StringProvider(
         text = "Activity",
         description = "What the player is currently doing (Offline, Not Playing, In-Game, Spectating)",
         priority = 5,
         iconName = "person-walking",
         iconFamily = Family.SOLID,
         iconColor = Color.LIGHT_BLUE
      )
      public String activity(UUID var1) {
         RemotePlayer var2 = RemoteAPI.get().getOnlinePlayer(var1);
         if (var2 == null) {
            return "Offline";
         } else if (var2.isPlaying()) {
            return "In-Game";
         } else {
            return var2.isSpectating() ? "Spectating" : "Not Playing";
         }
      }

      @ComponentProvider(
         text = "Arena",
         description = "The name of the arena the player is currently in",
         priority = 4,
         iconName = "location-dot",
         iconFamily = Family.SOLID,
         iconColor = Color.LIGHT_BLUE
      )
      public Component arenaName(UUID var1) {
         RemotePlayer var2 = RemoteAPI.get().getOnlinePlayer(var1);
         if (var2 == null) {
            return ComponentService.getInstance().fromLegacy("");
         }

         RemoteArena var3 = var2.getArena();
         if (var3 == null) {
            return ComponentService.getInstance().fromLegacy("");
         }

         StringBuilder var4 = new StringBuilder(var3.getDisplayName());
         if (!var3.getRealName().equals(var3.getDisplayName())) {
            var4.append(ChatColor.RESET).append(" (").append(var3.getRealName()).append(")");
         }

         return ComponentService.getInstance().fromBungeeLegacy(var4.toString());
      }

      @StringProvider(
         text = "Arena Status",
         description = "The status of the arena the player is currently in",
         priority = 3,
         iconName = "gauge-simple-high",
         iconFamily = Family.SOLID,
         iconColor = Color.LIGHT_BLUE
      )
      public String arenaStatus(UUID var1) {
         RemotePlayer var2 = RemoteAPI.get().getOnlinePlayer(var1);
         if (var2 == null) {
            return "";
         }

         RemoteArena var3 = var2.getArena();
         if (var3 == null) {
            return "";
         }

         StringBuilder var4 = new StringBuilder();
         var4.append(ChatColor.stripColor(var3.getStatus().getSignName()))
            .append(" (")
            .append(var3.getPlayersCount())
            .append(" / ")
            .append(var3.getMaxPlayers())
            .append(")");
         return var4.toString();
      }

      @StringProvider(
         text = "Server",
         description = "The name of the server the player is currently in",
         priority = 2,
         iconName = "server",
         iconFamily = Family.SOLID,
         iconColor = Color.LIGHT_BLUE
      )
      public String serverName(UUID var1) {
         RemotePlayer var2 = RemoteAPI.get().getOnlinePlayer(var1);
         return var2 == null ? "" : var2.getServer().getBungeeChannelName();
      }

      @NumberProvider(
         text = "Play Time",
         description = "The amount of time a player has spent in matches",
         priority = 1,
         iconName = "clock",
         iconFamily = Family.SOLID,
         iconColor = Color.BLUE_GREY,
         format = FormatType.TIME_MILLISECONDS
      )
      public long playTime(UUID var1) {
         return DefaultPlayerStatSet.PLAY_TIME.getValue(this.getStats(var1)).longValue();
      }

      @StringProvider(
         text = "Rank",
         description = "The rank of the player according to your \"ranking-sortation\" configuration",
         priority = 0,
         iconName = "ranking-star",
         iconFamily = Family.SOLID,
         iconColor = Color.BLUE_GREY
      )
      public String rank(UUID var1) {
         return "#" + DefaultPlayerStatSet.RANK.getDisplayedValue(this.getStats(var1));
      }

      private <T> T await(Consumer<Consumer<T>> var1) {
         CountDownLatch var2 = new CountDownLatch(1);
         AtomicReference var3 = new AtomicReference();
         var1.accept(var2x -> {
            var3.set(var2x);
            var2.countDown();
         });

         try {
            var2.await();
         } catch (InterruptedException var5) {
            throw new RuntimeException(var5);
         }

         return (T)var3.get();
      }

      private PlayerStats getStats(UUID var1) {
         return this.await(var1x -> Service.playerStatsStorage.getOrLoadSync(var1, var1x));
      }
   }
}
