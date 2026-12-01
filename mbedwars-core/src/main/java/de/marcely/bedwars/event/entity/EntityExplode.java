package de.marcely.bedwars.event.entity;

import java.util.UUID;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;
import de.marcely.bedwars.event.block.Explode;
import de.marcely.bedwars.util.Util;

public final class EntityExplode implements Listener {
   @EventHandler
   public void onEntityExplode(EntityExplodeEvent var1) {
      float var2 = Double.isFinite(var1.getYield()) ? var1.getYield() : 0.0F;
      UUID var3 = Util.getCompanionOwner(var1.getEntity());
      Explode var4 = new Explode(var1.getEntity(), var1.getEntity().getLocation(), var2, var3, var1.blockList(), var1.isCancelled());
      var4.handle();
      var1.setCancelled(var4.cancel);
   }
}
