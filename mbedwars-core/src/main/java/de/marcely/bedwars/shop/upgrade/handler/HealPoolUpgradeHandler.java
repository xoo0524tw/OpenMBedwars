package de.marcely.bedwars.shop.upgrade.handler;

import de.marcely.bedwars.api.event.player.PlayerTriggerUpgradeEvent;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandlerType;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.message.Messages;

public final class HealPoolUpgradeHandler extends DefaultUpgradeTriggerHandler {
   public HealPoolUpgradeHandler() {
      super(UpgradeTriggerHandlerType.HEAL_POOL, Messages.UpgradeShop_Name_HealRange, Messages.UpgradeShop_Description_HealRange, false);
   }

   @Override
   public void onTrigger(PlayerTriggerUpgradeEvent var1) {
      Arena var2 = (Arena)var1.getArena().getNative();
      int var3 = (int)var1.getAmplifier();
      if (var3 >= 0) {
         var2.getTeamsHandler().addPotionEffect(var1.getTeam(), true, PotionEffectType.REGENERATION, var3);
      }
   }
}
