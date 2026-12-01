package de.marcely.bedwars.api.game.upgrade.layout;

import org.bukkit.plugin.Plugin;

public interface UpgradeShopLayout {
   default UpgradeShopLayoutType getType() {
      return UpgradeShopLayoutType.PLUGIN;
   }

   String getName();

   boolean isBeta();

   Plugin getPlugin();

   UpgradeShopLayoutHandler getHandler();
}
