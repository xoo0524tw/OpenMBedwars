package de.marcely.bedwars.api.impl.shop;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.game.shop.layout.ShopLayout;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutType;
import de.marcely.bedwars.api.unsafe.ShopLayoutTypeWrapper;
import de.marcely.bedwars.game.shop.layout.BergwerkLabsShopLayout;
import de.marcely.bedwars.game.shop.layout.GommeHDShopLayout;
import de.marcely.bedwars.game.shop.layout.HiveMCShopLayout;
import de.marcely.bedwars.game.shop.layout.HypixelShopLayout;
import de.marcely.bedwars.game.shop.layout.MinesuchtShopLayout;
import de.marcely.bedwars.game.shop.layout.NormalShopLayout;
import de.marcely.bedwars.game.shop.layout.RewinsideShopLayout;
import de.marcely.bedwars.game.shop.layout.hypixelv2.HypixelV2ShopLayout;
import java.lang.reflect.Field;

public final class ImplShopLayoutType implements ShopLayoutTypeWrapper {
   private final ShopLayout Gc;

   private ImplShopLayoutType(ShopLayout var1) {
      this.Gc = var1;
   }

   public ShopLayout getLayout() {
      return this.Gc;
   }

   public static void initDefaults() {
      registerLayout("NORMAL", new ImplShopLayout("Normal", ShopLayoutType.NORMAL, false, new NormalShopLayout()));
      registerLayout("HYPIXEL", new ImplShopLayout("Hypixel", ShopLayoutType.HYPIXEL, false, new HypixelShopLayout()));
      registerLayout("HIVEMC", new ImplShopLayout("HiveMC", ShopLayoutType.HIVEMC, false, new HiveMCShopLayout()));
      registerLayout("GOMMEHD", new ImplShopLayout("GommeHD", ShopLayoutType.GOMMEHD, false, new GommeHDShopLayout()));
      registerLayout("REWINSIDE", new ImplShopLayout("Rewinside", ShopLayoutType.REWINSIDE, false, new RewinsideShopLayout()));
      registerLayout("MINESUCHT", new ImplShopLayout("Minesucht", ShopLayoutType.MINESUCHT, false, new MinesuchtShopLayout()));
      registerLayout("BERGWERKLABS", new ImplShopLayout("BergwerkLabs", ShopLayoutType.BERGWERKLABS, false, new BergwerkLabsShopLayout()));
      registerLayout("HYPIXEL_V2", new ImplShopLayout("HypixelV2", ShopLayoutType.HYPIXEL_V2, false, new HypixelV2ShopLayout()));
   }

   private static void registerLayout(String var0, ShopLayout var1) {
      GameAPI.get().registerShopLayout(var1);

      try {
         Field var2 = ShopLayoutType.class.getDeclaredField("wrapper");
         var2.setAccessible(true);
         var2.set(ShopLayoutType.valueOf(var0), new ImplShopLayoutType(var1));
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }
}
