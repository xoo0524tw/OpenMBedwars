package de.marcely.bedwars.compat.material;

import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.LazyReference;
import de.marcely.bedwars.tools.Skin;
import java.lang.reflect.Method;
import java.security.InvalidParameterException;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.nbt.value.CollectionValue;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.value.IntValue;
import de.marcely.bedwars.nbt.value.StringValue;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueType;
import de.marcely.bedwars.nms.handler.VersionHandler13;
import de.marcely.bedwars.nms.handler.VersionHandler20;
import de.marcely.bedwars.util.ColorUtil;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.V1_8PotionType;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.compat.VersionInfo;

public final class ItemStackUtil {
   private static final ItemFlag[] HIDDEN_ITEM_FLAGS;

   public static void applyDyeColor(ItemStack var0, Supplier<ItemMeta> var1, DyeColor var2) {
      Material var3 = var0.getType();
      switch (var3) {
         case LEATHER_BOOTS:
         case LEATHER_LEGGINGS:
         case LEATHER_CHESTPLATE:
         case LEATHER_HELMET:
            LeatherArmorMeta var5 = (LeatherArmorMeta)var1.get();
            var5.setColor(var2.getColor());
            return;
         default:
            MaterialDyeGroup var4 = MaterialDyeGroup.fromMaterial(var0.getType());
            if (var4 != null) {
               var4.applyToItem(var2, var0);
            }
      }
   }

   public static boolean isSimilarItem(ItemStack var0, ItemStack var1) {
      if (var0 != null && var1 != null) {
         if (var0.getType() != var1.getType()) {
            return false;
         }

         Material var2 = var0.getType();
         if (var2 == Material.AIR) {
            return true;
         }

         if (var2.getMaxDurability() == 0 && var0.getDurability() != var1.getDurability()) {
            return false;
         }

         if (Version.getInfo().getMajorVersion() <= 12 && var2 == Material.MONSTER_EGG && Version.getHandler().getSpawnEggType(var0) != Version.getHandler().getSpawnEggType(var1)) {
            return false;
         }

         ItemMeta var3 = var0.getItemMeta();
         ItemMeta var4 = var1.getItemMeta();
         return var3.hasDisplayName() != var4.hasDisplayName() ? false : !var3.hasDisplayName() || var3.getDisplayName().equals(var4.getDisplayName());
      } else {
         return false;
      }
   }

   @Nullable
   public static ItemStack parseItemStack(String var0) {
      var0 = StringUtil.remove(var0, '\n');
      int var2 = var0.indexOf(123);
      int var3 = var0.indexOf(91);
      int var4 = var0.indexOf(32, Math.max(var2, var3));
      String var5 = var0;
      if (var2 != -1 && var3 != -1) {
         if (var2 > var3) {
            var2 = -1;
         } else {
            var3 = -1;
         }
      }

      if (var2 != -1) {
         var5 = var0.substring(0, var2);
      } else if (var3 != -1) {
         var5 = var0.substring(0, var3);
      } else if (var4 != -1) {
         var5 = var0.substring(0, var4);
      }

      ItemStack var1 = parseBaseItem(StringUtil.remove(var5, ' '));
      if (var1 != null && var1.getType() != Material.AIR) {
         boolean var12 = Version.getInfo().isAtLeast(Version.R4_20);
         if (var2 >= 0) {
            String var6 = var0.substring(var2);
            var1 = applyNbt(var1, var6, var0);
         }

         int var13 = -1;
         if (var3 >= 0) {
            if (!var12) {
               Console.warn(
                  "Tried to parse components of item: \""
                     + StringUtil.truncate(var0, 30)
                     + "\". They are not being parsed as they are only supported on 1.20.5+, which you don't use."
               );
               return var1;
            }

            var13 = var0.lastIndexOf(93, var3);
            String var7 = var0.substring(var3, var13 == -1 ? var0.length() : var13 + 1);

            try {
               var1 = ((VersionHandler20)Version.getHandler()).applyItemComponents(var1, var7);
            } catch (Exception var9) {
               Console.warn("Failed to parse components of \"" + var0 + "\": " + var9.getMessage());
            }
         }

         var4 = Math.max(var4, var13);
         if (var4 != -1) {
            String var14 = var0.substring(var4).trim();
            Integer var8 = StringUtil.parseInt(var14);
            if (var8 != null) {
               var1.setAmount(var8);
            }
         }

         return var1;
      } else {
         return var1;
      }
   }

