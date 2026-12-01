package de.marcely.bedwars.game.shop.layout;

import de.marcely.bedwars.shop.AbstractShopLayoutHandler;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.api.game.shop.price.ShopPrice;
import de.marcely.bedwars.api.game.shop.product.ShopProduct;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.AddItemCondition;
import de.marcely.bedwars.tools.gui.CenterFormat;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class HypixelShopLayout extends AbstractShopLayoutHandler {
   public GUI build(OpenEvent var1) {
      ChestGUI var2 = new ChestGUI(0, var1.getSituationalGUITitle());
      Player var3 = var1.getPlayer();
      Arena var4 = Service.arenasContainer.getArenaByPlayer(var3);
      if (var1.getOpenPage() == null) {
         for (ShopPage var6 : var1.getPages()) {
            List<? extends ShopItem> var7 = var6.getVisiblePageItems(var4 != null ? var4.getApiArena() : null, var3);
            ItemBuilder var8 = ItemBuilder.of(var6.getIcon()).clearLore().addLoreNLable(Message.of(Messages.Shop_D_HyPixel_Available).done(var3));

            for (ShopItem var10 : var7) {
               var8.addLore(ChatColor.DARK_GRAY + " • " + ChatColor.GRAY + var10.getDisplayName());
            }

            var8.addEmptyLore();
            var8.addLoreNLable(Message.of(Messages.Shop_D_HyPixel_ClickToBrowse).done(var3));
            var6.setIcon(var8.build());
            var2.addItem(var1.build(var6), AddItemCondition.within(1, 7, 1, 5));
         }

         var2.setHeight(var2.getHeight() + 1);
      } else {
         for (ShopItem var14 : var1.getPageItems()) {
            if (var14.getPrices().size() >= 2) {
               Console.warnConfig("The HyPixel shop layout only displays 1 price per item!", "Shop");
            }

            if (!var14.getPrices().isEmpty()) {
               ShopPrice var15 = (ShopPrice)var14.getPrices().get(0);
               int var16 = var15.getAmount(var3);
               ItemBuilder var17 = ItemBuilder.of(var14.getIcon()).clearLore().addLoreNLable(Message.of(Messages.Shop_D_HyPixel_Items).done(var3));

               for (ShopProduct var11 : var14.getProducts()) {
                  var17.addLore(ChatColor.DARK_GRAY + " • " + ChatColor.GRAY + var11.getDisplayName(var3) + ChatColor.DARK_GRAY + " x" + var11.getAmount());
               }

               var17.addEmptyLore();
               var17.addLoreNLable(Message.of(Messages.Shop_D_HyPixel_Cost).withPlaceholder("amount", var16).withPlaceholder("type", var15.getDisplayName(var3, var16)).withPlaceholder("color", "").done(var3));
               var17.addEmptyLore();
               var17.addLoreNLable(
                  Message.of(var14.calcPurchasableQuantity(var3) > 0 ? Messages.Shop_D_HyPixel_ClickToPurchase : Messages.Shop_D_HyPixel_TooExpensive)
                     .withPlaceholder("amount", var16)
                     .withPlaceholder("type", ChatColor.stripColor(var15.getDisplayName(var3, var16)))
                     .withPlaceholder("color", "")
                     .done(var3)
               );
               var14.setIcon(var17.build());
               var2.addItem(var1.build(var14), AddItemCondition.within(1, 7, 1, 5));
            }
         }

         var2.setHeight(var2.getHeight() + 1);
         ItemStack var13 = ItemBuilder.of(XMaterial.ARROW).name(Message.of(Messages.Shop_D_HyPixel_GoBack).done(var3)).build();
         var2.setItem(var1.buildHome(var13), 4, var2.getHeight() - 1);
      }

      var2.formatAnyRow(CenterFormat.CENTRALIZED_EVEN, 1, 7);
      return var2;
   }
}
