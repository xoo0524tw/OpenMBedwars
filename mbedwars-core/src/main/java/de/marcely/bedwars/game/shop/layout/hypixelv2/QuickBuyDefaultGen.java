package de.marcely.bedwars.game.shop.layout.hypixelv2;

import de.marcely.bedwars.api.impl.shop.ImplBuyGroup;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopPage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Optional;
import lombok.Generated;

final class QuickBuyDefaultGen {
   final HypixelV2ShopLayout layout;
   ShopItem[] cachedDefaultItems = null;
   ShopPage cachedDefaultItemsValid = null;

   private boolean isCacheValid() {
      return this.cachedDefaultItemsValid != null && this.cachedDefaultItemsValid.exists();
   }

   private void setCache(ShopItem[] var1) {
      this.cachedDefaultItemsValid = Arrays.stream(var1)
         .filter(var0 -> var0 != null)
         .map(ShopItem::getPage)
         .<ShopPage>map(ShopPage::getOriginal)
         .findAny()
         .orElse(null);
      if (this.cachedDefaultItemsValid != null) {
         this.cachedDefaultItems = var1;
      } else {
         this.cachedDefaultItems = null;
      }
   }

   private ShopItem[] getUncloned(int var1) {
      if (this.isCacheValid()) {
         return this.cachedDefaultItems;
      }

      ShopItem[] var2;
      if (this.layout.quickBuyGenerateAutomatic) {
         var2 = this.generateFromAutoCloned(var1, Registry.SHOP_PAGE.getValues());
      } else {
         var2 = this.generateFromConfigUncloned(var1);
      }

      this.setCache(var2);
      return var2;
   }

   private ShopItem[] getCloned(int var1, Collection<? extends ShopPage> var2) {
      if (this.layout.quickBuyGenerateAutomatic) {
         return this.generateFromAutoCloned(var1, var2);
      }

      HashMap var3 = new HashMap();

      for (ShopPage var5 : var2) {
         var3.put(var5.getOriginal(), var5);
      }

      ShopItem[] var10 = this.getUncloned(var1);
      ShopItem[] var11 = new ShopItem[var1];

      for (int var6 = 0; var6 < var10.length; var6++) {
         ShopItem var7 = var10[var6];
         if (var7 != null) {
            ShopPage var8 = (ShopPage)var3.get(var7.getPage());
            if (var8 != null) {
               ShopItem var9 = var8.getItems().stream().filter(var1x -> var1x.getOriginal() == var7).findAny().orElse(null);
               var11[var6] = var9;
            }
         }
      }

      return var11;
   }

   QuickBuySettings contructUncloned(int var1) {
      return QuickBuySettings.fromDefault(this.getUncloned(var1), true);
   }

   QuickBuySettings constructCloned(int var1, Collection<? extends ShopPage> var2) {
      return QuickBuySettings.fromDefault(this.getCloned(var1, var2), false);
   }

   private ShopItem[] generateFromAutoCloned(int var1, Collection<? extends ShopPage> var2) {
      ShopItem[] var3 = new ShopItem[var1];
      byte var4 = 7;
      int var5 = Math.max(var1 / 7 - 1, 0);
      ArrayList var6 = new ArrayList();
      int var7 = 0;

      for (ShopPage var9 : var2) {
         if (var7 == 7) {
            break;
         }

         int var10 = 0;
         Iterator var11 = var9.getItems().iterator();

         while (true) {
            if (var11.hasNext()) {
               ShopItem var12 = (ShopItem)var11.next();
               if (var10 != var5) {
                  if (var12.hasBuyGroup()) {
                     ImplBuyGroup var13 = ((ImplBuyGroup)var12.getBuyGroup()).getOriginalImpl();
                     if (var13.isStacked()) {
                        if (var6.contains(var13)) {
                           continue;
                        }

                        var6.add(var13);
                     }
                  }

                  var3[var7 + var10 * 7] = var12;
                  var10++;
                  continue;
               }
            }

            var7++;
            break;
         }
      }

      return var3;
   }

   private ShopItem[] generateFromConfigUncloned(int var1) {
      ShopItem[] var2 = new ShopItem[var1];
      int var3 = Math.min(var1, this.layout.quickBuyDefaultItems.size());

      for (int var4 = 0; var4 < var3; var4++) {
         String var5 = (String)this.layout.quickBuyDefaultItems.get(var4);
         if (var5 != null && !var5.isEmpty()) {
            Optional var6 = Registry.SHOP_ITEM.get(var5);
            if (var6.isPresent()) {
               var2[var4] = (ShopItem)var6.get();
            }
         }
      }

      return var2;
   }

   @Generated
   public QuickBuyDefaultGen(HypixelV2ShopLayout var1) {
      this.layout = var1;
   }
}
