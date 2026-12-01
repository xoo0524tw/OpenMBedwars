package de.marcely.bedwars.game.shop.layout;

import de.marcely.bedwars.shop.AbstractShopLayoutHandler;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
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
import de.marcely.bedwars.tools.gui.type.VillagerGUI;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public final class RewinsideShopLayout extends AbstractShopLayoutHandler {
   private RewinsideShopLayout.Variant shopVariant = RewinsideShopLayout.Variant.CUSTOMIZABLE;

   public void readConfigProperties(ConfigurationSection var1) {
      this.shopVariant = this.readEnum(var1, "shop-variant", RewinsideShopLayout.Variant.class, this.shopVariant);
   }

   public void writeConfigProperties(ConfigurationSection var1) {
      var1.set("shop-variant", this.shopVariant.name());
   }

   public GUI build(OpenEvent var1) {
      boolean var2;
      switch (this.shopVariant) {
         case CUSTOMIZABLE:
            String var3 = var1.getPlayerProperties().get("bedwars:shopdesign_rewinside_variant").orElse("new");
            var2 = var3.equals("new");
            break;
         case OLD:
            var2 = false;
            break;
         case NEW:
            var2 = true;
            break;
         default:
            throw new IllegalStateException();
      }

      if (var1.getOpenPage() == null) {
         return this.drawHome(var1, var2);
      } else {
         return var2 ? this.drawNewShop(var1) : this.drawOldShop(var1);
      }
   }

   private ChestGUI createChestBase(OpenEvent var1) {
      ChestGUI var2 = new ChestGUI(0, var1.getSituationalGUITitle());
      if (var1.getOpenPage() != null) {
         ItemStack var3 = ItemBuilder.of(var1.getOpenPage().getIcon()).glowing().build();
         var1.getOpenPage().setIcon(var3);
      }

      for (ShopPage var4 : var1.getPages()) {
         var2.addItem(var1.build(var4));
      }

      return var2;
   }

   private GUI drawNewShop(OpenEvent var1) {
      ChestGUI var2 = this.createChestBase(var1);
      int var3 = var2.getHeight();

      for (ShopItem var5 : this.getShopItems(var1)) {
         var2.addItem(var1.build(var5), AddItemCondition.withinY(var3, 6));
      }

      var2.formatAnyRow(CenterFormat.CENTRALIZED_EVEN);
      return var2;
   }

   private GUI drawOldShop(OpenEvent var1) {
      VillagerGUI var2 = new VillagerGUI(var1.getSituationalGUITitle());

      for (ShopItem var4 : this.getShopItems(var1)) {
         if (!var4.getPrices().isEmpty()) {
            var2.addOffer(var1.buildOffer(var4));
         }
      }

      return var2;
   }

   private GUI drawHome(OpenEvent var1, boolean var2) {
      ChestGUI var3 = this.createChestBase(var1);
      if (this.shopVariant == RewinsideShopLayout.Variant.CUSTOMIZABLE) {
         XMaterial var4 = var2 ? XMaterial.SLIME_BALL : XMaterial.MAGMA_CREAM;
         Messages var5 = var2 ? Messages.Shop_D_Rewinside_ShopType_New : Messages.Shop_D_Rewinside_ShopType_Old;
         ItemStack var6 = ItemBuilder.of(var4)
            .name(Message.of(var5).done(var1.getPlayer()))
            .clearLore()
            .addLoreNLable(Message.of(Messages.Shop_D_Rewinside_ShopType_Switch).done(var1.getPlayer()))
            .build();
         var3.setHeight(var3.getHeight() + 1);
         var3.setItem(var6, 4, var3.getHeight() - 1, (var2x, var3x, var4x) -> {
            var1.getPlayerProperties().set("bedwars:shopdesign_rewinside_variant", var2 ? "old" : "new");
            var1.refresh();
         });
      }

      var3.formatAnyRow(CenterFormat.CENTRALIZED_EVEN);
      return var3;
   }

   private List<? extends ShopItem> getShopItems(OpenEvent var1) {
      for (ShopItem var3 : var1.getPageItems()) {
         ItemBuilder var4 = ItemBuilder.of(var3.getIcon()).clearLore().addEmptyLore();

         for (ShopPrice var6 : var3.getPrices()) {
            var4.addLore(" " + ChatColor.GRAY + var6.getAmount(var1.getPlayer()) + " " + var6.getDisplayName(var1.getPlayer()));
         }

         var3.setIcon(var4.build());
      }

      return var1.getPageItems();
   }

   enum Variant {
      CUSTOMIZABLE,
      OLD,
      NEW;
   }
}
