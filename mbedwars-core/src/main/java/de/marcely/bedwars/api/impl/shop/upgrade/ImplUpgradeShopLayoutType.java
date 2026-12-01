package de.marcely.bedwars.api.impl.shop.upgrade;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayout;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayoutType;
import de.marcely.bedwars.api.unsafe.UpgradeShopLayoutTypeWrapper;
import java.lang.reflect.Field;
import de.marcely.bedwars.shop.upgrade.layout.HypixelUpgradeShopLayout;
import de.marcely.bedwars.shop.upgrade.layout.HypixelV2UpgradeShopLayout;
import de.marcely.bedwars.shop.upgrade.layout.NormalUpgradeShopLayout;
import de.marcely.bedwars.shop.upgrade.layout.NormalV2UpgradeShopLayout;

public final class ImplUpgradeShopLayoutType implements UpgradeShopLayoutTypeWrapper {
   private final UpgradeShopLayout layout;

   private ImplUpgradeShopLayoutType(UpgradeShopLayout var1) {
      this.layout = var1;
   }

   public UpgradeShopLayout getLayout() {
      return this.layout;
   }

   public static void initDefaults() {
      registerLayout("NORMAL", new ImplUpgradeShopLayout("Normal", UpgradeShopLayoutType.NORMAL, false, new NormalUpgradeShopLayout()));
      registerLayout("NORMALV2", new ImplUpgradeShopLayout("NormalV2", UpgradeShopLayoutType.NORMALV2, false, new NormalV2UpgradeShopLayout()));
      registerLayout("HYPIXEL", new ImplUpgradeShopLayout("Hypixel", UpgradeShopLayoutType.HYPIXEL, false, new HypixelUpgradeShopLayout()));
      registerLayout("HYPIXELV2", new ImplUpgradeShopLayout("HypixelV2", UpgradeShopLayoutType.HYPIXELV2, false, new HypixelV2UpgradeShopLayout()));
   }

   private static void registerLayout(String var0, UpgradeShopLayout var1) {
      GameAPI.get().registerUpgradeShopLayout(var1);

      try {
         Field var2 = UpgradeShopLayoutType.class.getDeclaredField("wrapper");
         var2.setAccessible(true);
         var2.set(UpgradeShopLayoutType.valueOf(var0), new ImplUpgradeShopLayoutType(var1));
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }
}
