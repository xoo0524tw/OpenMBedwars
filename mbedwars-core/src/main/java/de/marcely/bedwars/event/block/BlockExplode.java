package de.marcely.bedwars.event.block;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;

public final class BlockExplode implements Listener {
   @EventHandler
   public void onBlockExplode(BlockExplodeEvent var1) {
      Explode var2 = new Explode(var1.getBlock(), var1.getBlock().getLocation().add(0.5, 0.5, 0.5), var1.getYield(), null, var1.blockList(), var1.isCancelled());
      var2.handle();
      var1.setCancelled(var2.cancel);
   }
}
