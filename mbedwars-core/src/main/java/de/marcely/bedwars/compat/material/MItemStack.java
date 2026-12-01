package de.marcely.bedwars.compat.material;

import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionType;

public final class MItemStack extends ItemStack {
   public static ItemStack create(MMaterial var0) {
      return var0.wrapper.createItemStack();
   }

   public static ItemStack create(MMaterial var0, int var1) {
      ItemStack var2 = var0.wrapper.createItemStack();
      var2.setAmount(var1);
      return var2;
   }

   public static ItemStack create(XMaterial var0, int var1) {
      ItemStack var2 = var0.parseItem();
      var2.setAmount(var1);
      return var2;
   }

   public static ItemStack createPotion(XMaterial var0, int var1, PotionType var2, int var3, int var4) {
      ItemStack var5 = create(var0, var1);
      return ItemStackUtil.applyPotionEffect(var5, var2, var3, var4);
   }
}
