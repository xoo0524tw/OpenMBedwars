package de.marcely.bedwars.tools;

import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface DynamicItemStack extends Cloneable {
   String getInput();

   ItemStack get();

   ItemStack getClone();

   ItemStack get(Player var1);

   ItemStack getClone(Player var1);

   DynamicItemStack clone();

   boolean isDynamic();

   @Nullable
   static DynamicItemStack from(String var0) {
      Validate.notNull(var0, "string");
      return BedwarsAPILayer.INSTANCE.dynamicItemStack(var0);
   }

   static DynamicItemStack from(ItemStack var0) {
      Validate.notNull(var0, "is");
      return BedwarsAPILayer.INSTANCE.dynamicItemStack(var0);
   }
}
