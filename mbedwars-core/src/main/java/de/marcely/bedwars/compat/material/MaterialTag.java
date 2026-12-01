package de.marcely.bedwars.compat.material;

import com.google.common.collect.ImmutableSet;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.base.XBase;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.BlockState;
import de.marcely.bedwars.nms.handler.VersionHandler18;
import de.marcely.bedwars.compat.Version;

public abstract class MaterialTag {
   public static final MaterialTag PICKAXES = build(var0 -> var0.bukkitTag("ITEMS_PICKAXES").addPredicate(MaterialTag.Builder.endsWith("_PICKAXE")));
   public static final MaterialTag AXES = build(var0 -> var0.bukkitTag("ITEMS_AXES").addPredicate(MaterialTag.Builder.endsWith("_AXE")));
   public static final MaterialTag SWORDS = build(var0 -> var0.bukkitTag("ITEMS_SWORDS").addPredicate(MaterialTag.Builder.endsWith("_SWORD")));
   public static final MaterialTag HELMETS = build(var0 -> var0.bukkitTag("ITEMS_ENCHANTABLE_HEAD_ARMOR").addPredicate(MaterialTag.Builder.endsWith("_HELMET")));
   public static final MaterialTag CHESTPLATES = build(var0 -> var0.bukkitTag("ITEMS_ENCHANTABLE_CHEST_ARMOR").addPredicate(MaterialTag.Builder.endsWith("_CHESTPLATE")));
   public static final MaterialTag LEGGINGS = build(var0 -> var0.bukkitTag("ITEMS_ENCHANTABLE_LEG_ARMOR").addPredicate(MaterialTag.Builder.endsWith("_LEGGINGS")));
   public static final MaterialTag BOOTS = build(var0 -> var0.bukkitTag("ITEMS_ENCHANTABLE_FOOT_ARMOR").addPredicate(MaterialTag.Builder.endsWith("_BOOTS")));
   public static final MaterialTag ARMOR = build(var0 -> var0.bukkitTag("ITEMS_ENCHANTABLE_ARMOR").addPredicate(MaterialTag.Builder.anyOfTags(HELMETS, CHESTPLATES, LEGGINGS, BOOTS)));
   public static final MaterialTag MACES = build(var0 -> var0.bukkitTag("ITEMS_ENCHANTABLE_MACE").addPredicate(MaterialTag.Builder.anyOfMaterials(new XMaterial[]{XMaterial.MACE})));
   public static final MaterialTag LOGS = build(var0 -> var0.bukkitTag("LOGS").addPredicate(MaterialTag.Builder.containsName("LOG")));
   public static final MaterialTag arg = build(var0 -> var0.addPredicate(MaterialTag.Builder.anyOfMaterials(XMaterial.MILK_BUCKET, XMaterial.GOLDEN_APPLE, XMaterial.APPLE, XMaterial.POTION)));
   public static final MaterialTag INTERACTABLE_BLOCKS = build(
      var0 -> var0.addPredicate(
            MaterialTag.Builder.anyOfMaterials(
               XMaterial.CRAFTING_TABLE,
               XMaterial.ANVIL,
               XMaterial.DROPPER,
               XMaterial.DISPENSER,
               XMaterial.FURNACE,
               XMaterial.BEACON,
               XMaterial.HOPPER,
               XMaterial.ENCHANTING_TABLE,
               XMaterial.FLETCHING_TABLE,
               XMaterial.SMOKER,
               XMaterial.BLAST_FURNACE,
               XMaterial.STONECUTTER,
               XMaterial.SMITHING_TABLE,
               XMaterial.CARTOGRAPHY_TABLE,
               XMaterial.BREWING_STAND
            )
         )
         .addPredicate(MaterialTag.Builder.tagOrFallback("ALL_SIGNS", MaterialTag.Builder.containsName("SIGN")))
         .addPredicate(MaterialTag.Builder.tagOrFallback("FLOWER_POTS", MaterialTag.Builder.anyOf(MaterialTag.Builder.startsWith("POTTED_"), MaterialTag.Builder.endsWith("_POT"))))
   );
   public static final MaterialTag REDSTONE_INTERACTABLES = build(
      var0 -> var0.addPredicate(MaterialTag.Builder.anyOfMaterials(new XMaterial[]{XMaterial.LEVER}))
         .addPredicate(MaterialTag.Builder.tagOrFallback("BUTTONS", MaterialTag.Builder.endsWith("_BUTTON")))
         .addPredicate(MaterialTag.Builder.tagOrFallback("DOORS", MaterialTag.Builder.endsWith("_DOOR")))
         .addPredicate(MaterialTag.Builder.tagOrFallback("TRAPDOORS", MaterialTag.Builder.anyOf(MaterialTag.Builder.endsWith("_TRAPDOOR"), MaterialTag.Builder.anyOfMaterials(new XMaterial[]{XMaterial.OAK_TRAPDOOR}))))
   );
   public static final MaterialTag CONTAINERS = build(
      var0 -> var0.addPredicate(MaterialTag.Builder.blockStateClassName("org.bukkit.block.Container"))
         .addPredicate(
            MaterialTag.Builder.anyOfMaterials(
               XMaterial.BREWING_STAND,
               XMaterial.FURNACE,
               XMaterial.BLAST_FURNACE,
               XMaterial.SMOKER,
               XMaterial.BARREL,
               XMaterial.CHEST,
               XMaterial.COPPER_CHEST,
               XMaterial.DISPENSER,
               XMaterial.DROPPER,
               XMaterial.HOPPER,
               XMaterial.SHULKER_BOX
            )
         )
   );

