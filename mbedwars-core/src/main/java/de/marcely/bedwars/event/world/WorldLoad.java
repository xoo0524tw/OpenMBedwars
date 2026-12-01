package de.marcely.bedwars.event.world;

import de.marcely.bedwars.event.Events.CustomEventListener;
import de.marcely.bedwars.event.Events.CustomEventListener.a_;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Service;

public final class WorldLoad implements CustomEventListener<WorldLoadEvent>, Listener {
   public a_ getEventType() {
      return a_.WORLD_LOAD;
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void handleEvent(WorldLoadEvent var1) {
      World var2 = var1.getWorld();
      String var3 = var2.getName();
      ImplWorldStorage.getOrLoad(var2, true);

      for (Arena var5 : Service.arenasContainer.getAll()) {
         if (var3.equals(var5.getGameWorldName())) {
            var5.setWorld(var2, false);
         }
      }
   }
}
