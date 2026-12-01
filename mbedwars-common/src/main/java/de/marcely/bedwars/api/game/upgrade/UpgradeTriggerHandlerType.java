package de.marcely.bedwars.api.game.upgrade;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum UpgradeTriggerHandlerType {
   SHARPNESS("bedwars:sharpness"),
   ARMOR_PROTECTION("bedwars:armor_protection"),
   FEATHER_FALL("bedwars:feather_fall"),
   HASTE("bedwars:haste"),
   SPAWNER_MULTIPLIER("bedwars:spawner_multiplier"),
   HEAL_POOL("bedwars:heal_pool"),
   REGULAR_TRAP("bedwars:regular_trap"),
   COUNTER_OFFENSIVE_TRAP("bedwars:counter_offensive_trap"),
   ALARM_TRAP("bedwars:alarm_trap"),
   MINING_FATIGUE_TRAP("bedwars:mining_fatigue_trap"),
   PLUGIN(null);

   private final String id;

   UpgradeTriggerHandlerType(@Nullable String var3) {
      this.id = var3;
   }

   @Nullable
   public String getId() {
      return this.id;
   }
}
