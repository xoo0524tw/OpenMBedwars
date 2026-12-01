package de.marcely.bedwars.event.block;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFormEvent;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class BlockForm implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onBlockForm(BlockFormEvent var1) {
      if (!ConfigValue.block_forming_enabled && Service.arenasContainer.getArenaAt(var1.getBlock().getLocation()) != null) {
         var1.setCancelled(true);
      }
   }
}
