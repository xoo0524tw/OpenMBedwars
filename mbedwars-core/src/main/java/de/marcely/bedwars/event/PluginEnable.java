package de.marcely.bedwars.event;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginEnableEvent;
import de.marcely.bedwars.arena.ArenaData;
import de.marcely.bedwars.core.Service;

public final class PluginEnable implements Listener {
   @EventHandler
   public void onPluginEnable(PluginEnableEvent var1) {
      Service.hookManager.registerPluginHooks(var1.getPlugin(), ArenaData.isAnyLoading() && !Service.pluginConfigsLoader.isReloading(), false, true, true);
   }
}
