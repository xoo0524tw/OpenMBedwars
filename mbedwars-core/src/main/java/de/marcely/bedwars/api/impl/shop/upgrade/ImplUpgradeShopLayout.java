package de.marcely.bedwars.api.impl.shop.upgrade;

import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayout;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayoutHandler;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayoutType;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;

public final class ImplUpgradeShopLayout implements UpgradeShopLayout {
   private final String name;
   private final UpgradeShopLayoutType type;
   private final boolean beta;
   private final UpgradeShopLayoutHandler handler;

   public ImplUpgradeShopLayout(String var1, UpgradeShopLayoutType var2, boolean var3, UpgradeShopLayoutHandler var4) {
      this.name = var1;
      this.type = var2;
      this.beta = var3;
      this.handler = var4;
   }

   public UpgradeShopLayoutType getType() {
      return this.type;
   }

   public String getName() {
      return this.name;
   }

   public boolean isBeta() {
      return this.beta;
   }

   public Plugin getPlugin() {
      return MBedwars.instance;
   }

   public UpgradeShopLayoutHandler getHandler() {
      return this.handler;
   }
}
