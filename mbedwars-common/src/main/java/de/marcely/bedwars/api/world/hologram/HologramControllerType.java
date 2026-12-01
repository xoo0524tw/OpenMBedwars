package de.marcely.bedwars.api.world.hologram;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Locale;

public enum HologramControllerType {
   DEALER,
   UPGRADE_DEALER,
   TEAM_SELECTOR,
   STATS_HOLO,
   ARENASGUI_OPENER,
   RANKING_STATUE,
   DEAD;

   public String getInternalId() {
      return this.name().toLowerCase(Locale.ENGLISH);
   }

   @Nullable
   public static HologramControllerType fromInternalId(String var0) {
      try {
         return valueOf(var0.toUpperCase(Locale.ENGLISH));
      } catch (IllegalArgumentException var2) {
         return null;
      }
   }
}
