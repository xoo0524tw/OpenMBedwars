package de.marcely.bedwars.arena;

import de.marcely.bedwars.event.ArenaUpdateListener.UpdateType;
import de.marcely.bedwars.api.arena.picker.ArenaPicker;
import de.marcely.bedwars.api.event.arena.ArenaCreateEvent;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.picker.ArenaPickerParser;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.ArenaUpdateListener;
import de.marcely.bedwars.arena.spectator.Spectator;

public final class ArenasContainer {
   private final MBedwars plugin;
   private final ArenasContainerRegionized regionizedContainer = new ArenasContainerRegionized();
   private final Map<String, Arena[]> arenasByLowerName = new ConcurrentHashMap<>();
   private final List<Arena> arenas = new CopyOnWriteArrayList<>();
   private final List<Arena> activeArenas = new CopyOnWriteArrayList<>();
   private final Map<Player, Arena> playingPlayers = new ConcurrentHashMap<>();
   private final List<ArenaUpdateListener> updateListeners = new ArrayList<>();
   private BukkitTask tickTask;

   public ArenasContainer(MBedwars var1) {
      this.plugin = var1;
   }

   public boolean registerArena(Arena var1) {
      return this.registerArena(var1, null);
   }

   public boolean registerArena(Arena var1, @Nullable Player var2) {
      if (!Bukkit.isPrimaryThread()) {
         throw new ConcurrentModificationException("Only run this method in the main thread");
      }

      if (this.getArenaByExactName(var1.getName()) != null) {
         return false;
      }

      if (!Arena.isValidName(var1.getName())) {
         return false;
      }

      var1.existsFlag = true;
      this.indexArena(var1);
      Bukkit.getPluginManager().callEvent(new ArenaCreateEvent(var1.getApiArena(), var2));
      var1.fireUpdateEvent(UpdateType.ADD);
      if (var2 != null) {
         var1.notifyCollidingArena(var2);
      }

      var1.updateActiveTickState();
      return true;
   }

   public Collection<Arena> getAll() {
      return this.arenas;
   }

   public Collection<Arena> getActiveArenas() {
      return this.activeArenas;
   }

   public Collection<Player> getPlayingPlayers() {
      return this.playingPlayers.keySet();
   }

   public boolean isPlaying(Player var1) {
      return this.playingPlayers.containsKey(var1);
   }

   @Nullable
   public Arena getArenaAt(Location var1) {
      return this.regionizedContainer.getArenaAt(var1);
   }

   public List<Arena> getArenasAt(Location var1) {
      return this.regionizedContainer.getArenasAt(var1);
   }

   @Nullable
   public Arena getArenaByPlayer(Player var1) {
      return this.playingPlayers.get(var1);
   }

   @Nullable
   public PlayerRecord getPlayerRecord(Player var1) {
      Arena var2 = this.playingPlayers.get(var1);
      return var2 == null ? null : var2.getPlayersHandler().getRecord(var1);
   }

   @Nullable
   public Arena getArenaByPlayer(Player var1, boolean var2) {
      Arena var3 = this.playingPlayers.get(var1);
      if (var3 == null && var2) {
         Spectator var4 = Service.spectatorsContainer.getSpectator(var1);
         if (var4 != null) {
            return var4.getInternalArena();
         }
      }

      return var3;
   }

   @Nullable
   public Arena resolveLocalArena(String var1) {
      RemoteArena var2 = this.resolveRemoteArena(var1);
      return var2 != null && var2.isLocal() ? (Arena)var2.getLocal().getNative() : null;
   }

   @Nullable
   public RemoteArena resolveRemoteArena(String var1) {
      if (var1.isEmpty()) {
         return null;
      }

      if (var1.charAt(0) == '%' && var1.charAt(var1.length() - 1) == '%') {
         try {
            ArenaPicker var8 = new ArenaPickerParser().parse(var1);
            return var8.processRemote();
         } catch (Exception var7) {
            var7.printStackTrace();
            return null;
         }
      } else {
         if (!RemoteAPI.get().isLocalOnly() && var1.charAt(0) == '@') {
            return RemoteAPI.get().getArenaByName(var1);
         }

         Arena[] var2 = this.arenasByLowerName.get(var1.toLowerCase(Locale.ENGLISH));
         if (var2 == null) {
            return null;
         }

         for (Arena var6 : var2) {
            if (var6.getName().equals(var1)) {
               return var6.getApiArena();
            }
         }

         return var2[0].getApiArena();
      }
   }

