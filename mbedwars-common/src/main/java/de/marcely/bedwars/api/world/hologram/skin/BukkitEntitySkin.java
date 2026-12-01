package de.marcely.bedwars.api.world.hologram.skin;

import org.bukkit.entity.Entity;

public interface BukkitEntitySkin {
   Entity getBukkitEntity();

   void updateBukkitMetadata();
}
