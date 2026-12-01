package de.marcely.bedwars.api.world.hologram.skin;

import de.marcely.bedwars.api.world.hologram.HologramSkin;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.VarSound;

public interface DamageableSkin extends HologramSkin {
   @Nullable
   VarSound getDamageSound();

   @Nullable
   VarSound getDeathSound();

   float getHealth();

   boolean setHealth(float var1);

   void attack(float var1);
}
