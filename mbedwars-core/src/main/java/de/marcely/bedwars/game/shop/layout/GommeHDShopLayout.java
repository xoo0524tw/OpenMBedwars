package de.marcely.bedwars.game.shop.layout;

import de.marcely.bedwars.shop.AbstractShopLayoutHandler;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.AddItemCondition;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import de.marcely.bedwars.tools.gui.type.VillagerGUI;
import org.bukkit.inventory.ItemStack;

public final class GommeHDShopLayout extends AbstractShopLayoutHandler {
   private final ItemStack GLASS_PANE = ItemBuilder.of(XMaterial.BLACK_STAINED_GLASS_PANE).emptyName().build();

   public GUI build(OpenEvent var1) {
      if (var1.getOpenPage() != null) {
         VillagerGUI var5 = new VillagerGUI(var1.getSituationalGUITitle());

         for (ShopItem var10 : var1.getPageItems()) {
            if (!var10.getPrices().isEmpty()) {
               var5.addOffer(var1.buildOffer(var10));
            }
         }

         return var5;
      } else {
         ChestGUI var2 = new ChestGUI(0, var1.getSituationalGUITitle());

         for (int var3 = 0; var3 < 9; var3++) {
            var2.addItem(this.GLASS_PANE);
         }

         for (ShopPage var4 : var1.getPages()) {
            var2.addItem(var1.build(var4));
         }

         int var7 = var2.getHeight();
         var2.setHeight(var7 + 1);

         for (int var9 = 0; var9 < 9; var9++) {
            var2.addItem(this.GLASS_PANE, AddItemCondition.withinY(var7, var7 + 1));
         }

         return var2;
      }
   }
}
