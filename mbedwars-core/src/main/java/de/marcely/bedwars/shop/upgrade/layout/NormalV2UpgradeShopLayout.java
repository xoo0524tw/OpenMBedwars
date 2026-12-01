package de.marcely.bedwars.shop.upgrade.layout;

import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.shop.upgrade.AbstractUpgradeShopLayoutHandler;
import de.marcely.bedwars.shop.upgrade.UpgradeShop;

public final class NormalV2UpgradeShopLayout extends AbstractUpgradeShopLayoutHandler {
   private final int[] upgradeSlots = new int[]{10, 11, 12, 28, 29, 30};
   private final int[] trapSlots = new int[]{14, 15, 16, 32, 33, 34};

   public GUI build(OpenEvent var1) {
      ChestGUI var2 = new ChestGUI(6, var1.getDefaultGUITitle());
      ArrayList var3 = new ArrayList();
      ArrayList var4 = new ArrayList();

      for (UpgradeLevel var6 : var1.getUpgradeLevels()) {
         if (var6.isTrap()) {
            var4.add(var6);
         } else {
            var3.add(var6);
         }
      }

      this.populateSection(var1, var2, var3, this.upgradeSlots);
      this.populateSection(var1, var2, var4, this.trapSlots);
      UpgradeShop.populateTrapQueueRow(var2, var1, 5);
      return var2;
   }

   private void populateSection(OpenEvent var1, ChestGUI var2, List<UpgradeLevel> var3, int[] var4) {
      int var5 = 0;

      for (UpgradeLevel var7 : var3) {
         if (var4.length == var5 + 1) {
            break;
         }

         XMaterial var8;
         switch (var1.getUpgradeState(var7.getUpgrade())) {
            case NOT_UPGRADEABLE:
               var8 = XMaterial.GRAY_DYE;
               break;
            case UPGRADEABLE:
               var8 = XMaterial.LIME_DYE;
               break;
            case MAXIMUM:
               var8 = XMaterial.RED_DYE;
               break;
            default:
               throw new UnsupportedOperationException();
         }

         ItemStack var9 = ItemBuilder.of(var8).emptyName().build();
         int var10 = var4[var5];
         if (var5 == 0 && var3.size() == 1 || var5 == 3 && var3.size() == 4) {
            var10 = var4[var5 + 1];
         }

         var2.setItem(var1.build(var7), var10);
         var2.setItem(var9, var10 + 9);
         var5++;
      }
   }
}
