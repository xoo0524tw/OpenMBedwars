package de.marcely.bedwars.hologram.entity;

import de.marcely.bedwars.api.world.hologram.skin.EquippableSkin;
import de.marcely.bedwars.hologram.packet.PacketHologramEquipment;

public interface EquipmentHolder extends EquippableSkin {
   PacketHologramEquipment getEquipmentImpl();
}
