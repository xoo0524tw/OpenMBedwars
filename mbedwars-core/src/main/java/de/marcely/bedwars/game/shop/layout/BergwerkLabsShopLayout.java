package de.marcely.bedwars.game.shop.layout;

import de.marcely.bedwars.shop.AbstractShopLayoutHandler;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.api.game.shop.price.ShopPrice;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class BergwerkLabsShopLayout extends AbstractShopLayoutHandler {
   private static final ItemStack GLASS = ItemBuilder.of(XMaterial.BLACK_STAINED_GLASS_PANE).emptyName().build();

   public GUI build(OpenEvent var1) {
      ChestGUI var2 = new ChestGUI(0, var1.getSituationalGUITitle());
      Player var3 = var1.getPlayer();
      if (var1.getOpenPage() == null) {
         var1.setOpenPage((ShopPage)var1.getPages().get(0));
         var2.setTitle(var1.getSituationalGUITitle());
      }

      List var4 = var1.getPageItems();
      var1.getOpenPage().setIcon(ItemBuilder.of(var1.getOpenPage().getIcon()).glowing().build());

      for (ShopPage var6 : var1.getPages()) {
         ItemBuilder var7 = ItemBuilder.of(var6.getIcon());
         this.formatPageName(var7, var6, var3, var0 -> ChatColor.GOLD + ">> " + ChatColor.YELLOW + var0);
         var6.setIcon(var7.build());
         var2.addItem(var1.build(var6));
      }

      var2.setHeight(var2.getHeight() + 1);

      for (int var15 = 0; var15 < 9; var15++) {
         var2.setItem(GLASS, var15, var2.getHeight() - 1);
      }

      if (var4.isEmpty()) {
         return var2;
      }

      var2.setHeight(var2.getHeight() + 4);
      int var16 = (Integer)var1.getData(0);
      int var17 = var16 / 6 + 1;
      int var18 = var4.size() - var16;
      if (var18 > 6) {
         ItemStack var8 = ItemBuilder.of(XMaterial.PAPER).name(Message.of(Messages.Shop_D_BergwerkLABS_ChangePage).withPlaceholder("page", "" + (var17 + 1)).done(var3)).build();
         var18 = 6;
         var1.getOpenPage().setIcon(var8);
         var2.setItem(var1.build(var1.getOpenPage(), var16 + var18), 8, var2.getHeight() - 3);
      } else {
         var2.setItem(ItemBuilder.of(XMaterial.BARRIER).emptyName().build(), 8, var2.getHeight() - 3);
      }

      if (var16 >= 1) {
         ItemStack var19 = ItemBuilder.of(XMaterial.PAPER).name(Message.of(Messages.Shop_D_BergwerkLABS_ChangePage).withPlaceholder("page", "" + (var17 - 1)).done(var3)).build();
         var1.getOpenPage().setIcon(var19);
         var2.setItem(var1.build(var1.getOpenPage(), var16 - 6), 8, var2.getHeight() - 4);
      } else {
         ItemStack var20 = ItemBuilder.of(XMaterial.BOOK).name(Message.of(Messages.Shop_D_BergwerkLABS_CurrentPage).done(var3)).glowing().build();
         var2.setItem(var20, 8, var2.getHeight() - 4);
      }

      for (int var21 = 0; var21 < var18; var21++) {
         ShopItem var9 = (ShopItem)var4.get(var21 + var16);
         if (var9.getPrices().size() >= 2) {
            Console.warnConfig("The BergwerkLABS shop layout only displays 1 price!", "Shop");
         }

         if (!var9.getPrices().isEmpty()) {
            ShopPrice var10 = (ShopPrice)var9.getPrices().get(0);
            int var11 = var21 + 1;
            ItemStack var12 = ItemBuilder.of(var10.getDisplayItem(var3)).name(ChatColor.WHITE + var10.getDisplayName(var3)).build();
            var2.setItem(var12, var11, var2.getHeight() - 4);
            var2.setItem(var9.getIcon(), var11, var2.getHeight() - 3);
            ShopItem var13 = var9.clone();
            ItemStack var14;
            if (var9.calcPurchasableQuantity(var3) >= 1) {
               var14 = ItemBuilder.of(XMaterial.LIME_DYE).name(Message.of(Messages.Shop_D_BergwerkLABS_Buy).done(var3)).build();
            } else {
               var14 = ItemBuilder.of(XMaterial.GRAY_DYE).name(Message.of(Messages.Shop_D_BergwerkLABS_Buy_TooExpensive).done(var3)).build();
            }

            var13.setIcon(var14);
            var2.setItem(var1.build(var13), var11, var2.getHeight() - 1);
         }
      }

      for (int var22 = 0; var22 < 9; var22++) {
         var2.setItem(GLASS, var22, var2.getHeight() - 2);
      }

      return var2;
   }
}
