package de.marcely.bedwars.compat.material;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import java.util.Arrays;
import lombok.Generated;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.compat.Version;

public enum MMaterial {
   FLOWING_WATER("WATER", 0, "WATER", MaterialType.BLOCK),
   STATIONARY_WATER("STATIONARY_WATER", 0, "WATER", MaterialType.BLOCK),
   CAKE_ITEM("CAKE", 0, "CAKE", MaterialType.ITEM),
   SKELETON_SKULL_ITEM("SKULL_ITEM", 0, "SKELETON_SKULL", MaterialType.ITEM),
   WITHER_SKELETON_SKULL_ITEM("SKULL_ITEM", 1, "WITHER_SKELETON_SKULL", MaterialType.ITEM),
   ZOMBIE_HEAD_ITEM("SKULL_ITEM", 2, "ZOMBIE_HEAD", MaterialType.ITEM),
   PLAYER_HEAD_ITEM("SKULL_ITEM", 3, "PLAYER_HEAD", MaterialType.ITEM),
   CREEPER_HEAD_ITEM("SKULL_ITEM", 4, "CREEPER_HEAD", MaterialType.ITEM),
   DRAGON_HEAD_ITEM("SKULL_ITEM", 5, "DRAGON_HEAD", MaterialType.ITEM, Version.R1_9),
   BIRCH_DOOR_ITEM("BIRCH_DOOR_ITEM", 0, "BIRCH_DOOR", MaterialType.ITEM),
   DARK_OAK_DOOR_ITEM("DARK_OAK_DOOR_ITEM", 0, "DARK_OAK_DOOR", MaterialType.ITEM),
   OAK_SIGN_ITEM("SIGN", 0, Version.getInfo().getMajorVersion() >= 14 ? "OAK_SIGN" : "SIGN", MaterialType.BLOCK);

   private static final MMaterial[][] BY_MATERIAL_ORDINAL = new MMaterial[MaterialUtil.BY_NAME.size()][];
   private final MaterialType type;
   @Nullable
   public final MMaterial.BaseWrapper wrapper;

   MMaterial(String var3, int var4, @Nullable String var5, MaterialType var6) {
      this(var3, var4, var5, var6, (Version)null);
   }

   MMaterial(String var3, int var4, @Nullable String var5, MaterialType var6, @Nullable Version var7) {
      this.type = var6;
      Material var8 = null;

      try {
         if (var7 == null || Version.getInfo().getMajorVersion() >= var7.getVersion()) {
            if (Version.getInfo().getMajorVersion() >= 13) {
               var4 = 0;
               if (var5 != null) {
                  var8 = (Material)MaterialUtil.BY_NAME.get(var5);
                  return;
               }
            } else if (var3 != null) {
               var8 = (Material)MaterialUtil.BY_NAME.get(var3);
               return;
            }

            return;
         }
      } catch (Throwable var13) {
         Console.warn("Failed to initialize MMaterial " + this.name());
         var13.printStackTrace();
         return;
      } finally {
         if (var8 != null) {
            if (var4 == 0) {
               this.wrapper = new MMaterial.MaterialWrapper(var8);
            } else {
               this.wrapper = new MMaterial.LegacyBaseWrapper(var8, (byte)var4);
            }
         } else {
            this.wrapper = null;
         }
      }
   }

   public static void init() {
   }

   @Nullable
   public Material getMaterial() {
      return this.wrapper != null ? this.wrapper.getMaterial() : null;
   }

   public boolean isSupported() {
      return this.getMaterial() != null;
   }

   @Nullable
   public static MMaterial fromMaterial(Material var0, MaterialType var1) {
      return fromMaterial(var0, var1, null);
   }

   @Nullable
   public static MMaterial fromMaterial(Material var0, MaterialType var1, @Nullable MMaterial var2) {
      for (MMaterial var6 : BY_MATERIAL_ORDINAL[var0.ordinal()]) {
         if (var6.type == MaterialType.BLOCK_AND_ITEM || var6.type == var1) {
            return var6;
         }
      }

      return var2;
   }

   public ItemBuilder toBuilder() {
      return ItemBuilder.of(MItemStack.create(this));
   }

   @Generated
   public MaterialType getType() {
      return this.type;
   }

   static {
      MMaterial[] var0 = values();

      for (Material var2 : MaterialUtil.BY_NAME.values()) {
         BY_MATERIAL_ORDINAL[var2.ordinal()] = Arrays.stream(var0).filter(var1 -> var1.wrapper != null && var1.wrapper.getMaterial() == var2).toArray(MMaterial[]::new);
      }
   }

   public static final class LegacyBaseWrapper implements MMaterial.BaseWrapper {
      public final Material material;
      public final byte legacyData;

      @Override
      public ItemStack createItemStack() {
         return new ItemStack(this.material, 1, this.legacyData);
      }

      @Generated
      public LegacyBaseWrapper(Material var1, byte var2) {
         this.material = var1;
         this.legacyData = var2;
      }

      @Generated
      @Override
      public Material getMaterial() {
         return this.material;
      }

      @Generated
      public byte getLegacyData() {
         return this.legacyData;
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         }

         if (!(var1 instanceof MMaterial.LegacyBaseWrapper)) {
            return false;
         }

         MMaterial.LegacyBaseWrapper var2 = (MMaterial.LegacyBaseWrapper)var1;
         if (this.getLegacyData() != var2.getLegacyData()) {
            return false;
         }

         Material var3 = this.getMaterial();
         Material var4 = var2.getMaterial();
         return var3 == null ? var4 == null : var3.equals(var4);
      }

      @Generated
      @Override
      public int hashCode() {
         byte var1 = 59;
         int var2 = 1;
         var2 = var2 * 59 + this.getLegacyData();
         Material var3 = this.getMaterial();
         return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      }

      @Generated
      @Override
      public String toString() {
         return "MMaterial.LegacyBaseWrapper(material=" + this.getMaterial() + ", legacyData=" + this.getLegacyData() + ")";
      }
   }

   public static final class MaterialWrapper implements MMaterial.BaseWrapper {
      private final Material material;

      @Override
      public ItemStack createItemStack() {
         return new ItemStack(this.material);
      }

      @Generated
      public MaterialWrapper(Material var1) {
         this.material = var1;
      }

      @Generated
      @Override
      public Material getMaterial() {
         return this.material;
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         }

         if (!(var1 instanceof MMaterial.MaterialWrapper)) {
            return false;
         }

         MMaterial.MaterialWrapper var2 = (MMaterial.MaterialWrapper)var1;
         Material var3 = this.getMaterial();
         Material var4 = var2.getMaterial();
         return var3 == null ? var4 == null : var3.equals(var4);
      }

      @Generated
      @Override
      public int hashCode() {
         byte var1 = 59;
         byte var2 = 1;
         Material var3 = this.getMaterial();
         return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      }

      @Generated
      @Override
      public String toString() {
         return "MMaterial.MaterialWrapper(material=" + this.getMaterial() + ")";
      }
   }

   public interface BaseWrapper {
      ItemStack createItemStack();

      Material getMaterial();
   }
}
