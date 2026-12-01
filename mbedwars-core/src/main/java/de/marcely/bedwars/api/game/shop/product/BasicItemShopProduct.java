package de.marcely.bedwars.api.game.shop.product;

import de.marcely.bedwars.tools.DynamicItemStack;
import org.bukkit.inventory.ItemStack;

public interface BasicItemShopProduct extends ItemShopProduct {
   void setItemStack(ItemStack var1);

   DynamicItemStack getDynamicItemStack();

   void setDynamicItemStack(DynamicItemStack var1);
}
