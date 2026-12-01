package de.marcely.bedwars.api.game.shop;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.DynamicItemStack;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface ShopPage extends Cloneable {
   String getName();

   default String getDisplayName() {
      return this.getDisplayName(null);
   }

   String getDisplayName(@Nullable CommandSender var1);

   ItemStack getIcon();

   DynamicItemStack getDynamicIcon();

   void setIcon(ItemStack var1);

   void setDynamicIcon(DynamicItemStack var1);

   List<? extends ShopItem> getItems();

   List<? extends ShopItem> getVisiblePageItems(@Nullable Arena var1, @Nullable Player var2);

   boolean removeItem(ShopItem var1);

   int removeConnectedItems(ShopItem var1);

   boolean addItem(ShopItem var1);

   ShopItem addItem(String var1, ItemStack var2);

   @Nullable
   ArenaConditionGroup getRestriction();

   void setRestriction(@Nullable ArenaConditionGroup var1);

   @Nullable
   Integer getForceSlot();

   void setForceSlot(@Nullable Integer var1);

   boolean isClone();

   ShopPage getOriginal();

   ShopPage clone();

   boolean exists();
}
