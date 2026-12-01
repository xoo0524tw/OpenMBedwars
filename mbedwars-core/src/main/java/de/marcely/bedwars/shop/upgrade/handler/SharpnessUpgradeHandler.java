package de.marcely.bedwars.shop.upgrade.handler;

import de.marcely.bedwars.api.event.player.PlayerTriggerUpgradeEvent;
import de.marcely.bedwars.api.game.upgrade.TeamEnchantment;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandlerType;
import de.marcely.bedwars.api.game.upgrade.TeamEnchantment.Target;
import org.bukkit.enchantments.Enchantment;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.message.Messages;

public final class SharpnessUpgradeHandler extends DefaultUpgradeTriggerHandler {
   public SharpnessUpgradeHandler() {
      super(UpgradeTriggerHandlerType.SHARPNESS, Messages.UpgradeShop_Name_SwordDamage, Messages.UpgradeShop_Description_SwordDamage, false);
   }

   @Override
   public void onTrigger(PlayerTriggerUpgradeEvent var1) {
      int var2 = (int)var1.getAmplifier();
      Arena var3 = (Arena)var1.getArena().getNative();
      if (var2 >= 0) {
         var3.getTeamsHandler().addEnchantment(var1.getTeam(), new TeamEnchantment(Target.SWORD, Enchantment.DAMAGE_ALL, var2));
         var3.getTeamsHandler().addEnchantment(var1.getTeam(), new TeamEnchantment(Target.AXE, Enchantment.DAMAGE_ALL, var2));
      }
   }
}
