package de.marcely.bedwars.shop.upgrade.layout;

import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.AddItemCondition;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.shop.upgrade.AbstractUpgradeShopLayoutHandler;

public final class NormalUpgradeShopLayout extends AbstractUpgradeShopLayoutHandler {
   public GUI build(OpenEvent var1) {
      ChestGUI var2 = new ChestGUI(3, var1.getDefaultGUITitle());
      int var3 = 0;
      byte var4 = 19;

      for (UpgradeLevel var6 : var1.getUpgradeLevels()) {
         if (var3 > 13) {
            break;
         }

         if (var3 != 0 && var3 % 7 == 0) {
            var2.setHeight(var2.getHeight() + 2);
            var4 += 11;
         }

         XMaterial var7;
         switch (var1.getUpgradeState(var6.getUpgrade())) {
            case NOT_UPGRADEABLE:
               var7 = XMaterial.RED_DYE;
               break;
            case UPGRADEABLE:
               var7 = XMaterial.ORANGE_DYE;
               break;
            case MAXIMUM:
               var7 = XMaterial.LIME_DYE;
               break;
            default:
               throw new UnsupportedOperationException();
         }

         ItemStack var8 = ItemBuilder.of(var7).emptyName().build();
         var2.addItem(var1.build(var6), AddItemCondition.within(1, 7, 1, 6));
         var2.setItem(var8, var4 + var3);
         var3++;
      }

      var2.setHeight(var2.getHeight() + 1);
      return var2;
   }
}