   public abstract boolean contains(Material var1);

   public abstract Collection<Material> getAll();

   private static MaterialTag build(UnaryOperator<MaterialTag.Builder> var0) {
      return var0.apply(new MaterialTag.Builder()).build();
   }

   protected static final class Builder {
      private MaterialTag resolvedTag;
      private final List<Predicate<Material>> predicates = new ArrayList<>();

      public MaterialTag.Builder bukkitTag(String var1) {
         this.resolvedTag = findBukkitTag(var1);
         return this;
      }

      public MaterialTag.Builder addPredicate(Predicate<Material> var1) {
         this.predicates.add(var1);
         return this;
      }

      public MaterialTag build() {
         return this.resolvedTag != null ? this.resolvedTag : MaterialTag.PredicateTag.fromPredicate(anyOf(this.predicates));
      }

      public static Predicate<Material> startsWith(String var0) {
         return var1 -> var1.name().startsWith(var0);
      }

      public static Predicate<Material> endsWith(String var0) {
         return var1 -> var1.name().endsWith(var0);
      }

      public static Predicate<Material> anyOfMaterials(XMaterial... var0) {
         Set var1 = Arrays.stream(var0).filter(XBase::isSupported).map(XMaterial::get).collect(Collectors.toSet());
         return var1::contains;
      }

      public static Predicate<Material> containsName(String var0) {
         return var1 -> var1.name().contains(var0);
      }

      public static Predicate<Material> anyOfTags(MaterialTag... var0) {
         return var1 -> {
            for (MaterialTag var5 : var0) {
               if (var5.contains(var1)) {
                  return true;
               }
            }

            return false;
         };
      }

      public static Predicate<Material> anyOf(Predicate<Material>... var0) {
         return anyOf(Arrays.asList(var0));
      }

      public static Predicate<Material> anyOf(List<Predicate<Material>> var0) {
         if (var0.isEmpty()) {
            throw new IllegalStateException();
         } else {
            return var0.size() == 1 ? (Predicate)var0.get(0) : var1 -> {
               for (Predicate var3 : var0) {
                  if (var3.test(var1)) {
                     return true;
                  }
               }

               return false;
            };
         }
      }

      public static Predicate<Material> tagOrFallback(String var0, Predicate<Material> var1) {
         MaterialTag var2 = findBukkitTag(var0);
         return var2 != null ? var2::contains : var1;
      }

      public static Predicate<Material> blockStateClassName(String var0) {
         try {
            return blockStateClass((Class<? extends BlockState>)Class.forName(var0));
         } catch (ClassNotFoundException var2) {
            return var0x -> false;
         }
      }

      public static Predicate<Material> blockStateClass(Class<? extends BlockState> var0) {
         return Version.getInfo().isAtLeast(Version.R1_18) ? var1 -> var0.isAssignableFrom(((VersionHandler18)Version.getHandler()).getBlockStateType(var1)) : var0x -> false;
      }

      private static MaterialTag findBukkitTag(String var0) {
         return Version.getInfo().isOlderThan(Version.R1_14) ? null : MaterialTag.BukkitTag.fromBukkitTag(var0);
      }
   }

   public static final class PredicateTag extends MaterialTag {
      private final Set<Material> materials;
      private final AtomicReference<Object> cachedMaterials = new AtomicReference<>();

      @Override
      public boolean contains(Material var1) {
         return this.materials.contains(var1);
      }

      private List<Material> createMaterialList() {
         return new ArrayList<>(this.materials);
      }

      public static MaterialTag fromPredicate(Predicate<Material> var0) {
         Set var1 = MaterialUtil.BY_NAME.values().stream().filter(var0).collect(Collectors.toCollection(() -> EnumSet.noneOf(Material.class)));
         return new MaterialTag.PredicateTag(ImmutableSet.copyOf(var1));
      }

      @Generated
      public PredicateTag(Set<Material> var1) {
         this.materials = var1;
      }

      @Generated
      public List<Material> getCachedMaterials() {
         Object var1 = this.cachedMaterials.get();
         if (var1 == null) {
            synchronized (this.cachedMaterials) {
               var1 = this.cachedMaterials.get();
               if (var1 == null) {
                  List var3 = this.createMaterialList();
                  var1 = var3 == null ? this.cachedMaterials : var3;
                  this.cachedMaterials.set(var1);
               }
            }
         }

         return (List<Material>)(var1 == this.cachedMaterials ? null : var1);
      }

      @Override
      public Collection<Material> getAll() {
         return this.getCachedMaterials();
      }
   }

   public static final class BukkitTag extends MaterialTag {
      private final Tag<Keyed> bukkitTag;

      @Override
      public boolean contains(Material var1) {
         return this.bukkitTag.isTagged(var1);
      }

      public Set<Material> getTagValues() {
         return (Set<Material>)(Set<?>)this.bukkitTag.getValues();
      }

      @Nullable
      public static MaterialTag fromBukkitTag(String var0) {
         try {
            return new MaterialTag.BukkitTag((Tag<Keyed>)Tag.class.getField(var0).get(null));
         } catch (Throwable var2) {
            return null;
         }
      }

      @Generated
      public BukkitTag(Tag<Keyed> var1) {
         this.bukkitTag = var1;
      }

      @Override
      public Collection<Material> getAll() {
         return this.getTagValues();
      }
   }
}
