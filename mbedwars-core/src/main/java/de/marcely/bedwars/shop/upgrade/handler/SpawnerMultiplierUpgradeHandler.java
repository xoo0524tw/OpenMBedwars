package de.marcely.bedwars.shop.upgrade.handler;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerTriggerUpgradeEvent;
import de.marcely.bedwars.api.game.spawner.Spawner;
import de.marcely.bedwars.api.game.spawner.SpawnerDurationModifier;
import de.marcely.bedwars.api.game.spawner.SpawnerDurationModifier.Operation;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandlerType;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.message.Messages;

public final class SpawnerMultiplierUpgradeHandler extends DefaultUpgradeTriggerHandler {
   public SpawnerMultiplierUpgradeHandler() {
      super(UpgradeTriggerHandlerType.SPAWNER_MULTIPLIER, Messages.UpgradeShop_Name_SpawnerMultiplier, Messages.UpgradeShop_Description_SpawnerMultiplier, false);
   }

   @Override
   public void onTrigger(PlayerTriggerUpgradeEvent var1) {
      double var2 = 1.0 / Math.max(0.1, var1.getAmplifier());

      for (Spawner var5 : var1.getArena().getSpawners()) {
         Team var6 = var1.getArena().getTeamByBaseLocation(var5.getLocation());
         if (var6 == var1.getTeam()) {
            SpawnerDurationModifier var7 = var5.getDropDurationModifier("bedwars:upgrade_dealer");
            if (var7 == null) {
               var5.addDropDurationModifier("bedwars:upgrade_dealer", MBedwars.instance, Operation.MULTIPLY, var2);
            } else {
               var7.setValue(var2);
            }
         }
      }
   }
}
