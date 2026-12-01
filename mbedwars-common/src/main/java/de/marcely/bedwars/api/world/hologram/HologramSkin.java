package de.marcely.bedwars.api.world.hologram;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.entity.EntityType;

public interface HologramSkin {
   HologramSkinType getType();

   HologramEntity getHologram();

   EntityType getEntityType();

   int getEntityId();

   float getWidth();

   float getHeight();

   @Nullable
   Object getNMSEntity();
}
