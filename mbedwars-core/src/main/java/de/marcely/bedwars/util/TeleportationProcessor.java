package de.marcely.bedwars.util;

import de.marcely.bedwars.api.event.player.PlayerTeleportHubEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.BaseData;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class TeleportationProcessor {
   public static final byte RESULT_NONE = 0;
   public static final byte RESULT_STALE = 1;
   public static final byte RESULT_MATCHED = 2;
   public static final byte RESULT_PASSTHROUGH = 6;

   public void teleport(Entity var1, Location var2) {
      this.teleport(var1, var2, null, false);
   }

   public void teleport(Entity var1, Location var2, @Nullable Runnable var3) {
      this.teleport(var1, var2, var3, false);
   }

   public void teleport(Entity var1, Location var2, @Nullable Runnable var3, boolean var4) {
      boolean var5 = var1.getType() == EntityType.PLAYER;
      if (Version.getInfo().isPaper()) {
         if (var5) {
            this.recordPendingTeleport((Player)var1, var2, var4);
         }

         Version.getInfo().getPaperHandler().teleportAsync(var1, var2, var1x -> {
            if (var3 != null) {
               var3.run();
            }
         });
      } else {
         if (var5 && var4) {
            this.recordPendingTeleport((Player)var1, var2, true);
         }

         var1.teleport(var2);
         if (var3 != null) {
            var3.run();
         }
      }
   }

   private void recordPendingTeleport(Player var1, Location var2, boolean var3) {
      TeleportationProcessor.PendingTeleport var4 = (TeleportationProcessor.PendingTeleport)Service.weakMetadataStore
         .computeIfAbsent(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.ASYNC_TELEPORT, () -> new TeleportationProcessor.PendingTeleport());
      if (var4.targetLocation != null && Version.getInfo().isPaper()) {
         if (var4.previousLocations == null) {
            var4.previousLocations = new ArrayList<>(4);
         }

         var4.previousLocations.add(var4.targetLocation);
      }

      var4.targetLocation = var2;
      var4.passthrough = var3;
   }

   public boolean hasPendingTeleport(Player var1) {
      TeleportationProcessor.PendingTeleport var2 = (TeleportationProcessor.PendingTeleport)Service.weakMetadataStore.get(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.ASYNC_TELEPORT);
      return var2 != null && var2.targetLocation != null;
   }

   public byte consumePendingTeleport(Player var1, Location var2) {
      TeleportationProcessor.PendingTeleport var3 = (TeleportationProcessor.PendingTeleport)Service.weakMetadataStore.get(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.ASYNC_TELEPORT);
      if (var3 == null) {
         return 0;
      } else if (var2.equals(var3.targetLocation)) {
         var3.targetLocation = null;
         return (byte)(var3.passthrough ? 6 : 2);
      } else {
         return (byte)(var3.previousLocations != null && var3.previousLocations.remove(var2) ? 1 : 0);
      }
   }

   public boolean isTeleportingToHub(Player var1) {
      return Service.weakMetadataStore.contains(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.HUB_TELEPORT);
   }

   public void completeHubTeleport(Player var1) {
      TeleportationProcessor.HubTeleportSession var2 = (TeleportationProcessor.HubTeleportSession)Service.weakMetadataStore.get(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.HUB_TELEPORT);
      if (var2 != null) {
         Bukkit.getScheduler().runTask(MBedwars.instance, () -> var2.complete(var1));
      }
   }

   public void teleportToHub(Player var1) {
      this.teleportToHub(var1, true, true, null);
   }

   public void teleportToHub(Player var1, boolean var2) {
      this.teleportToHub(var1, var2, true, null);
   }

   public void teleportToHub(Player var1, boolean var2, boolean var3) {
      this.teleportToHub(var1, var2, var3, null);
   }

   public void teleportToHub(Player var1, boolean var2, @Nullable Runnable var3) {
      this.teleportToHub(var1, var2, true, var3);
   }

   public void teleportToHub(Player var1, boolean var2, boolean var3, @Nullable Runnable var4) {
      TeleportationProcessor.HubTeleportSession var5 = (TeleportationProcessor.HubTeleportSession)Service.weakMetadataStore
         .computeIfAbsent(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.HUB_TELEPORT, () -> new TeleportationProcessor.HubTeleportSession());
      if (var4 != null) {
         var5.callbacks.add(var4);
      }

      byte var6 = ++var5.sequence;
      Runnable var7 = () -> {
         if (var6 == var5.sequence) {
            var5.complete(var1);
         }
      };
      PlayerTeleportHubEvent var8 = new PlayerTeleportHubEvent(var1, !var2);
      Bukkit.getPluginManager().callEvent(var8);
      if (var8.isCancelled()) {
         if (var8.getCustomImplementationCallback() == null) {
            var7.run();
         } else {
            var8.getCustomImplementationCallback().accept(() -> Service.synchronizer.runOnMainThread(var7));
            Bukkit.getScheduler().runTaskLater(MBedwars.instance, var7, 140L);
         }
      } else if (ConfigValue.autojoin_enabled) {
         if (var2) {
            switch (ConfigValue.autojoin_way) {
               case Kick:
                  var1.kickPlayer(Message.of(Messages.EndLobby_Counting).withPlaceholder("number", "now").done(var1));
               case Nothing:
               default:
                  break;
               case BungeeCord:
                  Service.bungeecordManager.sendToServer(var1, ConfigValue.autojoin_way_bungeecord_lobby);
            }
         }

         var7.run();
      } else {
         Location var9;
         if (BaseData.HUB_LOCATION.isPresent()) {
            var9 = BaseData.HUB_LOCATION.getIfLoaded();
         } else {
            Console.warnBoxed("\"/bw sethubpos\" hasn't been set or its world isn't loaded");
            var9 = BukkitUtil.getMainWorld().getSpawnLocation();
         }

         if (var3) {
            this.teleport(var1, var9, var7);
         } else {
            var1.teleport(var9);
         }
      }
   }

   public static final class PendingTeleport {
      public Location targetLocation;
      public boolean passthrough;
      public Collection<Location> previousLocations;

      private PendingTeleport() {
      }
   }

   public static final class HubTeleportSession {
      public final Collection<Runnable> callbacks = new ArrayList<>(4);
      public byte sequence;
      public boolean completed;

      private HubTeleportSession() {
      }

      public void complete(Player var1) {
         if (!this.completed) {
            this.callbacks.forEach(Runnable::run);
            this.completed = true;
            Service.weakMetadataStore.remove(var1, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.HUB_TELEPORT);
         }
      }
   }
}
