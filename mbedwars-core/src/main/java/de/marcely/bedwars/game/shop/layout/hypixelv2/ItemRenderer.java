package de.marcely.bedwars.game.shop.layout.hypixelv2;

import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.api.game.shop.BuyGroup;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.api.game.shop.price.ShopPrice;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.LazyReference;
import de.marcely.bedwars.tools.gui.ClickListener;
import de.marcely.bedwars.tools.gui.ClickListener.Proxy;
import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.ClickListener.Silent;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;
import lombok.Generated;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

final class ItemRenderer {
   final HypixelV2ShopLayout layout;

   @Nullable
   ItemStack getBase(ShopItem var1, DrawSession var2, boolean var3, boolean var4) {
      if (var1.getPrices().size() >= 2) {
         Console.warnConfig("The HyPixelV2 shop layout only displays 1 price per item!", "Shop");
      } else if (var1.getPrices().isEmpty()) {
         return null;
      }

      Player var5 = var2.player;
      ShopPrice var6 = (ShopPrice)var1.getPrices().get(0);
      int var7 = var6.getAmount(var5);
      int var8 = var1.calcPurchasableQuantity(var5);
      ItemBuilder var9 = ItemBuilder.of(var1.getIcon()).clearLore().hideAttributes();
      String var10 = var1.getDisplayName(var5);
      if (!var10.isEmpty()) {
         var9.name((var8 > 0 ? ChatColor.GREEN : ChatColor.RED) + var10);
      }

      var10 = var6.getDisplayName(var5, var7);
      ChatColor var11 = !var10.isEmpty() && var10.charAt(0) == 167 ? ChatColor.getByChar(var10.charAt(1)) : ChatColor.WHITE;
      String var12 = var1.getDescription(var5);
      var9.addLoreNLable(Message.of(Messages.Shop_D_HyPixel_Cost).withPlaceholder("amount", var7).withPlaceholder("type", var6.getDisplayName(var5, var7)).withPlaceholder("color", var11).done(var5));
      if (var12 != null) {
         var12 = var12.replace("\\n", "\n");
         var9.addEmptyLore();
         var9.addLoreNLable(StringUtil.wrapLines(StringUtil.split(var12, '\n'), ChatColor.GRAY, 28, 50));
      }

      if (var3) {
         var9.addEmptyLore();
         if (this.layout.isQuickbuyEnabled) {
            var9.addLoreNLable(Message.of(var4 ? Messages.Shop_D_HyPixelV2_QuickBuy_Remove_Item : Messages.Shop_D_HyPixelV2_QuickBuy_Add_Item).done(var5));
         }

         var9.addLoreNLable(
            Message.of(this.getPurchaseStateLore(var1, var2, var8))
               .withPlaceholder("amount", var7)
               .withPlaceholder("type", ChatColor.stripColor(var6.getDisplayName(var5, var7)))
               .withPlaceholder("color", "")
               .done(var5)
         );
      }

      return var9.build();
   }

   private Messages getPurchaseStateLore(ShopItem var1, DrawSession var2, int var3) {
      if (var1.hasBuyGroup()) {
         BuyGroup var4 = var1.getBuyGroup();
         BuyGroup var5 = var4.getOriginal();
         int var6 = var2.buyGroupState.getOrDefault(var5, var5.getLowestLevel() - 1);
         if (var4.isStacked() && var6 >= var4.getHighestLevel()) {
            return Messages.Shop_D_HyPixel_Maxed;
         }

         if (var6 >= var1.getBuyGroupLevel()) {
            return Messages.Shop_D_HyPixel_Unlocked;
         }
      }

      return var3 > 0 ? Messages.Shop_D_HyPixel_ClickToPurchase : Messages.Shop_D_HyPixel_TooExpensive;
   }

   @Nullable
   GUIItem getFinal(ShopItem var1, DrawSession var2) {
      return this.getFinal(var1, var2, true, null, null, -1, -1, -1);
   }

   @Nullable
   GUIItem getFinal(
      final ShopItem var1,
      final DrawSession var2,
      boolean var3,
      @Nullable final QuickBuySettings var4,
      @Nullable final Supplier<ItemStack> var5,
      final int var6,
      final int var7,
      final int var8
   ) {
      ItemStack var9 = this.getBase(var1, var2, true, var6 >= 0);
      final OpenEvent var10 = var2.event;
      if (var9 == null) {
         return null;
      }

      if (!this.layout.isQuickbuyEnabled) {
         var1.setIcon(var9);
         return var10.build(var1);
      }

      ClickListener var11 = var10.build(var1).getListener();
      ClickListener.Proxy var12 = new ClickListener.Proxy(var11) {
         @Override
         public void onClick(Player var1x, boolean var2x, boolean var3x) {
            if (var3x) {
               Service.asyncSpontaneousProcessor
                  .execute(
                     () -> {
                        ChestGUI var11x = var2.event.getPostGUI();
                        var10.getPlayerProperties()
                           .set("bedwars:shopdesign_hypixelv2_quickbuy_moddate", DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(OffsetDateTime.now()));
                        if (var6 >= 0 && var4 != null) {
                           var4.set(var6, null);
                           QuickBuyStorage.save(var10, var4);
                           var11x.setItem(new GUIItem((ItemStack)var5.get(), Silent.INSTANCE), var7, var8);
                        } else {
                           Service.synchronizer.runOnMainThread(() -> var10.build(var1.getPage(), var1).getListener().onClick(var1x, var2x, true));
                        }
                     }
                  );
            } else {
               super.onClick(var1x, var2x, var3x);
            }
         }
      };
      GUIItem var13 = new GUIItem(var9, var12);
      if (var3) {
         var13.setAttachement(var1);
      }

      return var13;
   }

   Supplier<ItemStack> getEmpty(Player var1, boolean var2) {
      return LazyReference.of(
         () -> {
            Messages var3 = var2 ? Messages.Shop_D_HyPixelV2_QuickBuy_Menu_Set : Messages.Shop_D_HyPixelV2_QuickBuy_EmptySlot_Description;
            return ItemBuilder.of(this.layout.quickBuyEmptyIcon)
               .cloned()
               .name(Message.of(Messages.Shop_D_HyPixelV2_QuickBuy_EmptySlot_Name).done(var1))
               .addLoreNLable(Message.of(var3).done(var1))
               .build();
         }
      );
   }

   @Generated
   public ItemRenderer(HypixelV2ShopLayout var1) {
      this.layout = var1;
   }
}
