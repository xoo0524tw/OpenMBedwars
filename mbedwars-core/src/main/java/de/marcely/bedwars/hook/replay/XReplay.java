package de.marcely.bedwars.hook.replay;

import de.marcely.bedwars.api.event.arena.RoundEndEvent;
import de.musterbukkit.replaysystem.main.ReplayAPI;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.PluginHook;

public final class XReplay extends PluginHook implements Listener {
   @Override
   public HookTarget getTarget() {
      return HookTarget.XReplay;
   }

   @Override
   public void onEnable(Plugin var1) {
      if (ConfigValue.autojoin_enabled) {
         Arena var2 = Service.arenasContainer.resolveLocalArena(ConfigValue.autojoin_arena);
         if (var2 != null) {
            ReplayAPI.setSpectatorLocation(Service.spectatorsContainer.getSpectateLocation(var2, null));
            ReplayAPI.setMapName(var2.getName());
            Bukkit.getServer().getPluginManager().registerEvents(this, MBedwars.instance);
         }
      }
   }

   @Override
   public void onDisable() {
      HandlerList.unregisterAll(this);
   }

   @EventHandler
   public void onRoundEnd(RoundEndEvent var1) {
      ReplayAPI.createSnapshot((int)var1.getArena().getRunningTime().getSeconds());
   }
}