   @Nullable
   private static ItemStack parseBaseItem(String var0) {
      String[] var1 = StringUtil.split(var0, ':');
      Integer var2 = null;
      ItemStack var3 = new ItemStack(Material.STONE, 1);
      if (var1.length >= 2 && StringUtil.isInt(var1[1])) {
         var2 = Integer.parseInt(var1[1]);
      }

      Optional var4 = XMaterial.matchXMaterial(var1[0] + ":" + (var2 != null ? var2 : 0));
      if (var4.isPresent() && ((XMaterial)var4.get()).isSupported()) {
         var3.setType(MaterialUtil.toItemMaterial(((XMaterial)var4.get()).parseMaterial()));
         if (Version.getInfo().getMajorVersion() <= 12) {
            var3.setDurability(((XMaterial)var4.get()).getData());
         }
      } else {
         Material var5 = MaterialUtil.parseMaterial(var1[0]);
         if (var5 != null) {
            var3.setType(MaterialUtil.toItemMaterial(var5));
         }
      }

      if (var1.length >= 2) {
         XMaterial var8 = XMaterial.matchXMaterial(var3.getType());
         if (var8.name().endsWith("_SPAWN_EGG")) {
            var8 = XMaterial.SPIDER_SPAWN_EGG;
         } else if (var8.name().startsWith("INFESTED_")) {
            var8 = XMaterial.INFESTED_STONE;
         }

         switch (var8) {
            case POTION:
            case SPLASH_POTION:
            case LINGERING_POTION:
            case TIPPED_ARROW:
               if (var1.length >= 4) {
                  if (StringUtil.isInt(var1[2]) && StringUtil.isInt(var1[3])) {
                     int var12 = Integer.parseInt(var1[2]);
                     int var15 = Integer.parseInt(var1[3]);
                     PotionType var7 = BukkitUtil.parsePotionType(var1[1]);
                     if (var7 != null) {
                        var3 = applyPotionEffect(var3, var7, var12, var15);
                        var2 = null;
                     } else {
                        Console.warn("Error occurred during potion parsing: Unknown potion type '" + var1[1] + "'");
                     }
                  } else {
                     Console.warn("Error occurred during potion parsing: Amplifier or seconds isn't a valid number");
                  }
               } else if (StringUtil.isInt(var1[1])) {
                  if (var3.getType() == Material.POTION) {
                     var3 = applyLegacyPotionData(var3, Integer.parseInt(var1[1]));
                  } else {
                     var3.setDurability((short)Integer.valueOf(var1[1]).intValue());
                  }
               }

               if (Version.getInfo().getMajorVersion() == 8 && var1[0].equalsIgnoreCase("SPLASH_POTION") && var3.getDurability() <= 20) {
                  var3.setDurability((short)(var3.getDurability() + 16384));
               }
               break;
            case PLAYER_HEAD:
            case SKELETON_SKULL:
            case WITHER_SKELETON_SKULL:
            case ZOMBIE_HEAD:
            case CREEPER_HEAD:
            case DRAGON_HEAD:
               if (var1[1].length() >= 3) {
                  if (Version.getInfo().getMajorVersion() >= 13 && var8 != XMaterial.PLAYER_HEAD) {
                     var3.setType(MMaterial.PLAYER_HEAD_ITEM.getMaterial());
                  }

                  SkullMeta var11 = (SkullMeta)var3.getItemMeta();
                  String var14 = var1[1];
                  var3.setDurability((short)3);
                  if (var14.length() <= 16) {
                     var11.setOwner(var1[1]);
                  } else {
                     Version.getHandler().setSkullTexture(var11, var14, new UUID(var14.length(), var14.hashCode()));
                  }

                  var3.setItemMeta(var11);
               }
               break;
            case SPAWNER:
            case SPIDER_SPAWN_EGG:
            case INFESTED_STONE:
               EntityType var10 = BukkitUtil.parseEntityType(var1[1]);
               if (var10 != null) {
                  var3 = Version.getHandler().setSpawnEggType(var3, var10);
               }
               break;
            case LEATHER_HELMET:
            case LEATHER_CHESTPLATE:
            case LEATHER_LEGGINGS:
            case LEATHER_BOOTS:
               Color var9 = ColorUtil.parseHexColor(var1[1]);
               if (var9 != null) {
                  LeatherArmorMeta var6 = (LeatherArmorMeta)var3.getItemMeta();
                  var6.setColor(var9);
                  var3.setItemMeta(var6);
               }
         }

         if (var2 != null) {
            if (Version.getInfo().getMajorVersion() > 12 && var3.getType().getMaxDurability() < 1) {
               ItemStack var13 = var3.clone();
               VersionHandler13 var16 = (VersionHandler13)Version.getHandler();
               var3.setType(var16.fromLegacyMaterial(var3.getType(), (byte)var2.intValue()));
               if (var13.getItemMeta() != null && var3.getItemMeta() == null) {
                  var3 = var13;
               }
            } else {
               var3.setDurability((short)var2.intValue());
            }
         }
      }

      return var3;
   }

