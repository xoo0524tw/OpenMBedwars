package de.marcely.bedwars.api.game.shop.layout;

import de.marcely.bedwars.api.unsafe.ShopLayoutTypeWrapper;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum ShopLayoutType {
   NORMAL,
   HYPIXEL,
   HIVEMC,
   GOMMEHD,
   REWINSIDE,
   MINESUCHT,
   BERGWERKLABS,
   HYPIXEL_V2,
   PLUGIN;

   public final ShopLayoutTypeWrapper wrapper = null;

   @Nullable
   public ShopLayout getLayout() {
      return this.wrapper.getLayout();
   }
}
