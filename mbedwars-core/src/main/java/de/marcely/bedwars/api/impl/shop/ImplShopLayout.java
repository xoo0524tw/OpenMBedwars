package de.marcely.bedwars.api.impl.shop;

import de.marcely.bedwars.api.game.shop.layout.ShopLayout;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutHandler;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutType;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;

public final class ImplShopLayout implements ShopLayout {
   private final String name;
   private final ShopLayoutType type;
   private final boolean Ga;
   private final ShopLayoutHandler Gb;

   public ImplShopLayout(String var1, ShopLayoutType var2, boolean var3, ShopLayoutHandler var4) {
      this.name = var1;
      this.type = var2;
      this.Ga = var3;
      this.Gb = var4;
   }

   public ShopLayoutType getType() {
      return this.type;
   }

   public String getName() {
      return this.name;
   }

   public boolean isBeta() {
      return this.Ga;
   }

   public Plugin getPlugin() {
      return MBedwars.instance;
   }

   public ShopLayoutHandler getHandler() {
      return this.Gb;
   }
}
