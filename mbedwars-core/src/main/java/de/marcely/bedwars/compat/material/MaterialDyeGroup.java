package de.marcely.bedwars.compat.material;

import com.google.common.collect.ImmutableMap;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import lombok.Generated;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;

public abstract class MaterialDyeGroup {
   public static final MaterialDyeGroup BED;
   public static final MaterialDyeGroup STAINED_GLASS_PANE;
   public static final MaterialDyeGroup WOOL;
   public static final Map<Material, MaterialDye> BY_MATERIAL;

   public abstract Collection<Material> getMaterials();

   public abstract Material getMaterial(DyeColor var1);

   public abstract byte getLegacyData(DyeColor var1);

   public abstract void applyToItem(DyeColor var1, ItemStack var2);

   public abstract void applyToBlock(DyeColor var1, Block var2);

   public abstract ItemStack createItem(DyeColor var1);

   public ItemBuilder createBuilder(DyeColor var1) {
      return ItemBuilder.of(this.createItem(var1));
   }

   @Nullable
   public static MaterialDyeGroup fromMaterial(Material var0) {
      MaterialDye var1 = BY_MATERIAL.get(var0);
      return var1 != null ? var1.getGroup() : null;
   }

   static {
      MaterialDyeGroupIdentifier var0 = new MaterialDyeGroupIdentifier();
      var0.run();
      BED = var0.findOrCreateGroup(XMaterial.RED_BED, MaterialUtil::toBlockMaterial, new String[]{"BED_BLOCK", "BED"});
      STAINED_GLASS_PANE = var0.findGroup(new String[]{"STAINED_GLASS_PANE"});
      WOOL = var0.findGroup(new String[]{"WOOL"});
      BY_MATERIAL = ImmutableMap.copyOf(var0.dyesByMaterial);
   }

   public static final class SingleMaterialGroup extends MaterialDyeGroup {
      private final Material material;

      @Override
      public Collection<Material> getMaterials() {
         return Collections.singleton(this.material);
      }

      @Override
      public Material getMaterial(DyeColor var1) {
         return this.material;
      }

      @Override
      public byte getLegacyData(DyeColor var1) {
         return 0;
      }

      @Override
      public void applyToItem(DyeColor var1, ItemStack var2) {
      }

      @Override
      public void applyToBlock(DyeColor var1, Block var2) {
      }

      @Override
      public ItemStack createItem(DyeColor var1) {
         return new ItemStack(this.material);
      }

      @Generated
      public SingleMaterialGroup(Material var1) {
         this.material = var1;
      }
   }

   public static final class ModernMaterialGroup extends MaterialDyeGroup {
      private final Map<DyeColor, Material> materialsByColor;

      @Override
      public Collection<Material> getMaterials() {
         return this.materialsByColor.values();
      }

      @Override
      public Material getMaterial(DyeColor var1) {
         return this.materialsByColor.get(var1);
      }

      @Override
      public byte getLegacyData(DyeColor var1) {
         return 0;
      }

      @Override
      public void applyToItem(DyeColor var1, ItemStack var2) {
         var2.setType(this.materialsByColor.get(var1));
      }

      @Override
      public void applyToBlock(DyeColor var1, Block var2) {
         var2.setType(this.materialsByColor.get(var1));
      }

      @Override
      public ItemStack createItem(DyeColor var1) {
         return new ItemStack(this.materialsByColor.get(var1));
      }

      @Generated
      public ModernMaterialGroup(Map<DyeColor, Material> var1) {
         this.materialsByColor = var1;
      }
   }

   public static final class LegacyMaterialGroup extends MaterialDyeGroup {
      private final Material material;

      @Override
      public Collection<Material> getMaterials() {
         return Collections.singleton(this.material);
      }

      @Override
      public Material getMaterial(DyeColor var1) {
         return this.material;
      }

      @Override
      public byte getLegacyData(DyeColor var1) {
         return var1.getWoolData();
      }

      @Override
      public void applyToItem(DyeColor var1, ItemStack var2) {
         var2.setType(this.material);
         var2.setDurability(this.getLegacyData(var1));
      }

      @Override
      public void applyToBlock(DyeColor var1, Block var2) {
         var2.setType(this.material);
         var2.setData(this.getLegacyData(var1));
      }

      @Override
      public ItemStack createItem(DyeColor var1) {
         return new ItemStack(this.material, 1, this.getLegacyData(var1));
      }

      @Generated
      public LegacyMaterialGroup(Material var1) {
         this.material = var1;
      }
   }
}
