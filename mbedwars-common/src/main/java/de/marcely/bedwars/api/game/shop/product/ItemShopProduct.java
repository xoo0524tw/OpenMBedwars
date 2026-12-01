package de.marcely.bedwars.api.game.shop.product;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface ItemShopProduct extends ShopProduct {
   @Deprecated
   ItemStack[] getItemStacks();

   ItemStack[] getItemStacks(@Nullable Player var1);

   @Deprecated
   void setItemStack(ItemStack var1);

   ItemStack[] getGivingItems(Player var1, @Nullable Team var2, @Nullable Arena var3, int var4);
}
