package de.marcely.bedwars.event.block;

import org.bukkit.entity.Hanging;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.hanging.HangingBreakEvent.RemoveCause;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class HangingBreak implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onHangingBreak(HangingBreakEvent var1) {
      if (var1.getCause() != RemoveCause.PHYSICS) {
         Hanging var2 = var1.getEntity();
         Arena var3 = Service.arenasContainer.getArenaAt(var2.getLocation());
         if (var3 != null) {
            if (!ConfigValue.hanging_interactable) {
               var1.setCancelled(true);
            } else {
               if (var1.getCause() == RemoveCause.EXPLOSION && ConfigValue.explosion_entities_blacklist.contains(var2.getType())) {
                  var1.setCancelled(true);
               }
            }
         }
      }
   }
}