   @Nullable
   public Arena getArenaByExactName(String var1) {
      Arena[] var2 = this.arenasByLowerName.get(var1.toLowerCase(Locale.ENGLISH));
      if (var2 == null) {
         return null;
      }

      if (var2.length == 1) {
         return var2[0];
      }

      for (Arena var6 : var2) {
         if (var6.getName().equals(var1)) {
            return var6;
         }
      }

      return null;
   }

   @Nullable
   public Arena findArenaByNameExcluding(String var1, Arena var2) {
      Arena[] var3 = this.arenasByLowerName.get(var1.toLowerCase(Locale.ENGLISH));
      if (var3 == null) {
         return null;
      }

      for (Arena var7 : var3) {
         if (!var7.equals(var2)) {
            return var7;
         }
      }

      return null;
   }

   public void unloadAll() {
      for (Arena var2 : new ArrayList<>(this.arenas)) {
         var2.delete((de.marcely.bedwars.tools.CommandSenderWrapper)null, false);
      }

      this.arenas.clear();
      this.arenasByLowerName.clear();
      this.activeArenas.clear();
      this.playingPlayers.clear();
   }

   public void addListener(ArenaUpdateListener var1) {
      this.updateListeners.add(var1);
   }

   public void removeListener(ArenaUpdateListener var1) {
      this.updateListeners.remove(var1);
   }

   private void startTickTaskIfNeeded() {
      if (this.tickTask == null && !this.activeArenas.isEmpty()) {
         this.tickTask = Bukkit.getScheduler().runTaskTimer(this.plugin, () -> {
            for (int var1 = this.activeArenas.size() - 1; var1 >= 0; var1--) {
               try {
                  this.activeArenas.get(var1).getGameLoop().tick();
               } catch (Throwable var3) {
                  var3.printStackTrace();
               }
            }
         }, 1L, 1L);
      }
   }

   private void stopTickTaskIfIdle() {
      if (this.tickTask != null && this.activeArenas.isEmpty()) {
         this.tickTask.cancel();
         this.tickTask = null;
      }
   }

   public void putPlayingPlayer(Player var1, Arena var2) {
      this.playingPlayers.put(var1, var2);
   }

   public void removePlayingPlayer(Player var1, Arena var2) {
      this.playingPlayers.remove(var1, var2);
   }

   public void deactivateArena(Arena var1) {
      this.activeArenas.remove(var1);
      this.stopTickTaskIfIdle();
   }

   public void activateArena(Arena var1) {
      this.activeArenas.add(var1);
      this.startTickTaskIfNeeded();
   }

   public void unregisterArena(Arena var1) {
      var1.existsFlag = false;
      this.unindexArena(var1);
      this.deactivateArena(var1);
   }

   public void renameArena(Arena var1, String var2) {
      this.unindexArena(var1);
      this.indexArena(var1, var2);
   }

   public void removeFromSpatialIndex(Arena var1) {
      if (var1.existsFlag) {
         this.regionizedContainer.removeArena(var1);
      }
   }

   public void addToSpatialIndex(Arena var1) {
      if (var1.existsFlag) {
         this.regionizedContainer.addArena(var1);
      }
   }

   private void indexArena(Arena var1) {
      this.indexArena(var1, var1.getName());
   }

   private void indexArena(Arena var1, String var2) {
      this.arenas.add(var1);
      this.arenasByLowerName.compute(var2.toLowerCase(Locale.ENGLISH), (var1x, var2x) -> {
         if (var2x == null) {
            return new Arena[]{var1};
         }

         Arena[] var3 = Arrays.copyOf(var2x, var2x.length + 1);
         var3[var2x.length] = var1;
         return var3;
      });
      this.regionizedContainer.addArena(var1);
   }

   private void unindexArena(Arena var1) {
      this.arenas.remove(var1);
      this.arenasByLowerName
         .computeIfPresent(
            var1.getName().toLowerCase(Locale.ENGLISH),
            (var1x, var2) -> var2.length == 1 ? null : Arrays.stream(var2).filter(var1xx -> !var1xx.equals(var1)).toArray(Arena[]::new)
         );
      this.regionizedContainer.removeArena(var1);
   }

   @Generated
   public List<ArenaUpdateListener> getListeners() {
      return this.updateListeners;
   }
}
