package de.marcely.bedwars.compat.material;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.nbt.value.StringValue;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.compat.Version;

public enum CustomItemStack {
   TEAM_BED,
   SPECIAL_ITEM;

   private final String id = this.name().toLowerCase().replace('_', '-');

   public void applyToItem(ItemStack var1) {
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         Version.getHandler().setCustomTag(var2, "custom-type", new StringValue(this.getId()));
         var1.setItemMeta(var2);
      }
   }

   public void applyToMeta(ItemMeta var1) {
      Version.getHandler().setCustomTag(var1, "custom-type", new StringValue(this.getId()));
   }

   @Nullable
   public static CustomItemStack byId(String var0) {
      for (CustomItemStack var4 : values()) {
         if (var4.getId().equals(var0)) {
            return var4;
         }
      }

      return null;
   }

   @Nullable
   public static CustomItemStack fromItemStack(ItemStack var0) {
      if (var0 == null) {
         return null;
      }

      ItemMeta var1 = var0.getItemMeta();
      return var1 == null ? null : fromItemMeta(var1);
   }

   @Nullable
   public static CustomItemStack fromItemMeta(ItemMeta var0) {
      if (var0 == null) {
         return null;
      }

      ValueBase var1 = Version.getHandler().getCustomTag(var0, "custom-type");
      return var1 == null ? null : byId(var1.asString());
   }

   @Generated
   public String getId() {
      return this.id;
   }
}
