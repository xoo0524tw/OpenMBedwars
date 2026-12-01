package de.marcely.bedwars.api.world.hologram.skin;

import de.marcely.bedwars.api.world.hologram.HologramEquipment;
import de.marcely.bedwars.api.world.hologram.HologramSkin;

public interface EquippableSkin extends HologramSkin {
   HologramEquipment getEquipment();
}
