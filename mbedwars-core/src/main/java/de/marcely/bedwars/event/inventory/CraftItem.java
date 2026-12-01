package de.marcely.bedwars.event.inventory;

import de.marcely.bedwars.api.arena.ArenaStatus;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;

public final class CraftItem implements Listener {
   @EventHandler
   public void onCraftItem(CraftItemEvent var1) {
      Arena var2 = Service.arenasContainer.getArenaByPlayer((Player)var1.getWhoClicked());
      if (var2 != null && (var2.getStatus() != ArenaStatus.RUNNING || !ConfigValue.interacting_gui)) {
         var1.setCancelled(true);
      }
   }
}
