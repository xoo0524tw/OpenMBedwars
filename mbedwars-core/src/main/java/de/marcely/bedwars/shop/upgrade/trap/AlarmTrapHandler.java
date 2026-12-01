package de.marcely.bedwars.shop.upgrade.trap;

import de.marcely.bedwars.api.event.player.PlayerTriggerUpgradeEvent;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandlerType;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.shop.upgrade.handler.DefaultUpgradeTriggerHandler;

public final class AlarmTrapHandler extends DefaultUpgradeTriggerHandler {
   public AlarmTrapHandler() {
      super(UpgradeTriggerHandlerType.ALARM_TRAP, Messages.UpgradeShop_Name_EnemyAlarmTrap, Messages.UpgradeShop_Description_EnemyAlarmTrap, true);
   }

   @Override
   public void onTrigger(PlayerTriggerUpgradeEvent var1) {
      if (var1.getPlayer() != null) {
         var1.getPlayer().removePotionEffect(PotionEffectType.INVISIBILITY);
      }
   }
}
