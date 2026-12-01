package de.marcely.bedwars.event.entity;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Marker;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import de.marcely.bedwars.core.Service;

public final class EntityDeath implements Listener {
   @EventHandler
   public void onEntityDeath(EntityDeathEvent var1) {
      if (Service.weakMetadataStore.hasMarker(var1.getEntity(), Marker.REMOVE_DEATH_DROPS)) {
         var1.getDrops().clear();
      }
   }

   public static void markRemoveDeathDrops(Entity var0) {
      Service.weakMetadataStore.addMarker(var0, Marker.REMOVE_DEATH_DROPS);
   }
}
