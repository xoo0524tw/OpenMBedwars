package de.marcely.bedwars.shop.upgrade.handler;

import de.marcely.bedwars.api.event.player.PlayerTriggerUpgradeEvent;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandlerType;
import org.bukkit.potion.PotionEffectType;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.message.Messages;

public final class HasteUpgradeHandler extends DefaultUpgradeTriggerHandler {
   public HasteUpgradeHandler() {
      super(UpgradeTriggerHandlerType.HASTE, Messages.UpgradeShop_Name_Haste, Messages.UpgradeShop_Description_Haste, false);
   }

   @Override
   public void onTrigger(PlayerTriggerUpgradeEvent var1) {
      int var2 = (int)var1.getAmplifier();
      Arena var3 = (Arena)var1.getArena().getNative();
      var3.getTeamsHandler().addPotionEffect(var1.getTeam(), false, PotionEffectType.FAST_DIGGING, var2);
   }
}
