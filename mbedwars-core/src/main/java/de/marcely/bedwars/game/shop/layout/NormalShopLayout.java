package de.marcely.bedwars.game.shop.layout;

import de.marcely.bedwars.shop.AbstractShopLayoutHandler;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.api.game.shop.price.ShopPrice;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.CenterFormat;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.ArrayList;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class NormalShopLayout extends AbstractShopLayoutHandler {
   private ItemStack seperatorMaterial = XMaterial.BLUE_STAINED_GLASS_PANE.parseItem();

   public void readConfigProperties(ConfigurationSection var1) {
      this.seperatorMaterial = this.readItemStack(var1, "separator-material", this.seperatorMaterial);
   }

   public void writeConfigProperties(ConfigurationSection var1) {
      var1.set("separator-material", ItemStackUtil.serializeItemStack(this.seperatorMaterial));
   }

   public GUI build(OpenEvent var1) {
      Player var2 = var1.getPlayer();
      ChestGUI var3 = new ChestGUI(0, var1.getSituationalGUITitle());
      if (var1.getOpenPage() != null) {
         ItemStack var4 = ItemBuilder.of(var1.getOpenPage().getIcon()).glowing().build();
         var1.getOpenPage().setIcon(var4);
      }

      for (ShopPage var5 : var1.getPages()) {
         var3.addItem(var1.build(var5));
      }

      if (var1.getOpenPage() != null) {
         var3.setHeight(var3.getHeight() + 1);
         ItemStack var15 = ItemBuilder.of(this.seperatorMaterial).cloned().emptyName().build();

         for (int var16 = 0; var16 < 9; var16++) {
            var3.setItem(var15, var16, var3.getHeight() - 1);
         }

         int var17 = var3.getHeight() - 2;

         for (int var6 = 0; var6 < (var1.getPageItems().size() + 8) / 9; var6++) {
            if (var3.getHeight() + 2 > 6) {
               Console.warnConfig("The Normal shop does not support that amount of content!", "Shop");
               break;
            }

            ArrayList<ShopItem> var7 = new ArrayList<>();
            int var8 = Math.min(var1.getPageItems().size() - var6 * 9, 9);

            for (int var9 = 0; var9 < var8; var9++) {
               var7.add((ShopItem)var1.getPageItems().get(var9 + var6 * 9));
            }

            var3.setHeight(var3.getHeight() + 2);
            var17 += 2;
            int var18 = 0;

            for (ShopItem var11 : var7) {
               if (var11.getPrices().size() == 1) {
                  ShopPrice var12 = (ShopPrice)var11.getPrices().get(0);
                  ItemStack var13 = ItemBuilder.of(var12.getDisplayItem(var2)).name(ChatColor.WHITE + var12.getDisplayName(var2)).build();
                  var3.setItem(var13, var18, var17);
               } else if (var11.getPrices().size() >= 2) {
                  Console.warnConfig("The Normal shop layout only displays 1 price!", "Shop");
               }

               var3.setItem(var1.build(var11), var18, var17 + 1);
               var18++;
            }
         }
      }

      var3.formatAnyRow(CenterFormat.ALIGNED);
      return var3;
   }
}
