package de.marcely.bedwars.event;

import java.util.Collection;
import java.util.Optional;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;

public final class PluginDisable implements Listener {
   @EventHandler
   public void onPluginDisable(PluginDisableEvent var1) {
      Service.hookManager.unhookPlugin(var1.getPlugin(), true);
      Optional var2 = Registry.PLUGIN_DISABLE_HOOKS.remove(var1.getPlugin());
      if (var2.isPresent()) {
         for (Runnable var4 : (Collection<Runnable>)var2.get()) {
            try {
               var4.run();
            } catch (Throwable var6) {
               var6.printStackTrace();
            }
         }
      }
   }
}
