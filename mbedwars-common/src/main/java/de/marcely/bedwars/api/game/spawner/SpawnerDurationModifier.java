package de.marcely.bedwars.api.game.spawner;

import org.bukkit.plugin.Plugin;

public interface SpawnerDurationModifier {
   String ID_DEFAULT_BASE = "bedwars:base";
   String ID_DEFAULT_UPGRADEDEALER = "bedwars:upgrade_dealer";

   String getId();

   Plugin getPlugin();

   Spawner getSpawner();

   SpawnerDurationModifier.Operation getOperation();

   double getValue();

   void setValue(double var1);

   boolean isPresent();

   enum Operation {
      SET,
      ADD,
      MULTIPLY;
   }
}