   public static ItemStack applyNbt(ItemStack var0, String var1) {
      return applyNbt(var0, var1, var1);
   }

   public static ItemStack applyNbt(ItemStack var0, String var1, String var2) {
      if (var0 != null && var0.getType() != Material.AIR) {
         CompoundBase var3;
         try {
            var3 = Version.getHandler().parseNbt(var1);
         } catch (InvalidParameterException var17) {
            Console.warn("Failed to parse NBT of \"" + var2 + "\": " + var17.getMessage());
            return var0;
         }

         if (var3 == null) {
            return var0;
         }

         VersionInfo var4 = Version.getInfo();
         ValueBase var5 = var3.removeAndGet("Amount");
         ValueBase var6 = var3.removeAndGet("DisplayName");
         ValueBase var7 = var3.removeAndGet("Lore");
         var0 = Version.getHandler().applyItemNbt(var0, var3);
         ItemBuilder var8 = ItemBuilder.of(var0);
         if (var5 != null && var5.getType() == ValueType.INTEGER) {
            var8.amount(var5.asInt());
         }

         if (var6 != null && var6.getType() == ValueType.STRING) {
            var8.name(ColorUtil.translateColorCodes(var6.asString()));
         }

         if (var7 != null && var7.getType() == ValueType.COLLECTION) {
            var8.lore(var7.asStringList().stream().map(var0x -> ColorUtil.translateColorCodes(var0x)).collect(Collectors.toList()));
         }

         if (Version.getInfo().isAtLeast(Version.R4_20)) {
            Version.getHandler().setCustomTag(var8.getInternalMeta(), "legacy_nbt", new StringValue(var1));
         }

         String var9;
         if (var4.getMajorVersion() >= 13) {
            var9 = "ench";
         } else {
            var9 = "Enchantments";
         }

         ValueBase var10 = var3.get(var9, ValueType.COLLECTION);
         if (var10 != null) {
            for (ValueBase var13x : var10.asList()) {
               CompoundBase var13 = (CompoundBase)var13x;
               ValueBase var14 = var13.get("id");
               ValueBase var15 = var13.get("lvl");
               if (var14 != null && var15 != null) {
                  Enchantment var16 = BukkitUtil.parseEnchantment(var14.asString());
                  if (var16 == null) {
                     Console.warn("Couldn't parse enchantment with id \"" + var14.asString() + "\" (it does not exist)");
                  } else {
                     var8.addEnchant(var16, Math.min(1, var15.asInt()), true);
                  }
               }
            }
         }

         return var8.build();
      } else {
         return var0;
      }
   }

