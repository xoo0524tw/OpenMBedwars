package de.marcely.bedwars.compat;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.PersistentBlockData;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.compat.material.MaterialUtil;

public final class LegacyBlockData implements PersistentBlockData {
   private final Material material;
   private final byte data;

   public LegacyBlockData(Material var1) {
      this(var1, (byte)0);
   }

   public LegacyBlockData(Material var1, byte var2) {
      this.material = var1;
      this.data = var2;
   }

   public Material getMaterial() {
      return this.material;
   }

   public void place(Block var1, boolean var2) {
      var1.setTypeIdAndData(this.material.getId(), this.data, var2);
   }

   public String getAsString() {
      return MaterialUtil.toConfigName(this.material) + (this.data != 0 ? ":" + this.data : "");
   }

   public boolean matches(PersistentBlockData var1) {
      if (!(var1 instanceof LegacyBlockData)) {
         return false;
      }

      LegacyBlockData var2 = (LegacyBlockData)var1;
      return this.material == var2.material && this.data == var2.data;
   }

   public boolean matches(Block var1) {
      return this.material == var1.getType() && this.data == var1.getData();
   }

   public PersistentBlockData getDyedData(DyeColor var1) {
      MaterialDyeGroup var2 = MaterialDyeGroup.fromMaterial(this.material);
      return var2 == null ? this : new LegacyBlockData(var2.getMaterial(var1), var2.getLegacyData(var1));
   }

   @Nullable
   public static LegacyBlockData parse(String var0) {
      String[] var1 = StringUtil.split(var0, ':');
      Material var2 = MaterialUtil.parseMaterial(var1[0]);
      if (var2 == null) {
         return null;
      }

      byte var3 = 0;
      if (var1.length >= 2 && StringUtil.isByte(var1[1])) {
         var3 = Byte.parseByte(var1[1]);
      }

      return new LegacyBlockData(MaterialUtil.toBlockMaterial(var2), var3);
   }

   public static LegacyBlockData fromBlock(Block var0) {
      return new LegacyBlockData(var0.getType(), var0.getData());
   }
}
