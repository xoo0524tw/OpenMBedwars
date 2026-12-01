package de.marcely.bedwars.api.game.shop.layout;

import org.bukkit.plugin.Plugin;

public interface ShopLayout {
   default ShopLayoutType getType() {
      return ShopLayoutType.PLUGIN;
   }

   String getName();

   boolean isBeta();

   Plugin getPlugin();

   ShopLayoutHandler getHandler();
}
