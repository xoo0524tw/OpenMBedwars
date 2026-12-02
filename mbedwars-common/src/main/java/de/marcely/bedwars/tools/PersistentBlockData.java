package de.marcely.bedwars.tools;

import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.Block;

public interface PersistentBlockData {
   Material getMaterial();

   default void place(Block var1) {
      this.place(var1, true);
   }

   void place(Block var1, boolean var2);

   String getAsString();

   boolean matches(PersistentBlockData var1);

   boolean matches(Block var1);

   PersistentBlockData getDyedData(DyeColor var1);

   @Nullable
   static PersistentBlockData parse(String var0) {
      Validate.notNull(var0, "string");
      return BedwarsAPILayer.INSTANCE.blockDataParse(var0);
   }

   static PersistentBlockData fromBlock(Block var0) {
      Validate.notNull(var0, "block");
      return BedwarsAPILayer.INSTANCE.blockDataFromBlock(var0);
   }

   static PersistentBlockData fromMaterial(Material var0) {
      Validate.notNull(var0, "material");
      return BedwarsAPILayer.INSTANCE.blockDataFromMaterial(var0);
   }
}
