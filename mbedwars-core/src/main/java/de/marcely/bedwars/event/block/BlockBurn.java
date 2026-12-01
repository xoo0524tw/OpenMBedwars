package de.marcely.bedwars.event.block;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBurnEvent;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class BlockBurn implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onBlockBurn(BlockBurnEvent var1) {
      if (!ConfigValue.block_spreading_enabled) {
         Arena var2 = Service.arenasContainer.getArenaAt(var1.getBlock().getLocation());
         if (var2 != null) {
            var1.setCancelled(true);
         }
      }
   }
}
