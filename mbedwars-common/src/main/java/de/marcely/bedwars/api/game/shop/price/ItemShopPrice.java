package de.marcely.bedwars.api.game.shop.price;

import org.bukkit.inventory.ItemStack;

public interface ItemShopPrice extends ShopPrice {
   ItemStack[] getItemStacks();

   @Deprecated
   void setItemStack(ItemStack var1);
}
