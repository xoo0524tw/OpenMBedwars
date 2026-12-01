package de.marcely.bedwars.game.shop.layout;

import de.marcely.bedwars.shop.AbstractShopLayoutHandler;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.api.game.shop.price.ShopPrice;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.AddItemCondition;
import de.marcely.bedwars.tools.gui.CenterFormat;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class MinesuchtShopLayout extends AbstractShopLayoutHandler {
   private static final ItemStack GLASS = ItemBuilder.of(XMaterial.GRAY_STAINED_GLASS_PANE).emptyName().build();

   public GUI build(OpenEvent var1) {
      Player var2 = var1.getPlayer();
      ChestGUI var3 = new ChestGUI(0, var1.getSituationalGUITitle());
      if (var1.getOpenPage() != null) {
         ItemStack var4 = ItemBuilder.of(var1.getOpenPage().getIcon()).glowing().build();
         var1.getOpenPage().setIcon(var4);
      }

      for (int var11 = 0; var11 < 9; var11++) {
         var3.addItem(GLASS);
      }

      for (ShopPage var5 : var1.getPages()) {
         var3.addItem(var1.build(var5));
      }

      for (int var13 = 1; var13 < var3.getHeight(); var13++) {
         var3.formatRow(var13, CenterFormat.CENTRALIZED_EVEN);
      }

      var3.setHeight(var3.getHeight() + 1);

      for (int var14 = 0; var14 < 9; var14++) {
         var3.setItem(GLASS, var14, var3.getHeight() - 1);
      }

      int var15 = var3.getHeight();
      if (var1.getOpenPage() != null) {
         var3.setHeight(6);
         int var16 = (int)((6 - var15) / 1.5F);

         for (ShopItem var7 : var1.getPageItems()) {
            ItemBuilder var8 = ItemBuilder.of(var7.getIcon()).clearLore().addEmptyLore();

            for (ShopPrice var10 : var7.getPrices()) {
               var8.addLore(ChatColor.WHITE + "" + var10.getAmount(var2) + " " + var10.getDisplayName(var2));
            }

            var7.setIcon(var8.build());
            var3.addItem(var1.build(var7), AddItemCondition.withinY(var16, 6));
         }

         for (int var17 = var16; var17 < 6; var17++) {
            var3.formatRow(var17, CenterFormat.ALIGNED);
         }

         for (int var18 = 0; var18 < 9; var18++) {
            var3.formatColumn(var18, CenterFormat.ALIGNED, var15, 5);
         }
      }

      return var3;
   }
}
