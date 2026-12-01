package de.marcely.bedwars.api.game.shop.product;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum ShopProductType {
   ITEM,
   SPECIAL_ITEM,
   SPAWNER_ITEM,
   COMMAND;

   private static final ShopProductType[] VALUES = values();
   private final String id = this.name().toLowerCase().replace('_', '-');

   public String getId() {
      return this.id;
   }

   @Nullable
   public static ShopProductType getById(String var0) {
      for (ShopProductType var4 : VALUES) {
         if (var4.getId().equalsIgnoreCase(var0)) {
            return var4;
         }
      }

      return null;
   }
}
