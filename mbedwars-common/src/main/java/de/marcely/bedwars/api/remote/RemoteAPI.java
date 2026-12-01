package de.marcely.bedwars.api.remote;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;

public interface RemoteAPI {
   boolean isLocalOnly();

   default boolean isAPIActive() {
      return BedwarsAPI.getRemoteAPI() == this;
   }

   Plugin getImplementingPlugin();

   Collection<? extends RemoteArena> getArenas(boolean var1);

   default Collection<? extends RemoteArena> getArenas() {
      return this.getArenas(true);
   }

   @Nullable
   RemoteArena getArenaByName(String var1);

   @Nullable
   RemoteArena getArenaByExactName(String var1);

   @Nullable
   RemoteArena getArenaByPlayingPlayer(UUID var1);

   @Nullable
   default RemoteArena getArenaByPlayingPlayer(RemotePlayer var1) {
      return this.getArenaByPlayingPlayer(var1.getUniqueId());
   }

   @Nullable
   default RemoteArena getArenaByPlayingPlayer(OfflinePlayer var1) {
      return this.getArenaByPlayingPlayer(var1.getUniqueId());
   }

   @Nullable
   RemoteArena getArenaBySpectator(UUID var1);

   @Nullable
   default RemoteArena getArenaBySpectator(RemotePlayer var1) {
      return this.getArenaBySpectator(var1.getUniqueId());
   }

   @Nullable
   default RemoteArena getArenaBySpectator(OfflinePlayer var1) {
      return this.getArenaBySpectator(var1.getUniqueId());
   }

   Collection<? extends RemotePlayer> getOnlinePlayers();

   @Nullable
   RemotePlayer getOnlinePlayer(UUID var1);

   @Nullable
   RemotePlayer getOnlinePlayer(OfflinePlayer var1);

   @Nullable
   RemotePlayer getOnlinePlayer(String var1);

   Collection<? extends RemoteServer> getServers();

   RemoteServer getLocalServer();

   @Deprecated
   void teleportPlayerToArena(RemotePlayer var1, RemoteArena var2, boolean var3, @Nullable Consumer<Boolean> var4);

   @Deprecated
   void addSpectatorToArena(RemotePlayer var1, RemoteArena var2, SpectateReason var3, boolean var4, @Nullable Consumer<RemoteSpectatorAddResult> var5);

   @Deprecated
   void addPlayerToArena(AddRemotePlayerInfo var1, RemoteArena var2, @Nullable Consumer<RemotePlayerAddResult> var3);

   void sendToHub(RemotePlayer var1);

   boolean isInstantPlayerDataSyncingActive();

   void broadcastCustomMessage(String var1, byte[] var2);

   void flushQueuedPlayerData();

   void saveAllPlayerData(boolean var1, boolean var2, boolean var3, Runnable var4);

   int getImplementedAPIVersion();

   int getReservationsCount(Arena var1);

   boolean hasReservation(UUID var1, Arena var2);

   boolean isPerformingPlayerMigration();

   static RemoteAPI get() {
      return BedwarsAPILayer.INSTANCE.getRemoteAPI();
   }
}
