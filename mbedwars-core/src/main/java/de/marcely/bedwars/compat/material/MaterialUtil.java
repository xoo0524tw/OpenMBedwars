package de.marcely.bedwars.compat.material;

import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.nms.handler.VersionHandler13;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.compat.Version;

public final class MaterialUtil {
   public static final Map<String, Material> BY_NAME = Collections.unmodifiableMap(new HashMap<String, Material>() {
      {
         for (Material var4 : Material.values()) {
            this.put(var4.name(), var4);
         }
      }
   });
   private static final AtomicReference<Object> legacyIdMapCache = new AtomicReference<>();

   @Nullable
   public static Material parseMaterial(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         Integer var1 = StringUtil.parseInt(var0);
         if (var1 != null) {
            Material var2 = null;
            if (Version.getInfo().getMajorVersion() > 12) {
               return fromLegacyId(var1, (byte)0);
            }

            var2 = Material.getMaterial(var1);
            if (var2 != null) {
               return var2;
            }
         }

         if (var0.equalsIgnoreCase("dye")) {
            return XMaterial.INK_SAC.get();
         }

         Material var5 = Material.getMaterial(var0.toUpperCase());
         if (var5 != null) {
            return var5;
         }

         String var6 = StringUtil.remove(StringUtil.remove(StringUtil.remove(var0, '_'), '-'), ' ');
         Optional var8 = XMaterial.matchXMaterial(var0);
         if (var8.isPresent() && ((XMaterial)var8.get()).isSupported()) {
            return ((XMaterial)var8.get()).get();
         }

         for (Material var3 : BY_NAME.values()) {
            if (StringUtil.remove(var3.name().replace("_ITEM", ""), '_').equalsIgnoreCase(var6)) {
               return var3;
            }
         }

         if (Version.getInfo().getMajorVersion() >= 13) {
            try {
               return (Material)Material.class.getMethod("getMaterial", String.class, boolean.class).invoke(null, var0.toUpperCase(), true);
            } catch (Exception var4) {
               var4.printStackTrace();
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static String toConfigName(Material var0) {
      return var0.name().toLowerCase();
   }

   public static Material toItemMaterial(Material var0) {
      switch (var0) {
         case AIR:
            return Material.AIR;
         case TRIPWIRE:
            return Material.STRING;
         case REDSTONE_WIRE:
            return Material.REDSTONE;
         default:
            if (Version.getInfo().getMajorVersion() >= 13) {
               return var0;
            } else {
               switch (var0) {
                  case CAKE_BLOCK:
                     return Material.CAKE;
                  case BED_BLOCK:
                     return Material.BED;
                  case SUGAR_CANE_BLOCK:
                     return Material.SUGAR_CANE;
                  case SKULL:
                     return Material.SKULL_ITEM;
                  case FLOWER_POT:
                     return Material.FLOWER_POT_ITEM;
                  case IRON_DOOR_BLOCK:
                     return Material.IRON_DOOR;
                  default:
                     String var1 = var0.name();
                     return !var1.endsWith("_ITEM") ? BY_NAME.getOrDefault(var1 + "_ITEM", var0) : var0;
               }
            }
      }
   }

   public static Material toBlockMaterial(Material var0) {
      switch (var0) {
         case AIR:
            return Material.AIR;
         case STRING:
            return Material.TRIPWIRE;
         case REDSTONE:
            return Material.REDSTONE_WIRE;
         default:
            if (Version.getInfo().getMajorVersion() >= 13) {
               return var0;
            } else {
               switch (var0) {
                  case CAKE:
                     return Material.CAKE_BLOCK;
                  case BED:
                     return Material.BED_BLOCK;
                  case SUGAR_CANE:
                     return Material.SUGAR_CANE_BLOCK;
                  case SKULL_ITEM:
                     return Material.SKULL;
                  case FLOWER_POT_ITEM:
                     return Material.FLOWER_POT;
                  case IRON_DOOR:
                     return Material.IRON_DOOR_BLOCK;
                  default:
                     return var0.name().endsWith("_ITEM") ? BY_NAME.getOrDefault(var0.name().replace("_ITEM", ""), var0) : var0;
               }
            }
      }
   }

   public static String formatName(Material var0) {
      return formatName(var0, false);
   }

   public static String formatName(Material var0, boolean var1) {
      String var2 = var0.name();
      if (var1 && Version.getInfo().getMajorVersion() >= 13) {
         MaterialDye var3 = MaterialDye.fromMaterial(var0);
         if (var3 != null && var3.getColor() != null) {
            var2 = StringUtil.replaceFirst(var2, var3.getColor().name() + "_", "");
         }
      }

      char[] var7 = var2.toCharArray();
      boolean var4 = true;

      for (int var5 = 0; var5 < var7.length; var5++) {
         char var6 = var7[var5];
         if (var4) {
            var4 = false;
         } else if (var6 == '_') {
            var7[var5] = ' ';
            var4 = true;
         } else {
            var7[var5] = Character.toLowerCase(var6);
         }
      }

      return new String(var7);
   }

   @Nullable
   public static Material fromLegacyId(int var0, byte var1) {
      if (Version.getInfo().getMajorVersion() <= 12) {
         return Material.getMaterial(var0);
      } else {
         Material[] var2 = getLegacyIdMap();
         if (var0 >= 0 && var0 < var2.length) {
            Material var3 = var2[var0];
            return var3 == null ? null : ((VersionHandler13)Version.getHandler()).fromLegacyMaterial(var3, var1);
         } else {
            return null;
         }
      }
   }

   private static Material[] buildLegacyIdMap() {
      int var0 = Version.getInfo().getMajorVersion();
      if (var0 <= 12) {
         throw new IllegalStateException("This map shouldn't be created");
      }

      Map<Integer, Material> var1 = FastUtil.newIntMap();
      int var2 = -1;

      try {
         for (Field var6 : Material.class.getDeclaredFields()) {
            if (var6.getType() == Material.class && var6.getName().startsWith("LEGACY_")) {
               Material var7 = (Material)var6.get(null);
               var2 = Math.max(var2, var7.getId());
               var1.put(var7.getId(), var7);
            }
         }
      } catch (Exception var8) {
         var8.printStackTrace();
      }

      Material[] var9 = new Material[var2 + 1];

      for (Entry<Integer, Material> var11 : var1.entrySet()) {
         var9[var11.getKey()] = var11.getValue();
      }

      return var9;
   }

   public static boolean isBed(Material var0, boolean var1) {
      if (var0 == null) {
         return false;
      } else {
         return var1 && var0 == ConfigValue.bed_block.getMaterial() ? true : MaterialDyeGroup.fromMaterial(toBlockMaterial(var0)) == MaterialDyeGroup.BED;
      }
   }

   public static boolean isBreakableFoliage(Material var0) {
      if (var0.isSolid()) {
         return false;
      } else {
         return !var0.isBurnable() ? var0.name().contains("SAPLING") : !var0.name().contains("CARPET") && !var0.name().contains("VINE");
      }
   }

   public static void addAllColors(Set<Material> var0) {
      List var1 = var0.stream()
         .<MaterialDyeGroup>map(MaterialDyeGroup::fromMaterial)
         .filter(Objects::nonNull)
         .flatMap(var0x -> var0x.getMaterials().stream())
         .collect(Collectors.toList());
      var0.addAll(var1);
   }

   @Generated
   public static Material[] getLegacyIdMap() {
      Object var0 = legacyIdMapCache.get();
      if (var0 == null) {
         synchronized (legacyIdMapCache) {
            var0 = legacyIdMapCache.get();
            if (var0 == null) {
               Material[] var2 = buildLegacyIdMap();
               var0 = var2 == null ? legacyIdMapCache : var2;
               legacyIdMapCache.set(var0);
            }
         }
      }

      return (Material[])(var0 == legacyIdMapCache ? null : var0);
   }

   public enum ArmorSlot {
      HELMET,
      CHESTPLATE,
      LEGGINGS,
      BOOTS;

      @Nullable
      public static MaterialUtil.ArmorSlot fromItemStack(ItemStack var0) {
         Material var1 = var0.getType();
         if (MaterialTag.HELMETS.contains(var1)) {
            return HELMET;
         } else if (MaterialTag.CHESTPLATES.contains(var1)) {
            return CHESTPLATE;
         } else if (MaterialTag.LEGGINGS.contains(var1)) {
            return LEGGINGS;
         } else {
            return MaterialTag.BOOTS.contains(var1) ? BOOTS : null;
         }
      }
   }
}
