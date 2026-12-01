package de.marcely.bedwars.api.game.shop.price;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum ShopPriceType {
   ITEM,
   SPAWNER_ITEM;

   private static final ShopPriceType[] VALUES = values();
   private final String id = this.name().toLowerCase().replace('_', '-');

   public String getId() {
      return this.id;
   }

   @Nullable
   public static ShopPriceType getById(String var0) {
      for (ShopPriceType var4 : VALUES) {
         if (var4.getId().equalsIgnoreCase(var0)) {
            return var4;
         }
      }

      return null;
   }
}
