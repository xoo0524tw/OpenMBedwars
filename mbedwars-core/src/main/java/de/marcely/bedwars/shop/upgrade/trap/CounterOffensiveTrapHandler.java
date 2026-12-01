package de.marcely.bedwars.shop.upgrade.trap;

import de.marcely.bedwars.api.event.player.PlayerTriggerUpgradeEvent;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandlerType;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.shop.upgrade.handler.DefaultUpgradeTriggerHandler;

public final class CounterOffensiveTrapHandler extends DefaultUpgradeTriggerHandler {
   public CounterOffensiveTrapHandler() {
      super(UpgradeTriggerHandlerType.COUNTER_OFFENSIVE_TRAP, Messages.UpgradeShop_Name_CounterOffensiveTrap, Messages.UpgradeShop_Description_CounterOffensiveTrap, true);
   }

   @Override
   public void onTrigger(PlayerTriggerUpgradeEvent var1) {
      int var2 = (int)var1.getAmplifier();
      if (var2 >= 0 || var1.getDuration() > 0) {
         for (Player var4 : var1.getArena().getPlayersInTeam(var1.getTeam())) {
            if (!Service.spectatorsContainer.isSpectating(var4)) {
               var4.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, 20 * var1.getDuration(), var2));
               var4.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * var1.getDuration(), var2));
            }
         }
      }
   }
}
