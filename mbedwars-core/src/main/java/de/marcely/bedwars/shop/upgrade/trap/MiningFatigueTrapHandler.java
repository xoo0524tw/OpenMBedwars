package de.marcely.bedwars.shop.upgrade.trap;

import de.marcely.bedwars.api.event.player.PlayerTriggerUpgradeEvent;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandlerType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.shop.upgrade.handler.DefaultUpgradeTriggerHandler;

public final class MiningFatigueTrapHandler extends DefaultUpgradeTriggerHandler {
   public MiningFatigueTrapHandler() {
      super(UpgradeTriggerHandlerType.MINING_FATIGUE_TRAP, Messages.UpgradeShop_Name_EnemyMiningFatigue, Messages.UpgradeShop_Description_EnemyMiningFatigue, true);
   }

   @Override
   public void onTrigger(PlayerTriggerUpgradeEvent var1) {
      if (var1.getPlayer() != null) {
         int var2 = (int)var1.getAmplifier();
         if (var2 >= 0 || var1.getDuration() > 0) {
            var1.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, 20 * var1.getDuration(), var2));
         }
      }
   }
}
