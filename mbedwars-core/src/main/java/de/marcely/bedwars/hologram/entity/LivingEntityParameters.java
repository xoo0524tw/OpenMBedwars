package de.marcely.bedwars.hologram.entity;

import org.bukkit.entity.EntityType;
import de.marcely.bedwars.hologram.packet.PacketHologramParameters;

public final class LivingEntityParameters extends PacketHologramParameters {
   public EntityType entityType = EntityType.PIG;

   public LivingEntityParameters entityType(EntityType var1) {
      this.entityType = var1;
      return this;
   }

   public static LivingEntityParameters villagerDefault() {
      return new LivingEntityParameters().entityType(EntityType.VILLAGER);
   }
}
