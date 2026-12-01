package de.marcely.bedwars.compat.material;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.Version;

public abstract class MaterialDye {
   public abstract MaterialDyeGroup getGroup();

   @Nullable
   public abstract DyeColor getColor();

   public abstract MaterialDye byData(int var1);

   @Nullable
   public static MaterialDye fromMaterial(Material var0) {
      return (MaterialDye)MaterialDyeGroup.BY_MATERIAL.get(var0);
   }

   @Nullable
   public static MaterialDye fromBlock(Block var0) {
      MaterialDye var1 = fromMaterial(var0.getType());
      if (var1 == null) {
         return null;
      } else {
         return Version.getInfo().isAtMost(Version.R1_12) ? var1.byData(var0.getData()) : var1;
      }
   }

   @Nullable
   public static MaterialDye fromItem(ItemStack var0) {
      MaterialDye var1 = fromMaterial(var0.getType());
      if (var1 == null) {
         return null;
      } else {
         return Version.getInfo().isAtMost(Version.R1_12) ? var1.byData(var0.getDurability()) : var1;
      }
   }

   public static boolean isDyeable(Material var0) {
      return MaterialDyeGroup.BY_MATERIAL.containsKey(var0);
   }

   public static boolean isDyeable(Block var0) {
      return isDyeable(var0.getType());
   }

   public static boolean isDyeable(ItemStack var0) {
      return isDyeable(var0.getType());
   }

   public static final class SingleDye extends MaterialDye {
      private final MaterialDyeGroup group;
      private final DyeColor color;

      @Override
      public MaterialDye byData(int var1) {
         return this;
      }

      @Generated
      public SingleDye(MaterialDyeGroup var1, DyeColor var2) {
         this.group = var1;
         this.color = var2;
      }

      @Generated
      @Override
      public MaterialDyeGroup getGroup() {
         return this.group;
      }

      @Generated
      @Override
      public DyeColor getColor() {
         return this.color;
      }
   }

   public static final class LegacyDataDye extends MaterialDye {
      private final MaterialDyeGroup group;
      private final MaterialDye[] dyes;

      public LegacyDataDye(MaterialDyeGroup var1, MaterialDye[] var2) {
         Validate.isTrue(var2.length == 16, "dyes#length must be 16 for LegacyDataDye " + var1.getMaterials().iterator().next());
         this.group = var1;
         this.dyes = var2;
      }

      @Nullable
      @Override
      public DyeColor getColor() {
         return null;
      }

      @Override
      public MaterialDye byData(int var1) {
         return this.dyes[var1 % 16];
      }

      @Generated
      @Override
      public MaterialDyeGroup getGroup() {
         return this.group;
      }

      @Generated
      public MaterialDye[] getDyes() {
         return this.dyes;
      }
   }
}
