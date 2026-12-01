package de.marcely.bedwars.event;

import de.marcely.bedwars.event.ArenaUpdateListener.UpdateType;
import de.marcely.bedwars.api.event.remote.RemoteArenaAddEvent;
import de.marcely.bedwars.api.event.remote.RemoteArenaPropertiesChangeEvent;
import de.marcely.bedwars.api.event.remote.RemoteArenaRemoveEvent;
import de.marcely.bedwars.api.event.remote.RemotePlayerJoinArenaEvent;
import de.marcely.bedwars.api.event.remote.RemotePlayerQuitArenaEvent;
import de.marcely.bedwars.api.event.remote.RemoteArenaPropertiesChangeEvent.Property;
import de.marcely.bedwars.api.remote.RemoteArena;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.core.Service;

public final class RemoteArenaUpdateListener implements Listener {
   public void register(Plugin var1) {
      Bukkit.getPluginManager().registerEvents(this, var1);
   }

   @EventHandler
   public void onRemoteArenaAdd(RemoteArenaAddEvent var1) {
      this.notifyListeners(var1.getArena(), UpdateType.ADD);
   }

   @EventHandler
   public void onRemoteArenaRemove(RemoteArenaRemoveEvent var1) {
      this.notifyListeners(var1.getArena(), UpdateType.REMOVE);
   }

   @EventHandler
   public void onRemotePlayerJoinArena(RemotePlayerJoinArenaEvent var1) {
      this.notifyListeners(var1.getArena(), UpdateType.PLAYER_ADD);
   }

   @EventHandler
   public void onRemotePlayerQuitArena(RemotePlayerQuitArenaEvent var1) {
      this.notifyListeners(var1.getArena(), UpdateType.PLAYER_REMOVE);
   }

   @EventHandler
   public void onRemoteArenaPropertiesChange(RemoteArenaPropertiesChangeEvent var1) {
      for (Property var3 : var1.getProperties()) {
         UpdateType var4 = UpdateType.fromRemoteProperty(var3);
         if (var4 != null) {
            this.notifyListeners(var1.getArena(), var4);
         }
      }
   }

   private void notifyListeners(RemoteArena var1, UpdateType var2) {
      Service.synchronizer.runOnMainThread(() -> {
         for (ArenaUpdateListener var3 : Service.arenasContainer.getListeners()) {
            var3.onRemoteUpdate(var1, var2);
         }
      });
   }
}
