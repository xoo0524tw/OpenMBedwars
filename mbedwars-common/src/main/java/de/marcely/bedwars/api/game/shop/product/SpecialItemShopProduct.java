package de.marcely.bedwars.api.game.shop.product;

import de.marcely.bedwars.api.game.specialitem.SpecialItem;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public interface SpecialItemShopProduct extends ItemShopProduct {
   @Nullable
   SpecialItem getSpecialItem();

   String getSpecialItemId();

   void setSpecialItem(SpecialItem var1);

   void setSpecialItemId(String var1);
}
