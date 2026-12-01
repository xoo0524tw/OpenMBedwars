package de.marcely.bedwars.api.game.upgrade;

import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.function.Predicate;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

public final class TeamEnchantment {
   private final TeamEnchantment.Target target;
   private final Predicate<ItemStack> targetPredicate;
   private final String targetId;
   private final Enchantment enchantment;
   private final int level;

   public TeamEnchantment(TeamEnchantment.Target var1, Enchantment var2, int var3) {
      Validate.notNull(var1, "target");
      Validate.notNull(var2, "ench");
      Validate.isTrue(var1 != TeamEnchantment.Target.CUSTOM, "target cannot be CUSTOM");
      this.target = var1;
      this.targetPredicate = var2x -> BedwarsAPILayer.INSTANCE.isApplicable(var1, var2x, var2);
      this.targetId = var1.name();
      this.enchantment = var2;
      this.level = var3;
   }

   public TeamEnchantment(Predicate<ItemStack> var1, String var2, Enchantment var3, int var4) {
      Validate.notNull(var1, "targetPredicate");
      Validate.notNull(var2, "targetId");
      Validate.notNull(var3, "ench");
      this.target = TeamEnchantment.Target.CUSTOM;
      this.targetPredicate = var1;
      this.targetId = var2;
      this.enchantment = var3;
      this.level = var4;
   }

   public TeamEnchantment.Target getTarget() {
      return this.target;
   }

   public boolean isApplicable(ItemStack var1) {
      Validate.notNull(var1, "is");
      return this.targetPredicate.test(var1);
   }

   public String getTargetId() {
      return this.targetId;
   }

   public Enchantment getEnchantment() {
      return this.enchantment;
   }

   public int getLevel() {
      return this.level;
   }

   public enum Target {
      PICKAXE,
      AXE,
      SWORD,
      ARMOR,
      MACE,
      CUSTOM;

      @Nullable
      public static TeamEnchantment.Target byName(String var0) {
         for (TeamEnchantment.Target var4 : values()) {
            if (var0.equalsIgnoreCase(var4.name())) {
               return var4;
            }
         }

         return null;
      }

      @Deprecated
      @Nullable
      public static TeamEnchantment.Target byMaterial(Material var0) {
         ItemStack var1 = new ItemStack(var0);

         for (TeamEnchantment.Target var5 : values()) {
            if (BedwarsAPILayer.INSTANCE.isApplicable(var5, var1, null)) {
               return var5;
            }
         }

         return null;
      }
   }
}
