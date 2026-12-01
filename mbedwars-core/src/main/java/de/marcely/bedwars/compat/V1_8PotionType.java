package de.marcely.bedwars.compat;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;
import org.bukkit.potion.PotionType;

public enum V1_8PotionType {
   WATER(null, 0),
   REGEN(PotionType.REGEN, 900),
   SPEED(PotionType.SPEED, 3600),
   FIRE_RESISTANCE(PotionType.FIRE_RESISTANCE, 3600),
   POISON(PotionType.POISON, 900),
   INSTANT_HEAL(PotionType.INSTANT_HEAL, 0),
   NIGHT_VISION(PotionType.NIGHT_VISION, 3600),
   WEAKNESS(PotionType.WEAKNESS, 1800),
   STRENGTH(PotionType.STRENGTH, 3600),
   SLOWNESS(PotionType.SLOWNESS, 3600),
   JUMP(PotionType.JUMP, 3600),
   INSTANT_DAMAGE(PotionType.INSTANT_DAMAGE, 0),
   WATER_BREATHING(PotionType.WATER_BREATHING, 3600),
   INVISIBILITY(PotionType.INVISIBILITY, 3600);

   private final PotionType bukkitType;
   private final int duration;

   V1_8PotionType(PotionType var3, int var4) {
      this.bukkitType = var3;
      this.duration = var4;
   }

   public int getId() {
      return this.ordinal();
   }

   @Nullable
   public static V1_8PotionType byId(int var0) {
      return var0 >= 0 && var0 < values().length ? values()[var0] : null;
   }

   @Generated
   public PotionType toBukkit() {
      return this.bukkitType;
   }

   @Generated
   public int getDuration() {
      return this.duration;
   }
}
