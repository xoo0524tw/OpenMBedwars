package de.marcely.bedwars.api.game.shop.product;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.UUID;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface ShopProduct {
   ShopItem getItem();

   ShopProductType getType();

   UUID getId();

   int getAmount();

   boolean setAmount(int var1);

   String getDisplayName(@Nullable CommandSender var1);

   default String getDisplayName() {
      return this.getDisplayName(null);
   }

   boolean isAutoWear();

   void setAutoWear(boolean var1);

   boolean isUnbreakable();

   void setUnbreakable(boolean var1);

   void give(Player var1, @Nullable Team var2, @Nullable Arena var3, int var4);

   void give(Player var1, @Nullable Team var2, @Nullable Arena var3, int var4, @Nullable Integer var5);

   ItemStack[] getGivingItems(Player var1, @Nullable Team var2, @Nullable Arena var3, int var4);
}
