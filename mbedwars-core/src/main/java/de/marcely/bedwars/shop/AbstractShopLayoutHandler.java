package de.marcely.bedwars.shop;

import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutHandler;
import de.marcely.bedwars.tools.ItemBuilder;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.UnaryOperator;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.Console;

public abstract class AbstractShopLayoutHandler implements ShopLayoutHandler {
   protected ItemStack readItemStack(ConfigurationSection var1, String var2, ItemStack var3) {
      String var4 = var1.getString(var2);
      if (var4 == null) {
         return var3;
      } else {
         ItemStack var5 = ItemStackUtil.parseItemStack(var4);
         if (var5 == null) {
            Console.warnConfig("Failed to parse ItemStack \"" + var4 + "\"", "Shop Layout Properties");
            return var3;
         } else {
            return var5;
         }
      }
   }

   protected <T extends Enum<T>> T readEnum(ConfigurationSection var1, String var2, Class<T> var3, T var4) {
      String var5 = var1.getString(var2);
      if (var5 == null) {
         return (T)var4;
      }

      var5 = var5.toUpperCase(Locale.ENGLISH).replaceAll("[ -]", "_");

      try {
         return Enum.valueOf(var3, var5);
      } catch (IllegalArgumentException var7) {
         Console.warnConfig("Failed to parse Enum \"" + var5 + "\". Available options: " + Arrays.toString(var3.getEnumConstants()), "Shop Layout Properties");
         return (T)var4;
      }
   }

   protected void formatPageName(ItemBuilder var1, ShopPage var2, Player var3, UnaryOperator<String> var4) {
      String var5;
      if (var1.hasName()) {
         var5 = var1.name();
      } else {
         var5 = var2.getDisplayName(var3);
      }

      String var6 = var4.apply(var5);
      var1.name(var6);
   }
}
