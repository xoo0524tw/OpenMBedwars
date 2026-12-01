package de.marcely.bedwars.api.game.upgrade.layout;

import de.marcely.bedwars.api.unsafe.UpgradeShopLayoutTypeWrapper;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum UpgradeShopLayoutType {
   NORMAL,
   NORMALV2,
   HYPIXEL,
   HYPIXELV2,
   PLUGIN;

   public final UpgradeShopLayoutTypeWrapper wrapper = null;

   @Nullable
   public UpgradeShopLayout getLayout() {
      return this.wrapper.getLayout();
   }
}
