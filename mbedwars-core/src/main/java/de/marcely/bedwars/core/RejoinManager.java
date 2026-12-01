package de.marcely.bedwars.core;

import de.marcely.bedwars.api.arena.RejoinPlayerCause;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;

public final class RejoinManager {
   private final Map<Player, RejoinManager.RejoinSession> activeSessions = new ConcurrentHashMap<>();
   private final Map<UUID, RejoinManager.PendingRemoteRejoin> pendingRemoteRejoins = new ConcurrentHashMap<>();

   public boolean isRejoining(Player var1) {
      return this.activeSessions.containsKey(var1);
   }

   public boolean hasPendingRemoteRejoin(UUID var1) {
      return this.pendingRemoteRejoins.containsKey(var1);
   }

   public void rejoinPlayer(Player var1, RejoinPlayerCause var2, Consumer<Optional<RejoinPlayerIssue>> var3) {
      if (this.activeSessions.containsKey(var1)) {
         var3.accept(Optional.of(RejoinPlayerIssue.PROCESS_ALREADY_RUNNING));
      } else if (!var1.isOnline()) {
         var3.accept(Optional.of(RejoinPlayerIssue.WENT_OFFLINE));
      } else {
         RejoinManager.RejoinSession var4 = new RejoinManager.RejoinSession();
         var4.callback = var3;
         var4.player = var1;
         var4.cause = var2;
         this.activeSessions.put(var1, var4);
         Service.playerPropertiesStorage.getOrLoadSync(var1, var3x -> {
            if (!var1.isOnline()) {
               var4.complete(RejoinPlayerIssue.WENT_OFFLINE);
            } else {
               Optional var4x = var3x.get("bedwars:rejoin_arena_name");
               Optional var5 = var3x.get("bedwars:rejoin_server_name");
               if (!var4x.isPresent()) {
                  var4.complete(RejoinPlayerIssue.NOT_PARTICIPATING);
               } else if (var5.isPresent() && Service.bungeecordManager.getServerName() != null && !Service.bungeecordManager.getServerName().equals(var5.get())) {
                  this.rejoinRemote(var4, (String)var5.get(), (String)var4x.get());
               } else {
                  this.rejoinLocal(var4, (String)var4x.get());
               }
            }
         });
      }
   }

   public void rejoinRemotePlayer(Player var1, String var2, String var3, RejoinPlayerCause var4, Consumer<Optional<RejoinPlayerIssue>> var5) {
      if (this.activeSessions.containsKey(var1)) {
         var5.accept(Optional.of(RejoinPlayerIssue.PROCESS_ALREADY_RUNNING));
      } else if (!var1.isOnline()) {
         var5.accept(Optional.of(RejoinPlayerIssue.WENT_OFFLINE));
      } else if (Service.bungeecordManager.getServerName() == null) {
         var5.accept(Optional.of(RejoinPlayerIssue.NOT_ACTIVE));
      } else {
         RejoinManager.RejoinSession var6 = new RejoinManager.RejoinSession();
         var6.callback = var5;
         var6.player = var1;
         var6.cause = var4;
         this.activeSessions.put(var1, var6);
         this.rejoinRemote(var6, var2, var3);
      }
   }

   private void rejoinRemote(RejoinManager.RejoinSession var1, String var2, String var3) {
      Player var4 = var1.player;
      var1.arenaName = var3;
      var1.timeoutTask = Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> var1.complete(RejoinPlayerIssue.SERVER_OFFLINE), 100L);
      Consumer var5 = var1.callback;
      var1.callback = var3x -> {
         var5.accept(var3x);
         if (!var3x.isPresent() && var4.isOnline()) {
            Service.bungeecordManager.sendToServer(var4, var2);
         }
      };
      Service.bungeecordManager.getMessageHandler().sendRejoinRequest(var2, var1);
   }

   private void rejoinLocal(RejoinManager.RejoinSession var1, String var2) {
      Arena var3 = Service.arenasContainer.getArenaByExactName(var2);
      if (var3 == null) {
         var1.complete(RejoinPlayerIssue.NOT_ACTIVE);
      } else {
         var1.complete(var3.getPlayersHandler().rejoinPlayer(var1.player, var1.cause, null));
      }
   }

   @Nullable
   public RejoinManager.RejoinSession getSession(Player var1) {
      return this.activeSessions.get(var1);
   }

   public void cancelSession(Player var1) {
      RejoinManager.RejoinSession var2 = this.activeSessions.get(var1);
      if (var2 != null) {
         var2.complete(RejoinPlayerIssue.WENT_OFFLINE);
      }
   }

   public void queuePendingRemoteRejoin(UUID var1, String var2, RejoinPlayerCause var3, String var4) {
      RejoinManager.PendingRemoteRejoin var5 = this.pendingRemoteRejoins
         .put(var1, new RejoinManager.PendingRemoteRejoin(var2, var3, var4, Bukkit.getScheduler().runTaskLaterAsynchronously(MBedwars.instance, () -> this.pendingRemoteRejoins.remove(var1), 200L)));
      if (var5 != null) {
         var5.expirationTask.cancel();
      }
   }

   public boolean handlePendingRemoteRejoin(Player var1) {
      RejoinManager.PendingRemoteRejoin var2 = this.pendingRemoteRejoins.remove(var1.getUniqueId());
      if (var2 == null) {
         return false;
      }

      var2.expirationTask.cancel();
      Arena var3 = Service.arenasContainer.getArenaByExactName(var2.arenaName);
      RejoinPlayerIssue var4;
      if (var3 != null) {
         var4 = var3.getPlayersHandler().rejoinPlayer(var1, var2.cause, null);
      } else {
         var4 = RejoinPlayerIssue.NOT_ACTIVE;
      }

      if (var4 != null) {
         var4.getMessage().send(var1);
         Service.bungeecordManager.sendToServer(var1, var2.originServer);
      }

      return true;
   }

   public static final class RejoinSession {
      private static short nextId = 0;
      private Consumer<Optional<RejoinPlayerIssue>> callback;
      private BukkitTask timeoutTask;
      private boolean completed = false;
      public Player player;
      public String arenaName;
      public RejoinPlayerCause cause;
      public final short sessionId = nextId++;

      public void complete(@Nullable RejoinPlayerIssue var1) {
         if (!this.completed) {
            this.completed = true;
            Service.rejoinManager.activeSessions.remove(this.player, this);
            if (this.timeoutTask != null) {
               this.timeoutTask.cancel();
            }

            this.callback.accept(Optional.ofNullable(var1));
         }
      }
   }

   public static final class PendingRemoteRejoin {
      public String arenaName;
      public RejoinPlayerCause cause;
      public String originServer;
      public BukkitTask expirationTask;

      @Generated
      public PendingRemoteRejoin(String var1, RejoinPlayerCause var2, String var3, BukkitTask var4) {
         this.arenaName = var1;
         this.cause = var2;
         this.originServer = var3;
         this.expirationTask = var4;
      }
   }
}
