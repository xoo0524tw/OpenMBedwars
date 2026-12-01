package de.marcely.bedwars.api.game.specialitem;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public interface SpecialItem {
   SpecialItemType getType();

   String getId();

   default String getName() {
      return this.getName(null);
   }

   String getName(@Nullable CommandSender var1);

   ItemStack getItemStack();

   ItemStack getOriginalItemStack();

   boolean isSpecialItem(ItemStack var1);

   Plugin getPlugin();

   SpecialItemUseHandler getHandler();

   void setHandler(SpecialItemUseHandler var1);

   default boolean isRegistered() {
      return GameAPI.get().getSpecialItems().contains(this);
   }
}
