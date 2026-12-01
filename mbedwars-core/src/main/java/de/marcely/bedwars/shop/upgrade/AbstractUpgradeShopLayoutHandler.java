package de.marcely.bedwars.shop.upgrade;

import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayoutHandler;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.Console;

public abstract class AbstractUpgradeShopLayoutHandler implements UpgradeShopLayoutHandler {
   public static ItemStack readItemStack(ConfigurationSection var0, String var1, ItemStack var2) {
      String var3 = var0.getString(var1);
      if (var3 == null) {
         return var2;
      } else {
         ItemStack var4 = ItemStackUtil.parseItemStack(var3);
         if (var4 == null) {
            Console.warnConfig("Failed to parse ItemStack \"" + var3 + "\"", "Shop Layout Properties");
            return var2;
         } else {
            return var4;
         }
      }
   }
}
