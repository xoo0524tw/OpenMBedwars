package de.marcely.bedwars.compat.material;

import de.marcely.bedwars.compat.material.MaterialDyeGroup.SingleMaterialGroup;
import de.marcely.bedwars.compat.material.MaterialDyeGroup.ModernMaterialGroup;
import de.marcely.bedwars.compat.material.MaterialDyeGroup.LegacyMaterialGroup;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Pair;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.UnaryOperator;
import java.util.stream.IntStream;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import de.marcely.bedwars.util.ColorUtil;
import de.marcely.bedwars.compat.Version;

public final class MaterialDyeGroupIdentifier {
   private final Map<String, DyeColor> colorPrefixes = new HashMap<String, DyeColor>() {
      {
         for (DyeColor var5 : DyeColor.values()) {
            this.put(var5.name(), var5);
         }

         this.put("LIGHT_GRAY", ColorUtil.LIGHT_GRAY_DYE);
      }
   };
   public final Map<String, MaterialDyeGroup> groupsByName = new HashMap<>();
   public final Map<Material, MaterialDye> dyesByMaterial = new HashMap<>();

   public void run() {
      this.scanColoredMaterials();
      if (Version.getInfo().isAtMost(Version.R1_12)) {
         this.registerLegacyGroups();
      } else {
         this.registerModernDyes();
      }

      this.registerFallbacks();
   }

   @Nullable
   public MaterialDyeGroup findGroup(String... var1) {
      for (String var5 : var1) {
         MaterialDyeGroup var6 = this.groupsByName.get(var5);
         if (var6 != null) {
            return var6;
         }
      }

      return null;
   }

   public MaterialDyeGroup findOrCreateGroup(XMaterial var1, UnaryOperator<Material> var2, String... var3) {
      Object var4 = this.findGroup(var3);
      if (var4 == null) {
         Material var5 = var2.apply(var1.get());
         var4 = new SingleMaterialGroup(var5);
         this.groupsByName.put(var3[0], (MaterialDyeGroup)var4);
         this.dyesByMaterial.put(var5, new de.marcely.bedwars.compat.material.MaterialDye.SingleDye((MaterialDyeGroup)var4, null));
      }

      return (MaterialDyeGroup)var4;
   }

   private void registerModernDyes() {
      this.registerModernGroup("DYE", new EnumMap<DyeColor, Material>(DyeColor.class) {
         {
            this.put(DyeColor.BLACK, XMaterial.INK_SAC.get());
            this.put(DyeColor.RED, XMaterial.RED_DYE.get());
            this.put(DyeColor.GREEN, XMaterial.GREEN_DYE.get());
            this.put(DyeColor.PURPLE, XMaterial.PURPLE_DYE.get());
            this.put(DyeColor.CYAN, XMaterial.CYAN_DYE.get());
            this.put(ColorUtil.LIGHT_GRAY_DYE, XMaterial.LIGHT_GRAY_DYE.get());
            this.put(DyeColor.GRAY, XMaterial.GRAY_DYE.get());
            this.put(DyeColor.PINK, XMaterial.PINK_DYE.get());
            this.put(DyeColor.LIME, XMaterial.LIME_DYE.get());
            this.put(DyeColor.YELLOW, XMaterial.YELLOW_DYE.get());
            this.put(DyeColor.LIGHT_BLUE, XMaterial.LIGHT_BLUE_DYE.get());
            this.put(DyeColor.MAGENTA, XMaterial.MAGENTA_DYE.get());
            this.put(DyeColor.ORANGE, XMaterial.ORANGE_DYE.get());
            if (Version.getInfo().isAtLeast(Version.R1_14)) {
               this.put(DyeColor.BROWN, XMaterial.BROWN_DYE.get());
               this.put(DyeColor.BLUE, XMaterial.BLUE_DYE.get());
               this.put(DyeColor.WHITE, XMaterial.WHITE_DYE.get());
            } else {
               this.put(DyeColor.BROWN, XMaterial.COCOA_BEANS.get());
               this.put(DyeColor.BLUE, XMaterial.LAPIS_LAZULI.get());
               this.put(DyeColor.WHITE, XMaterial.BONE_MEAL.get());
            }
         }
      });
   }

