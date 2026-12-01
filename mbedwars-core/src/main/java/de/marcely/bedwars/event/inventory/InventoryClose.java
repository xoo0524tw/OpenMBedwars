package de.marcely.bedwars.event.inventory;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.tools.gui.GUI;
import java.util.function.Consumer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Service;

public final class InventoryClose implements Listener {
   @EventHandler
   public void onInventoryClose(InventoryCloseEvent var1) {
      Player var2 = (Player)var1.getPlayer();
      GUI var3 = (GUI)Service.weakMetadataStore.get(var2, Key.OPEN_GUI);
      if (var3 != null && !var3.ignoresCancelEvent()) {
         Service.weakMetadataStore.remove(var2, Key.OPEN_GUI);

         try {
            var3.onClose(var2);
         } catch (Throwable var8) {
            var8.printStackTrace();
         }

         for (Consumer var5 : var3.getCloseListeners()) {
            try {
               var5.accept(var2);
            } catch (Throwable var7) {
               var7.printStackTrace();
            }
         }
      } else {
         Location var4 = (Location)Service.weakMetadataStore.remove(var2, Key.OPEN_CUSTOM_CHEST);
         if (var4 != null) {
            Version.getHandler().simulateChestClosing(var4.getWorld(), var4.getBlockX(), var4.getBlockY(), var4.getBlockZ());
         }
      }
   }
}
