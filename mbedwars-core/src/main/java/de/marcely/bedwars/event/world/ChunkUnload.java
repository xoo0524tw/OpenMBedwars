package de.marcely.bedwars.event.world;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkUnloadEvent;
import de.marcely.bedwars.core.Service;

public final class ChunkUnload implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onChunkUnload(ChunkUnloadEvent var1) {
      if (Service.chunksPermaLoader.isLegacyVersion() && Service.chunksPermaLoader.isChunkLoaded(var1.getChunk())) {
         var1.setCancelled(true);
      }
   }
}