   private void scanColoredMaterials() {
      HashMap<String, Map<DyeColor, Material>> var1 = new HashMap<>();

      for (Material var3 : MaterialUtil.BY_NAME.values()) {
         Pair var4 = this.splitColorPrefix(var3);
         if (var4 != null) {
            Map<DyeColor, Material> var5 = var1.computeIfAbsent((String)var4.getValue(), var0 -> new EnumMap<>(DyeColor.class));
            var5.put((DyeColor)var4.getKey(), var3);
         }
      }

      for (Entry var7 : var1.entrySet()) {
         String var8 = (String)var7.getKey();
         Map var9 = (Map)var7.getValue();
         if (var9.size() == 16) {
            this.registerModernGroup(var8, var9);
         }
      }
   }

   private void registerLegacyGroups() {
      this.registerLegacyGroup(Material.STAINED_GLASS_PANE);
      this.registerLegacyGroup(Material.STAINED_GLASS);
      this.registerLegacyGroup(Material.WOOL);
      this.registerLegacyGroup(Material.CARPET);
      this.registerLegacyGroup(Material.BANNER);
      this.registerLegacyGroup(Material.WALL_BANNER);
      this.registerLegacyGroup(Material.STAINED_CLAY);
      this.registerLegacyGroup(Material.INK_SACK);
      if (Version.getInfo().getMajorVersion() == 12) {
         this.registerLegacyGroup(XMaterial.WHITE_CONCRETE.get());
         this.registerLegacyGroup(XMaterial.WHITE_CONCRETE_POWDER.get());
         this.registerLegacyGroup(Material.BED_BLOCK);
         this.registerLegacyGroup(Material.BED);
      }
   }

   private void registerFallbacks() {
      this.registerFallback(XMaterial.GLASS, "STAINED_GLASS");
      this.registerFallback(XMaterial.GLASS_PANE, "STAINED_GLASS_PANE");
   }

   private void registerModernGroup(String var1, Map<DyeColor, Material> var2) {
      ModernMaterialGroup var3 = new ModernMaterialGroup(var2);
      this.groupsByName.put(var1, var3);

      for (Entry var5 : var2.entrySet()) {
         DyeColor var6 = (DyeColor)var5.getKey();
         Material var7 = (Material)var5.getValue();
         this.dyesByMaterial.put(var7, new de.marcely.bedwars.compat.material.MaterialDye.SingleDye(var3, var6));
      }
   }

   private void registerLegacyGroup(Material var1) {
      LegacyMaterialGroup var2 = new LegacyMaterialGroup(var1);
      MaterialDye[] var3 = IntStream.range(0, 16)
         .mapToObj(var0 -> DyeColor.getByWoolData((byte)var0))
         .map(var1x -> new de.marcely.bedwars.compat.material.MaterialDye.SingleDye(var2, var1x))
         .toArray(MaterialDye[]::new);
      this.groupsByName.put(var1.name(), var2);
      this.dyesByMaterial.put(var1, new de.marcely.bedwars.compat.material.MaterialDye.LegacyDataDye(var2, var3));
   }

   private void registerFallback(XMaterial var1, String var2) {
      MaterialDyeGroup var3 = this.findGroup(var2);
      if (var3 != null && var1.isSupported()) {
         this.dyesByMaterial.put(var1.get(), new de.marcely.bedwars.compat.material.MaterialDye.SingleDye(var3, null));
      }
   }

   @Nullable
   private Pair<DyeColor, String> splitColorPrefix(Material var1) {
      String var2 = var1.name();
      int var3 = 0;

      while (true) {
         int var4 = var2.indexOf(95, var3);
         if (var4 == -1) {
            return null;
         }

         String var5 = var2.substring(0, var4);
         DyeColor var6 = this.colorPrefixes.get(var5);
         if (var6 != null) {
            return new Pair(var6, var2.substring(var4 + 1));
         }

         var3 = var4 + 1;
      }
   }
}
