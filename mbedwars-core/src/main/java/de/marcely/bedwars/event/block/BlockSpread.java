package de.marcely.bedwars.event.block;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockSpreadEvent;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class BlockSpread implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onBlockSpread(BlockSpreadEvent var1) {
      if (!ConfigValue.block_spreading_enabled && Service.arenasContainer.getArenaAt(var1.getBlock().getLocation()) != null) {
         var1.setCancelled(true);
      }
   }
}
