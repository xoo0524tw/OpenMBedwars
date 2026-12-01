package de.marcely.bedwars.shop;

import de.marcely.bedwars.api.game.shop.price.ItemShopPrice;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;
import de.marcely.bedwars.compat.BukkitUtil;

public abstract class AbstractItemShopPrice extends AbstractShopPrice implements ItemShopPrice {
   public AbstractItemShopPrice(ImplShopItem var1) {
      super(var1);
   }

   public void setItemStack(ItemStack var1) {
      throw new UnsupportedOperationException("You may not change the ItemStack of a " + this.getType().name());
   }

   public int getHoldingAmount(Player var1, @Nullable ItemStack[] var2) {
      ItemStack[] var3 = var2 == null ? BukkitUtil.getAllPlayerItems(var1) : var2;
      int var4 = this.getAmount(var1);
      int var5 = Integer.MAX_VALUE;

      for (ItemStack var9 : this.getItemStacks()) {
         int var10 = BukkitUtil.countItems(var3, var9);
         int var11 = var10 / var4;
         if (var11 == 0) {
            return 0;
         }

         var5 = Math.min(var5, var11);
      }

      return var5 != Integer.MAX_VALUE ? var5 : 0;
   }

   public int getMissingAmount(Player var1, @Nullable ItemStack[] var2) {
      ItemStack[] var3 = var2 == null ? BukkitUtil.getAllPlayerItems(var1) : var2;
      int var4 = this.getAmount(var1);
      int var5 = 0;

      for (ItemStack var9 : this.getItemStacks()) {
         int var10 = BukkitUtil.countItems(var3, var9);
         int var11 = Math.max(0, var4 - var10);
         var5 = Math.max(var5, var11);
      }

      return var5;
   }

   public boolean take(Player var1, int var2, @Nullable ItemStack[] var3) {
      if (var3 == null) {
         for (ItemStack var7 : this.getItemStacks()) {
            if (BukkitUtil.takeItems(var1, var7, var2 * this.getAmount(var1)) != 0) {
               return false;
            }
         }
      } else {
         for (ItemStack var11 : this.getItemStacks()) {
            if (BukkitUtil.takeItems(var3, var11, var2 * this.getAmount(var1)) != 0) {
               return false;
            }
         }
      }

      return true;
   }
}