   public static String serializeItemStack(ItemStack var0) {
      if (var0 == null) {
         return "null";
      }

      if (var0.getType() == Material.AIR) {
         return "air";
      }

      String var1 = null;
      XMaterial var2 = XMaterial.matchXMaterial(var0.getType());
      if (var2.name().endsWith("_SPAWN_EGG")) {
         var2 = XMaterial.SPIDER_SPAWN_EGG;
      } else if (var2.name().startsWith("INFESTED_")) {
         var2 = XMaterial.INFESTED_STONE;
      }

      switch (var2) {
         case POTION:
         case SPLASH_POTION:
         case LINGERING_POTION:
         case TIPPED_ARROW:
            PotionMeta var7 = (PotionMeta)var0.getItemMeta();
            if (var7.getCustomEffects().size() == 1) {
               PotionEffect var4 = (PotionEffect)var7.getCustomEffects().get(0);
               var1 = var0.getType().name().toLowerCase() + ":" + var4.getType().getName().toLowerCase() + ":" + var4.getDuration() + ":" + var4.getAmplifier();
            }
            break;
         case PLAYER_HEAD:
            if (var0.getDurability() == 3) {
               var1 = var0.getType().name().toLowerCase() + ":" + ((SkullMeta)var0.getItemMeta()).getOwner();
            }
         case SKELETON_SKULL:
         case WITHER_SKELETON_SKULL:
         case ZOMBIE_HEAD:
         case CREEPER_HEAD:
         case DRAGON_HEAD:
         default:
            break;
         case SPAWNER:
         case SPIDER_SPAWN_EGG:
         case INFESTED_STONE:
            EntityType var6 = Version.getHandler().getSpawnEggType(var0);
            if (var6 != null) {
               var1 = var0.getType().name().toLowerCase() + ":" + var6.name().toLowerCase();
            }
            break;
         case LEATHER_HELMET:
         case LEATHER_CHESTPLATE:
         case LEATHER_LEGGINGS:
         case LEATHER_BOOTS:
            LeatherArmorMeta var3 = (LeatherArmorMeta)var0.getItemMeta();
            if (!var3.getColor().equals(Bukkit.getServer().getItemFactory().getDefaultLeatherColor())) {
               var1 = var0.getType().name().toLowerCase() + ":" + ColorUtil.toHexString(var3.getColor().asRGB());
            }
      }

      if (var1 == null) {
         if (var0.getDurability() == 0 || Version.getInfo().getMajorVersion() > 12 && var0.getType().getMaxDurability() == 0) {
            var1 = var0.getType().name().toLowerCase();
         } else {
            var1 = var0.getType().name().toLowerCase() + ":" + var0.getDurability();
         }
      }

      if (Version.getInfo().isAtLeast(Version.R4_20)) {
         ItemMeta var8 = var0.getItemMeta();
         ValueBase var11 = Version.getHandler().getCustomTag(var8, "legacy_nbt");
         if (var11 != null && var11.getType() == ValueType.STRING && var0.equals(parseItemStack(var1 + " " + var11.asString()))) {
            var1 = var1 + " " + var11.asString();
         } else {
            Version.getHandler().setCustomTag(var8, "legacy_nbt", null);
            var0.setItemMeta(var8);
            String var5 = ((VersionHandler20)Version.getHandler()).getItemComponentsString(var0);
            if (var5 != null) {
               var1 = var1 + var5;
            }

            if (var0.getAmount() != 1) {
               var1 = var1 + " " + var0.getAmount();
            }
         }
      } else {
         CompoundBase var9 = Version.getHandler().getItemNbt(var0);
         if (var9 != null) {
            CompoundBase var12 = (CompoundBase)var9.get("tag", ValueType.COMPOUND);
            if (var12 != null) {
               var9 = var12;
               var12 = (CompoundBase)Version.getHandler().getItemNbt(parseBaseItem(var1)).get("tag", ValueType.COMPOUND);
               if (var12 != null) {
                  var9.removeAll(var12);
               }

               if (!var9.isEmpty()) {
                  ItemMeta var14 = var0.getItemMeta();
                  if (var0.getAmount() != 1) {
                     var9.put("Amount", new IntValue(var0.getAmount()));
                  }

                  if (var14.hasLore() && !var14.getLore().isEmpty()) {
                     var9.put("Lore", CollectionValue.fromStrings(var14.getLore()));
                     var9.removePath("display.Lore");
                  }

                  if (var14.hasDisplayName()) {
                     var9.put("DisplayName", new StringValue(var14.getDisplayName()));
                     var9.removePath("display.Name");
                  }

                  var1 = var1 + " " + Version.getHandler().nbtToString(var9);
               }
            }
         }
      }

      return var1;
   }

   public static String getDisplayName(ItemStack var0) {
      if (var0 != null && var0.getItemMeta() != null) {
         ItemMeta var1 = var0.getItemMeta();
         return var1.getDisplayName() != null ? var1.getDisplayName() : "";
      } else {
         return null;
      }
   }

   public static ItemStack createPlayerHead(Player var0, int var1) {
      ItemStack var2 = MItemStack.create(MMaterial.PLAYER_HEAD_ITEM, var1);
      Skin var3 = Service.skinFetcher.fetchSync(Either.right(var0));
      if (var3 == null) {
         return var2;
      }

      SkullMeta var4 = (SkullMeta)var2.getItemMeta();
      Version.getHandler().setSkullTexture(var4, var3.getTexture(), var0.getUniqueId());
      var2.setItemMeta(var4);
      return var2;
   }

   public static ItemStack applyLegacyPotionData(ItemStack var0, int var1) {
      V1_8PotionType var2 = V1_8PotionType.byId(var1 & 31);
      if (var2 != null && var2.toBukkit() != null) {
         int var3 = var1 >> 5 & 0xFF;
         boolean var4 = (var1 & 64) > 0;
         int var5 = var2.getDuration();
         if (var3 >= 2) {
            var5 = (int)(var5 * (0.4888F / (var3 - 1)));
         }

         if (var4) {
            var5 = (int)(var5 * 2.666F);
         }

         return applyPotionEffect(var0, var2.toBukkit(), var5, var3);
      } else {
         return var0;
      }
   }

   public static ItemStack applyPotionEffect(ItemStack var0, PotionType var1, int var2, int var3) {
      LazyReference var4 = new LazyReference(var0::getItemMeta);
      applyPotionEffect(var0, var4, var1, var2, var3);
      if (var4.isCached()) {
         var0.setItemMeta((ItemMeta)var4.get());
      }

      return var0;
   }

