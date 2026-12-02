package de.marcely.bedwars.tools;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.List;
import java.util.function.UnaryOperator;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public interface ItemBuilder {
   ItemBuilder name(String var1);

   ItemBuilder emptyName();

   String name();

   boolean hasName();

   ItemBuilder amount(int var1);

   int amount();

   ItemBuilder lore(String... var1);

   ItemBuilder lore(List<String> var1);

   ItemBuilder addLore(String var1);

   ItemBuilder addLoreNLable(String var1);

   ItemBuilder addLore(String... var1);

   ItemBuilder addLore(List<String> var1);

   ItemBuilder addLoreNLable(List<String> var1);

   ItemBuilder addEmptyLore();

   ItemBuilder replaceLore(int var1, String var2);

   ItemBuilder computeLoreComponents(UnaryOperator<String> var1);

   ItemBuilder clearLore();

   boolean hasLore();

   int loreLines();

   ItemBuilder friendlyDescription(String var1, ChatColor var2);

   ItemBuilder addEnchant(Enchantment var1, int var2, boolean var3);

   int enchantLevel(Enchantment var1);

   ItemBuilder dye(DyeColor var1);

   ItemBuilder dye(Team var1);

   ItemBuilder hideAttributes();

   ItemBuilder glowing();

   ItemBuilder unbreakable();

   ItemBuilder maxStackLimit();

   ItemBuilder cloned();

   ItemStack build();

   @Nullable
   ItemMeta getInternalMeta();

   boolean isMetaless();

   static ItemBuilder of(ItemStack var0) {
      Validate.notNull(var0, "item");
      return BedwarsAPILayer.INSTANCE.newItemBuilder(var0);
   }

   static ItemBuilder of(Material var0) {
      return of(var0, 1);
   }

   static ItemBuilder of(Material var0, int var1) {
      Validate.notNull(var0, "mat");
      return BedwarsAPILayer.INSTANCE.newItemBuilder(new ItemStack(var0, var1));
   }

   static ItemBuilder of(XMaterial var0) {
      Validate.notNull(var0, "mat");
      ItemStack var1 = var0.parseItem();
      if (var1 == null) {
         throw new IllegalArgumentException("XMaterial is not supported on this server: " + var0);
      } else {
         return BedwarsAPILayer.INSTANCE.newItemBuilder(var1);
      }
   }

   static ItemBuilder of(XMaterial var0, int var1) {
      Validate.notNull(var0, "mat");
      return of(var0).amount(var1);
   }
}
