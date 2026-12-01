package de.marcely.bedwars.event.world;

import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldUnloadEvent;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.core.Service;

public final class WorldUnload implements Listener {
   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onWorldUnload(WorldUnloadEvent var1) {
      World var2 = var1.getWorld();
      Service.packetHologramsContainer.unloadWorld(var2);
      ImplWorldStorage.unloadWorld(var2);
      Service.chunksPermaLoader.clearWorld(var2);
   }
}
