package de.marcely.bedwars.api.world.hologram.skin;

import de.marcely.bedwars.api.world.hologram.HologramSkin;
import org.bukkit.entity.EntityType;

public interface LivingEntityHologramSkin extends HologramSkin, BukkitEntitySkin, DamageableSkin, EquippableSkin {
   void setEntityType(EntityType var1);

   EntityType getEntityType();
}
