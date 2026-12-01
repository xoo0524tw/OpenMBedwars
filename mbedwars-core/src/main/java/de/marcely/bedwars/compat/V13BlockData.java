package de.marcely.bedwars.compat;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.PersistentBlockData;
import de.marcely.bedwars.tools.Validate;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import de.marcely.bedwars.nms.handler.VersionHandler13;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.compat.material.MaterialUtil;

public final class V13BlockData implements PersistentBlockData {
   private final BlockData blockData;

   public V13BlockData(BlockData var1) {
      Validate.notNull(var1, "data");
      this.blockData = var1;
   }

   public Material getMaterial() {
      return this.blockData.getMaterial();
   }

   public void place(Block var1, boolean var2) {
      ((VersionHandler13)Version.getHandler()).setBlockData(var1, this.blockData, var2);
   }

   public String getAsString() {
      return this.blockData.getAsString(true);
   }

   public boolean matches(PersistentBlockData var1) {
      return !(var1 instanceof V13BlockData) ? false : ((V13BlockData)var1).blockData.matches(this.blockData);
   }

   public boolean matches(Block var1) {
      return this.blockData.getMaterial() != var1.getType() ? false : this.blockData.matches(((VersionHandler13)Version.getHandler()).getBlockData(var1));
   }

   public PersistentBlockData getDyedData(DyeColor var1) {
      Material var2 = this.blockData.getMaterial();
      MaterialDyeGroup var3 = MaterialDyeGroup.fromMaterial(var2);
      if (var3 == null) {
         return this;
      }

      Material var4 = var3.getMaterial(var1);
      if (var2 == var4) {
         return this;
      }

      VersionHandler13 var5 = (VersionHandler13)Version.getHandler();
      return new V13BlockData(var5.createBlockData(var4, this.blockData.getAsString().replace(var5.getBlockKey(this.blockData), "")));
   }

   @Nullable
   public static V13BlockData parse(String var0) {
      VersionHandler13 var1 = (VersionHandler13)Version.getHandler();
      BlockData var2 = var1.createBlockData(var0);
      if (var2 == null && !var0.toLowerCase().startsWith("minecraft:")) {
         var2 = var1.createBlockData("minecraft:" + var0);
      }

      if (var2 == null) {
         Material var3 = MaterialUtil.parseMaterial(var0);
         if (var3 != null) {
            var2 = var1.createBlockData(MaterialUtil.toBlockMaterial(var3));
         }
      }

      return var2 != null ? new V13BlockData(var2) : null;
   }

   public static V13BlockData fromBlock(Block var0) {
      return new V13BlockData(((VersionHandler13)Version.getHandler()).getBlockData(var0));
   }

   public static V13BlockData fromMaterial(Material var0) {
      return new V13BlockData(((VersionHandler13)Version.getHandler()).createBlockData(MaterialUtil.toBlockMaterial(var0)));
   }
}
