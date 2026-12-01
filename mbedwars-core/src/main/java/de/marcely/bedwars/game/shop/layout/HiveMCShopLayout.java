package de.marcely.bedwars.game.shop.layout;

import de.marcely.bedwars.shop.AbstractShopLayoutHandler;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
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
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class HiveMCShopLayout extends AbstractShopLayoutHandler {
   private static final String ICON = "▶";

   public GUI build(OpenEvent var1) {
      ChestGUI var2 = new ChestGUI(0, var1.getSituationalGUITitle());
      Player var3 = var1.getPlayer();
      if (var1.getOpenPage() == null) {
         for (ShopPage var5 : var1.getPages()) {
            ItemStack var6 = ItemBuilder.of(var5.getIcon())
               .addEmptyLore()
               .addLoreNLable(Message.of(Messages.Shop_D_HiveMC_ClickToView).withPlaceholder("icon", "▶").withPlaceholder("item", var5.getDisplayName()).done(var3))
               .build();
            var5.setIcon(var6);
            var2.addItem(var1.build(var5), AddItemCondition.within(1, 7, 1, 5));
         }

         var2.formatAnyRow(CenterFormat.CENTRALIZED_EVEN, 1, 7);
         var2.setHeight(var2.getHeight() + 1);
      } else {
         for (ShopItem var11 : var1.getPageItems()) {
            ItemBuilder var13 = ItemBuilder.of(var11.getIcon())
               .name(
                  ""
                     + ChatColor.WHITE
                     + ChatColor.BOLD
                     + ((ShopProduct)var11.getProducts().get(0)).getAmount()
                     + "x "
                     + ChatColor.AQUA
                     + ChatColor.BOLD
                     + ((ShopProduct)var11.getProducts().get(0)).getDisplayName(var3)
               )
               .clearLore();

            for (int var7 = 1; var7 < var11.getProducts().size(); var7++) {
               ShopProduct var8 = (ShopProduct)var11.getProducts().get(var7);
               var13.addLore("" + ChatColor.WHITE + ChatColor.BOLD + var8.getAmount() + "x " + ChatColor.AQUA + ChatColor.BOLD + var8.getDisplayName(var3));
            }

            var13.addEmptyLore();
            var13.addLoreNLable(Message.of(Messages.Shop_D_HiveMC_Cost).done(var3));

            for (ShopPrice var19 : var11.getPrices()) {
               var13.addLore("  " + ChatColor.AQUA + var19.getAmount(var3) + " " + var19.getDisplayName(var3));
            }

            var13.addEmptyLore();
            var13.addLoreNLable(Message.of(Messages.Shop_D_HiveMC_ClickToBuy).withPlaceholder("icon", "▶").done(var3));
            var11.setIcon(var13.build());
            var2.addItem(var1.build(var11), AddItemCondition.within(1, 7, 1, 5));
         }

         var2.formatAnyRow(CenterFormat.CENTRALIZED_EVEN, 1, 7);
         var2.setHeight(var2.getHeight() + 1);
         int var10 = (1 + var1.getPages().indexOf(var1.getOpenPage())) % 16;
         DyeColor var12 = DyeColor.getByData((byte)var10);
         ItemStack var14 = MaterialDyeGroup.STAINED_GLASS_PANE.createBuilder(var12).emptyName().build();

         for (int var16 = 0; var16 < 9; var16++) {
            var2.setItem(var14, var16, 0);
            var2.setItem(var14, var16, var2.getHeight() - 1);
         }

         for (int var17 = 0; var17 < var2.getHeight(); var17++) {
            var2.setItem(var14, 0, var17);
            var2.setItem(var14, 8, var17);
         }

         ItemStack var18 = ItemBuilder.of(XMaterial.BARRIER)
            .name(Message.of(Messages.Shop_D_HiveMC_GoBack).done(var3))
            .addEmptyLore()
            .addLore(Message.of(Messages.Shop_D_HiveMC_ReturnToMenu).done(var3))
            .addEmptyLore()
            .addLore(Message.of(Messages.Shop_D_HiveMC_ClickToGoBack).withPlaceholder("icon", "▶").done(var3))
            .build();
         var2.setItem(var1.buildHome(var18), 4, var2.getHeight() - 1);
      }

      return var2;
   }
}
