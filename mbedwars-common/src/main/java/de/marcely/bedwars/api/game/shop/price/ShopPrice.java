package de.marcely.bedwars.api.game.shop.price;

import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface ShopPrice {
   ShopItem getItem();

   ShopPriceType getType();

   String getDisplayName(@Nullable CommandSender var1);

   default String getDisplayName() {
      return this.getDisplayName(null);
   }

   String getDisplayName(@Nullable CommandSender var1, int var2);

   default String getDisplayName(int var1) {
      return this.getDisplayName(null, var1);
   }

   ItemStack getDisplayItem(Player var1);

   int getAmount(Player var1);

   int getGeneralAmount();

   boolean setGeneralAmount(int var1);

   int getHoldingAmount(Player var1, @Nullable ItemStack[] var2);

   default int getHoldingAmount(Player var1) {
      return this.getHoldingAmount(var1, null);
   }

   int getMissingAmount(Player var1, @Nullable ItemStack[] var2);

   default int getMissingAmount(Player var1) {
      return this.getMissingAmount(var1, null);
   }

   boolean take(Player var1, int var2, @Nullable ItemStack[] var3);

   default boolean take(Player var1, int var2) {
      return this.take(var1, var2, null);
   }
}
