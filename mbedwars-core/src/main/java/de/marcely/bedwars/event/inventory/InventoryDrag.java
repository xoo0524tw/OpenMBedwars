package de.marcely.bedwars.event.inventory;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import de.marcely.bedwars.core.Service;

public final class InventoryDrag implements Listener {
   @EventHandler(ignoreCancelled = true)
   public void onInventoryDrag(InventoryDragEvent var1) {
      Player var2 = (Player)var1.getWhoClicked();
      if (var1.getInventory().getType() != InventoryType.PLAYER) {
         GUI var3 = (GUI)Service.weakMetadataStore.get(var2, Key.OPEN_GUI);
         if (var3 != null && !var3.areItemsMoveable()) {
            if (var1.getInventory().getType() == InventoryType.CHEST && var3 instanceof ChestGUI) {
               int var4 = ((ChestGUI)var3).getHeight();
               if (var1.getRawSlots().stream().anyMatch(var1x -> var1x < var4 * 9)) {
                  var1.setCancelled(true);
               }
            } else {
               var1.setCancelled(true);
            }
         }
      }
   }
}
