package de.marcely.bedwars.event.block;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.LeavesDecayEvent;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class LeavesDecay implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onLeavesDecay(LeavesDecayEvent var1) {
      if (ConfigValue.prevent_leaves_decay && Service.arenasContainer.getArenaAt(var1.getBlock().getLocation()) != null) {
         var1.setCancelled(true);
      }
   }
}