   public static void applyPotionEffect(ItemStack var0, Supplier<ItemMeta> var1, PotionType var2, int var3, int var4) {
      if (var2 != PotionType.WATER) {
         if (var2.isInstant()) {
            var3 = 1;
         }

         PotionMeta var5 = (PotionMeta)var1.get();
         PotionEffectType var6 = var2.getEffectType();
         var5.addCustomEffect(new PotionEffect(var6, var3, var4), true);
         if (Version.getInfo().getMajorVersion() <= 10) {
            var0.setDurability((short)var2.getDamageValue());
         } else {
            try {
               PotionMeta.class.getMethod("setColor", Color.class).invoke(var5, PotionEffectType.class.getMethod("getColor").invoke(var6));
            } catch (Exception var8) {
               var8.printStackTrace();
            }
         }
      }
   }

   public static void setUnbreakable(ItemMeta var0, boolean var1) {
      if (Version.getInfo().getMajorVersion() <= 9) {
         var0.spigot().setUnbreakable(var1);
      } else {
         try {
            Method var2 = ItemMeta.class.getMethod("setUnbreakable", boolean.class);
            var2.invoke(var0, var1);
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      }
   }

   @Deprecated
   public static ItemStack withFriendlyDescription(ItemStack var0, String var1, ChatColor var2) {
      return ItemBuilder.of(var0).friendlyDescription(var1, var2).build();
   }

   public static void setGlowing(ItemStack var0, Supplier<ItemMeta> var1) {
      setGlowing(var0, var1, true);
   }

   @Deprecated
   public static void setGlowing(ItemStack var0, Supplier<ItemMeta> var1, boolean var2) {
      Material var3 = var0.getType();
      switch (var3) {
         case POTION:
            if (var2) {
               applyPotionEffect(var0, var1, PotionType.NIGHT_VISION, 1, 0);
            }
            break;
         case GOLDEN_APPLE:
            var0.setDurability((short)(var2 ? 1 : 0));
            break;
         default:
            ItemMeta var4 = (ItemMeta)var1.get();
            if (var4 != null) {
               if (var2) {
                  var4.addEnchant(Enchantment.DURABILITY, 1, true);
                  var4.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
               } else {
                  var4.removeEnchant(Enchantment.DURABILITY);
                  var4.removeItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
               }
            }
      }
   }

   public static void hideAllFlags(ItemMeta var0) {
      var0.addItemFlags(HIDDEN_ITEM_FLAGS);
   }

   public static void setMaxStackSize99(ItemMeta var0) {
      if (Version.getInfo().isAtLeast(Version.R4_20)) {
         ((VersionHandler20)Version.getHandler()).setMaxStackSize(var0, 99);
      }
   }

   static {
      if (Version.getInfo().isOlderThan(Version.R4_21)) {
         HIDDEN_ITEM_FLAGS = Arrays.stream(ItemFlag.values())
            .filter(var0x -> var0x.name().startsWith("HIDE_"))
            .filter(var0x -> !var0x.name().equals("HIDE_DYE") && !var0x.name().equals("HIDE_ARMOR_TRIM"))
            .toArray(ItemFlag[]::new);
      } else {
         Set var0 = FastUtil.newObjectSet(
            new String[]{
               "HIDE_DYE",
               "HIDE_ARMOR_TRIM",
               "HIDE_CUSTOM_DATA",
               "HIDE_MAX_STACK_SIZE",
               "HIDE_CUSTOM_MODEL_DATA",
               "HIDE_CUSTOM_NAME",
               "HIDE_ENCHANTMENT_GLINT_OVERRIDE",
               "HIDE_ENTITY_DATA",
               "HIDE_ITEM_MODEL",
               "HIDE_ITEM_NAME",
               "HIDE_LORE",
               "HIDE_MAP_COLOR",
               "HIDE_MAP_DECORATIONS",
               "HIDE_MAP_ID",
               "HIDE_MAP_POST_PROCESSING",
               "HIDE_PROFILE",
               "HIDE_TOOLTIP_DISPLAY",
               "HIDE_TOOLTIP_STYLE",
               "HIDE_SHULKER_COLOR",
               "HIDE_PROVIDES_BANNER_PATTERNS",
               "HIDE_PROVIDES_TRIM_MATERIAL"
            }
         );
         HIDDEN_ITEM_FLAGS = Arrays.stream(ItemFlag.values()).filter(var1 -> !var0.contains(var1.name())).toArray(ItemFlag[]::new);
      }
   }
}
