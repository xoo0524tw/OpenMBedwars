package de.marcely.bedwars.event.world;

import java.util.ArrayList;
import java.util.Collection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldInitEvent;

public final class WorldInit implements Listener {
   private static Collection<String> worldsPendingDisableSpawnInMemory = new ArrayList<>(2);

   @EventHandler
   public void onWorldInit(WorldInitEvent var1) {
      if (worldsPendingDisableSpawnInMemory.remove(var1.getWorld().getName())) {
         var1.getWorld().setKeepSpawnInMemory(false);
      }
   }

   public static void disableSpawnInMemoryOnInit(String var0) {
      if (!worldsPendingDisableSpawnInMemory.contains(var0)) {
         worldsPendingDisableSpawnInMemory.add(var0);
      }
   }
}
