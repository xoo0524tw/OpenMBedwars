package de.marcely.bedwars.shop.upgrade.trap;

import de.marcely.bedwars.api.event.player.PlayerTriggerUpgradeEvent;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandlerType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.shop.upgrade.handler.DefaultUpgradeTriggerHandler;

public final class RegularTrapHandler extends DefaultUpgradeTriggerHandler {
   public RegularTrapHandler() {
      super(UpgradeTriggerHandlerType.REGULAR_TRAP, Messages.UpgradeShop_Name_EnemyTrap, Messages.UpgradeShop_Description_EnemyTrap, true);
   }

   @Override
   public void onTrigger(PlayerTriggerUpgradeEvent var1) {
      if (var1.getPlayer() != null) {
         int var2 = (int)var1.getAmplifier();
         if (var2 >= 0 || var1.getDuration() > 0) {
            var1.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 20 * var1.getDuration(), var2));
            var1.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 20 * var1.getDuration(), var2));
         }
      }
   }
}
