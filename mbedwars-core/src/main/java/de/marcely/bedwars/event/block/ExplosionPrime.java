package de.marcely.bedwars.event.block;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import de.marcely.bedwars.core.Service;

public final class ExplosionPrime implements Listener {
   @EventHandler
   public void onExplosionPrime(ExplosionPrimeEvent var1) {
      if (Service.arenasContainer.getArenaAt(var1.getEntity().getLocation()) != null) {
         var1.setFire(false);
      }
   }
}
