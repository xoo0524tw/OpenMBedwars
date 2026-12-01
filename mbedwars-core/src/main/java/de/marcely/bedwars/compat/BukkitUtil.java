package de.marcely.bedwars.compat;

import de.marcely.bedwars.config.ConfigTypes.PlayerDisplayNameMode;
import de.marcely.bedwars.event.Events.CustomEventListener.a_;
import de.marcely.bedwars.compat.material.MaterialUtil.ArmorSlot;
import de.marcely.bedwars.api.game.specialitem.SpecialItemType;
import de.marcely.bedwars.api.hook.NicknamingHook;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XEntityType;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XSound;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.VarSound;
import de.marcely.bedwars.tools.location.XYZ;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import org.apache.commons.lang.mutable.MutableInt;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.FireworkEffect;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.WorldCreator;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Sittable;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.InvalidPluginException;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.util.Vector;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.Events;
import de.marcely.bedwars.hook.protocol.ProtocolHackHook;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.nms.handler.VersionHandler13;
import de.marcely.bedwars.nms.handler.VersionHandler17;
import de.marcely.bedwars.util.BlockUtil;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.material.MaterialUtil;

public final class BukkitUtil {
   public static int INFINITE_POTION_DURATION;
   public static EntityType ITEM_ENTITY_TYPE;
   public static EntityType TNT_ENTITY_TYPE;
   public static EntityType FIREWORK_ROCKET_ENTITY_TYPE;
   public static EntityType FISHING_BOBBER_ENTITY_TYPE;
   private static VarSound ITEM_PICKUP_SOUND;

   public static void init() {
      ITEM_ENTITY_TYPE = parseEntityType("ITEM");
      TNT_ENTITY_TYPE = parseEntityType("TNT");
      FIREWORK_ROCKET_ENTITY_TYPE = parseEntityType("FIREWORK_ROCKET");
      FISHING_BOBBER_ENTITY_TYPE = parseEntityType("FISHING_BOBBER");
      INFINITE_POTION_DURATION = Version.getInfo().getMajorVersion() >= 21 ? -1 : Integer.MAX_VALUE;
      ITEM_PICKUP_SOUND = VarSound.from(parseSound("ENTITY_ITEM_PICKUP"));
      ITEM_PICKUP_SOUND.setVolume(0.1F);
   }

   public static int countItems(ItemStack[] var0, Predicate<ItemStack> var1) {
      int var2 = 0;

      for (ItemStack var6 : var0) {
         if (var6 != null && var1.test(var6)) {
            var2 += var6.getAmount();
         }
      }

      return var2;
   }

   public static int countItems(ItemStack[] var0, Material var1) {
      return countItems(var0, var1x -> var1x.getType() == var1);
   }

   public static int countItems(ItemStack[] var0, ItemStack var1) {
      return countItems(var0, var1x -> ItemStackUtil.isSimilarItem(var1x, var1));
   }

   public static int countItems(Player var0, Material var1) {
      return countItems(getAllPlayerItems(var0), var1);
   }

   public static int giveItem(Player var0, ItemStack var1) {
      return giveItem(var0, var1, true, -1);
   }

   public static int giveItem(Player var0, ItemStack var1, boolean var2) {
      return giveItem(var0, var1, var2, -1);
   }

   public static int giveItem(Player var0, ItemStack var1, boolean var2, int var3) {
      if (var1.getAmount() > 0 && var1.getType() != Material.AIR) {
         PlayerInventory var4 = var0.getInventory();
         ItemStack[] var5 = new ItemStack[36];
         int var6 = var1.getAmount();
         if (var3 >= 0) {
            ItemStack var7 = var4.getItem(var3);
            if (var7 == null || var7.getType() == Material.AIR) {
               int var13 = Math.min(var6, var1.getMaxStackSize());
               ItemStack var9 = var1.clone();
               var9.setAmount(var13);
               var4.setItem(var3, var9);
               var6 -= var13;
               if (var6 <= 0) {
                  return 0;
               }
            } else if (var1.isSimilar(var7)) {
               int var8 = Math.min(var6, var7.getMaxStackSize() - var7.getAmount());
               if (var8 > 0) {
                  var7.setAmount(var7.getAmount() + var8);
                  var4.setItem(var3, var7);
                  var6 -= var8;
                  if (var6 <= 0) {
                     return 0;
                  }
               }
            }
         }

         for (int var10 = 0; var10 < var5.length; var10++) {
            ItemStack var14 = var5[var10] = var4.getItem(var10);
            if (var1.isSimilar(var14)) {
               int var16 = Math.min(var6, var14.getMaxStackSize() - var14.getAmount());
               if (var16 > 0) {
                  var14.setAmount(var14.getAmount() + var16);
                  var4.setItem(var10, var14);
                  var6 -= var16;
                  if (var6 <= 0) {
                     return 0;
                  }
               }
            }
         }

         for (int var11 = 0; var11 < var5.length; var11++) {
            ItemStack var15 = var5[var11];
            if (var15 == null || var15.getType() == Material.AIR) {
               int var17 = Math.min(var6, var1.getMaxStackSize());
               (var5[var11] = var1.clone()).setAmount(var17);
               var4.setItem(var11, var5[var11]);
               var6 -= var17;
               if (var6 <= 0) {
                  return 0;
               }
            }
         }

         if (!var2) {
            return var6;
         }

         ItemStack var12 = var1.clone();
         var12.setAmount(var6);
         var0.getWorld().dropItem(var0.getLocation(), var12);
         return 0;
      } else {
         return 0;
      }
   }

   public static int takeItems(Player var0, Predicate<ItemStack> var1, int var2) {
      PlayerInventory var3 = var0.getInventory();
      ItemStack var4 = var0.getItemOnCursor();
      if (var4 != null && var1.test(var4)) {
         int var5 = Math.min(var2, var4.getAmount());
         if (var5 >= var4.getAmount()) {
            var4 = null;
         } else {
            var4.setAmount(var4.getAmount() - var5);
         }

         var0.setItemOnCursor(var4);
         var2 -= var5;
         if (var2 == 0) {
            return 0;
         }
      }

      for (int var8 = 0; var8 < var3.getSize(); var8++) {
         ItemStack var6 = var3.getItem(var8);
         if (var6 != null && var1.test(var6)) {
            int var7 = var6.getAmount();
            if (var2 < var7) {
               var6.setAmount(var7 - var2);
               var3.setItem(var8, var6);
               return 0;
            }

            var2 -= var7;
            var3.setItem(var8, null);
         }
      }

      return var2;
   }

   public static int takeItems(Player var0, Material var1, int var2) {
      return takeItems(var0, var1x -> var1x.getType() == var1, var2);
   }

   public static int takeItems(Player var0, ItemStack var1, int var2) {
      return takeItems(var0, var1x -> ItemStackUtil.isSimilarItem(var1x, var1), var2);
   }

   public static int takeItems(ItemStack[] var0, ItemStack var1, int var2) {
      for (int var3 = 0; var3 < var0.length; var3++) {
         ItemStack var4 = var0[var3];
         if (ItemStackUtil.isSimilarItem(var4, var1)) {
            int var5 = var4.getAmount();
            if (var2 < var5) {
               var4.setAmount(var5 - var2);
               var0[var3] = var4;
               return 0;
            }

            var2 -= var5;
            var0[var3] = null;
         }
      }

      return var2;
   }

   public static boolean hasSpaceForItems(Player var0, Iterator<ItemStack> var1) {
      byte var2 = 36;
      PlayerInventory var3 = var0.getInventory();
      ItemStack[] var4 = new ItemStack[36];
      MutableInt var5 = new MutableInt();
      MutableInt var6 = new MutableInt();
      Function<Integer, ItemStack> var7 = var4x -> {
         if (var4x <= var6.intValue()) {
            return var4[var4x];
         }

         ItemStack var5x = var3.getItem(var4x);
         if (var5x == null || var5x.getType() == Material.AIR) {
            var5.increment();
         }

         var6.setValue(var4x);
         return var4[var4x] = var5x;
      };

      while (var1.hasNext()) {
         ItemStack var8 = (ItemStack)var1.next();
         int var9 = var8.getAmount();

         for (int var10 = 0; var10 < 36; var10++) {
            ItemStack var11 = (ItemStack)var7.apply(var10);
            if (var11 != null && var8.isSimilar(var11)) {
               int var12 = Math.min(var9, var11.getMaxStackSize() - var11.getAmount());
               if (var12 > 0) {
                  var9 -= var12;
               }
            }
         }

         if (var9 > 0) {
            int var13 = (int)Math.ceil((double)var9 / var8.getMaxStackSize());
            if (var5.intValue() < var13) {
               return false;
            }

            var5.subtract(var13);
         }
      }

      return true;
   }

   public static ItemStack[] getAllPlayerItems(Player var0) {
      PlayerInventory var1 = var0.getInventory();
      ItemStack[] var2 = var1.getContents();
      ItemStack[] var3 = Version.getInfo().getMajorVersion() == 8 ? var1.getArmorContents() : null;
      ItemStack var4 = var0.getItemOnCursor();
      int var5 = var2.length;
      if (var3 != null) {
         var5 += var3.length;
      }

      if (var4 != null) {
         var5++;
      }

      ItemStack[] var6 = new ItemStack[var5];
      System.arraycopy(var2, 0, var6, 0, var2.length);
      if (var3 != null) {
         System.arraycopy(var3, 0, var6, var2.length, var3.length);
      }

      if (var4 != null) {
         var6[var6.length - 1] = var4;
      }

      return var6;
   }

   public static List<Player> getNearbyPlayers(Location var0, double var1) {
      return getNearbyPlayers(var0, var1, 0.0);
   }

   public static List<Player> getNearbyPlayers(Location var0, double var1, double var3) {
      int var5 = Bukkit.getOnlinePlayers().size();
      if (var5 == 0) {
         return Collections.emptyList();
      }

      ArrayList var6 = new ArrayList(Math.min(8, var5));
      double var7 = var1 * var1;
      double var9 = var3 * var3;
      if (Bukkit.isPrimaryThread()) {
         for (Player var12 : var0.getWorld().getPlayers()) {
            double var13 = var12.getLocation().distanceSquared(var0);
            if (var13 <= var7 && var13 >= var9) {
               var6.add(var12);
            }
         }
      } else {
         for (Player var17 : Bukkit.getOnlinePlayers()) {
            Location var18 = var17.getLocation();
            if (var18.getWorld() == var0.getWorld()) {
               double var14 = var18.distanceSquared(var0);
               if (var14 <= var7 && var14 >= var9) {
                  var6.add(var17);
               }
            }
         }
      }

      return var6;
   }

   @Nullable
   public static Block getTargetBlock(Player var0) {
      return getTargetBlock(var0, 5);
   }

   @Nullable
   public static Block getTargetBlock(Player var0, int var1) {
      Block var2 = var0.getTargetBlock((Set)null, var1);
      return var2.isEmpty() ? null : var2;
   }

   @Nullable
   public static Pair<BlockFace, Vector> raycastBlockFace(Player var0, Block var1) {
      Location var2 = var0.getEyeLocation();
      Vector var3 = var2.toVector();
      Vector var4 = var2.getDirection().normalize();
      BlockFace[] var5 = new BlockFace[]{BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST};
      double var6 = Double.MAX_VALUE;
      BlockFace var8 = null;
      Vector var9 = null;

      for (BlockFace var13 : var5) {
         Vector var14 = new Vector(var13.getModX(), var13.getModY(), var13.getModZ());
         if (var14.dot(var4) != 0.0) {
            Vector var15 = new Vector(
               var1.getX() + 0.5 + var13.getModX() * 0.5, var1.getY() + 0.5 + var13.getModY() * 0.5, var1.getZ() + 0.5 + var13.getModZ() * 0.5
            );
            double var16 = (var14.dot(var15) - var14.dot(var3)) / var14.dot(var4);
            Vector var18 = var3.clone().add(var4.clone().multiply(var16));
            if (!(Math.abs(var18.getX() - var15.getX()) > 0.5)
               && !(Math.abs(var18.getY() - var15.getY()) > 0.5)
               && !(Math.abs(var18.getZ() - var15.getZ()) > 0.5)
               && !(var16 > var6)) {
               var6 = var16;
               var8 = var13;
               var9 = var18;
            }
         }
      }

      return var8 == null ? null : new Pair(var8, var9);
   }

   public static <T> T matchEnumOrValue(String var0, T[] var1, Function<T, String> var2) {
      var0 = var0.replaceAll("[_-]|\\s+", "").toUpperCase(Locale.ENGLISH);

      for (T var6 : var1) {
         if (var6 != null && StringUtil.remove(var2.apply(var6), '_').equals(var0)) {
            return var6;
         }
      }

      return null;
   }

   @Deprecated
   @Nullable
   public static PotionEffectType parsePotionEffectType(String var0) {
      Validate.notNull(var0, "name");
      if (StringUtil.isInt(var0)) {
         int var1 = Integer.parseInt(var0);

         for (PotionEffectType var5 : PotionEffectType.values()) {
            if (var5 != null && var5.getId() == var1) {
               return var5;
            }
         }
      }

      PotionEffectType var6 = matchEnumOrValue(var0, PotionEffectType.values(), var0x -> var0x.getName().toUpperCase(Locale.ENGLISH));
      return var6 != null ? var6 : null;
   }

   @Nullable
   public static PotionType parsePotionType(String var0) {
      Validate.notNull(var0, "name");
      if (StringUtil.isInt(var0)) {
         int var1 = Integer.parseInt(var0);

         for (PotionType var5 : PotionType.values()) {
            if (var5 != null && var5.getEffectType() != null && var5.getEffectType().getId() == var1) {
               return var5;
            }
         }
      }

      PotionType var6 = matchEnumOrValue(var0, PotionType.values(), Enum::name);
      if (var6 != null) {
         return var6;
      }

      if (StringUtil.remove(var0, '_').equalsIgnoreCase("instanthealth")) {
         return PotionType.INSTANT_HEAL;
      }

      PotionEffectType var7 = parsePotionEffectType(var0);
      return var7 != null ? PotionType.getByEffect(var7) : null;
   }

   @Nullable
   public static GameMode parseGameMode(String var0) {
      return matchEnumOrValue(var0, GameMode.values(), Enum::name);
   }

   @Nullable
   public static Sound parseSound(String var0) {
      var0 = var0.toUpperCase(Locale.ENGLISH);
      Optional var1 = XSound.of(var0);
      if (var1.isPresent() && ((XSound)var1.get()).isSupported()) {
         return (Sound)((XSound)var1.get()).get();
      }

      if (Version.getInfo().isOlderThan(Version.R1_17)) {
         Sound var4 = matchEnumOrValue(var0, Sound.values(), Enum::name);
         if (var4 != null) {
            return var4;
         }
      } else {
         Sound var5 = Version.getHandler().getSound(var0);
         if (var5 != null) {
            return var5;
         }
      }

      switch (var0) {
         case "ITEM_FIRECHARGE_USE":
            return parseSound("GHAST_FIREBALL");
         case "BLOCK_LAVA_EXTINGUISH":
            return parseSound("FIZZ");
         case "BLOCK_SLIME_BREAK":
            return parseSound("SLIME_WALK2");
         case "BLOCK_NOTE_BELL":
            return parseSound("NOTE_PLING");
         case "ENTITY_PLAYER_DEATH":
            return parseSound("HURT_FLESH");
         case "ENTITY_ARMOR_STAND_HIT":
            return parseSound("HORSE_WOOD");
         case "ENTITY_ARMORSTAND_BREAK":
         case "ENTITY_ARMOR_STAND_BREAK":
            return parseSound("ZOMBIE_WOOD");
         case "ENTITY_DRAGON_FIREBALL_EXPLODE":
            return parseSound("EXPLODE");
         default:
            return null;
      }
   }

   @Nullable
   public static Enchantment parseEnchantment(String var0) {
      Enchantment var1 = getByNamespacedKey(Enchantment.class, "getByKey", var0);
      if (var1 != null) {
         return var1;
      }

      var0 = StringUtil.replaceFirst(var0, "minecraft:", "");
      LegacyEnchantment var3 = LegacyEnchantment.parse(var0);
      if (var3 != null) {
         return var3.toBukkit();
      }

      var1 = Enchantment.getByName(var0);
      return var1 != null ? var1 : null;
   }

   @Nullable
   public static EntityType parseEntityType(String var0) {
      if (Version.getInfo().isAtLeast(Version.R1_14)) {
         String[] var1 = StringUtil.split(var0.toLowerCase(Locale.ENGLISH), ':');
         if (var1.length <= 2) {
            EntityType var2 = (EntityType)Registry.ENTITY_TYPE.get(new NamespacedKey(var1.length == 1 ? "minecraft" : var1[0], var1[var1.length - 1]));
            if (var2 != null) {
               return var2;
            }
         }
      }

      Optional var3 = XEntityType.of(var0);
      if (var3.isPresent()) {
         return ((XEntityType)var3.get()).get();
      }

      EntityType var4 = matchEnumOrValue(var0, EntityType.values(), Enum::name);
      return var4 != null ? var4 : null;
   }

   @Nullable
   public static Effect parseEffect(String var0) {
      return matchEnumOrValue(var0, Effect.values(), Enum::name);
   }

   @Nullable
   public static Environment parseEnvironment(String var0) {
      return matchEnumOrValue(var0, Environment.values(), Enum::name);
   }

   @Nullable
   public static EventPriority parseEventPriority(String var0) {
      return matchEnumOrValue(var0, EventPriority.values(), Enum::name);
   }

   @Nullable
   public static Player getPlayerByRealName(String var0) {
      Player var1 = Bukkit.getPlayerExact(var0);
      if (var1 != null) {
         return var1;
      } else if (!de.marcely.bedwars.core.Registry.NICKNAMING_HOOK.isEmpty()) {
         String var2 = var0.toLowerCase(Locale.ENGLISH);
         return Bukkit.getOnlinePlayers().stream().filter(var1x -> var2.equals(getRealName(var1x).toLowerCase(Locale.ENGLISH))).findAny().orElse(null);
      } else {
         return null;
      }
   }

   public static String getRealName(Player var0) {
      for (NicknamingHook var2 : de.marcely.bedwars.core.Registry.NICKNAMING_HOOK.getKeys()) {
         String var3 = var2.getRealName(var0);
         if (var3 != null) {
            return var3;
         }
      }

      return var0.getName();
   }

   public static String getPlayerDisplayName(Player var0) {
      PlayerDisplayNameMode var1 = ConfigValue.players_public_displayed_name;
      if (var1 == null) {
         var1 = PlayerDisplayNameMode.AUTO;
      }

      switch (var1) {
         case DISPLAY_NAME:
            return var0.getDisplayName();
         case REAL_NAME:
            return var0.getName();
         case AUTO:
            Iterator var2 = de.marcely.bedwars.core.Registry.NICKNAMING_HOOK.getKeys().iterator();
            if (var2.hasNext()) {
               NicknamingHook var3 = (NicknamingHook)var2.next();
               String var4 = var3.getNickname(var0);
               if (var4 != null) {
                  return var4;
               }

               return var0.getName();
            }
         default:
            return var0.getName();
      }
   }

   public static Location findSafeLocation(Location var0) {
      Location var1 = null;
      int var2 = 0;

      while ((var1 = findSafeLocationInRadius(var0, var2)) == null) {
         var2++;
      }

      return var1;
   }

   private static Location findSafeLocationInRadius(Location var0, int var1) {
      if (isSafeLocation(var0)) {
         return var0;
      }

      int var2 = 0;

      for (int var3 = -var1; var3 < var1; var3++) {
         for (int var4 = -var1; var4 < var1; var4++) {
            for (int var5 = -var1; var5 < var1 - 1; var5++) {
               Location var6 = var0.clone().add(var3, var5, var4);
               if (isSafeLocation(var6)) {
                  return var6;
               }

               if (var2++ == 50) {
                  return var0;
               }
            }
         }
      }

      return null;
   }

   public static boolean equipArmor(Player var0, ItemStack var1) {
      return equipArmor(var0.getInventory(), var1, true);
   }

   public static boolean equipArmor(Player var0, ItemStack var1, boolean var2) {
      return equipArmor(var0.getInventory(), var1, var2);
   }

   public static boolean equipArmor(PlayerInventory var0, ItemStack var1, boolean var2) {
      ArmorSlot var3 = ArmorSlot.fromItemStack(var1);
      return var3 == null ? false : setArmorSlot(var0, var1, var3, var2);
   }

   public static void clearArmorSlot(PlayerInventory var0, ItemStack var1) {
      ArmorSlot var2 = ArmorSlot.fromItemStack(var1);
      if (var2 != null) {
         setArmorSlot(var0, null, var2, true);
      }
   }

   public static boolean setArmorSlot(PlayerInventory var0, @Nullable ItemStack var1, ArmorSlot var2, boolean var3) {
      switch (var2) {
         case HELMET:
            if (!var3 && var0.getHelmet() != null) {
               return false;
            }

            var0.setHelmet(var1);
            break;
         case CHESTPLATE:
            if (!var3 && var0.getChestplate() != null) {
               return false;
            }

            var0.setChestplate(var1);
            break;
         case LEGGINGS:
            if (!var3 && var0.getLeggings() != null) {
               return false;
            }

            var0.setLeggings(var1);
            break;
         case BOOTS:
            if (!var3 && var0.getBoots() != null) {
               return false;
            }

            var0.setBoots(var1);
      }

      return true;
   }

   public static void setClampedVelocity(Entity var0, Vector var1) {
      double var2 = 4.0;
      if (var1.getX() > 4.0) {
         var1.setX(4.0);
      } else if (var1.getX() < -4.0) {
         var1.setX(-4.0);
      }

      if (var1.getY() > 4.0) {
         var1.setY(4.0);
      } else if (var1.getY() < -4.0) {
         var1.setY(-4.0);
      }

      if (var1.getZ() > 4.0) {
         var1.setZ(4.0);
      } else if (var1.getZ() < -4.0) {
         var1.setZ(-4.0);
      }

      var0.setVelocity(var1);
   }

   public static boolean isSittable(Entity var0) {
      if (Version.getInfo().getMajorVersion() >= 12) {
         return var0 instanceof Sittable;
      }

      EntityType var1 = var0.getType();
      return var1 == EntityType.WOLF || var1 == EntityType.OCELOT;
   }

   public static Version getPlayerVersion(Player var0) {
      for (ProtocolHackHook var2 : Service.hookManager.getHooks(ProtocolHackHook.class)) {
         Version var3 = var2.getPlayerVersion(var0);
         if (var3 != null) {
            return var3;
         }
      }

      return Version.getInfo().getVersion();
   }

   public static boolean tryLoadWorld(WorldCreator var0) {
      try {
         String var1 = var0.name();
         if (Bukkit.getWorld(var1) != null) {
            return false;
         }

         File var2 = new File(Bukkit.getWorldContainer(), var1);
         if (var2.exists() && var2.isDirectory()) {
            World var3 = null;

            try {
               var3 = createWorld(var0);
            } catch (Exception var5) {
               Console.warn("An error occurred while loading the world '" + var1 + "' (0x2)");
               var5.printStackTrace();
            }

            return var3 != null;
         }
      } catch (Exception var6) {
         var6.printStackTrace();
      }

      return false;
   }

   public static boolean isDefaultWorld(World var0) {
      String var1 = Version.getHandler().getServerProperty("level-name");
      if (var1 == null) {
         var1 = "world";
      }

      String var2 = var0.getName();
      return var2.equals(var1) || Bukkit.getAllowNether() && var2.equals(var1 + "_nether") || Bukkit.getAllowEnd() && var2.equals(var1 + "_the_end");
   }

   public static World getMainWorld() {
      return Bukkit.getWorld(Version.getHandler().getServerProperty("level-name"));
   }

   public static void resetPlayer(Player var0) {
      PlayerInventory var1 = var0.getInventory();
      var1.setContents(new ItemStack[var1.getSize()]);
      var1.setArmorContents(new ItemStack[4]);
      var0.setItemOnCursor(null);
      var0.setGameMode(GameMode.SURVIVAL);
      var0.setMaxHealth(20.0);
      var0.setHealth(var0.getMaxHealth());
      var0.setFoodLevel(20);
      var0.setLevel(0);
      var0.setExp(0.0F);
      var0.setFireTicks(0);
      var0.setFallDistance(0.0F);
      var0.setWalkSpeed(0.2F);
      var0.setFlySpeed(0.2F);
      var0.setExhaustion(0.0F);
      var0.setSaturation(5.0F);
      var0.eject();
      var0.leaveVehicle();
      var0.setVelocity(new Vector());

      for (PotionEffect var3 : var0.getActivePotionEffects()) {
         var0.removePotionEffect(var3.getType());
      }
   }

   public static boolean isWorldLoaded(World var0) {
      return var0.equals(Bukkit.getWorld(var0.getUID()));
   }

   public static boolean isWorldLoaded(Location var0) {
      return Version.getHandler().isWorldLoaded(var0);
   }

   public static FireworkEffect randomFireworkEffect() {
      ThreadLocalRandom var0 = ThreadLocalRandom.current();
      return FireworkEffect.builder()
         .flicker(var0.nextBoolean())
         .with((Type)Util.randomElement(Type.values()))
         .withColor(Color.fromRGB(var0.nextInt(255), var0.nextInt(255), var0.nextInt(255)))
         .withFade(Color.fromRGB(var0.nextInt(255), var0.nextInt(255), var0.nextInt(255)))
         .withTrail()
         .build();
   }

   public static List<Location> getCircleLocations(Location var0, double var1, int var3) {
      double var4 = (Math.PI * 2) / var3;
      ArrayList var6 = new ArrayList();

      for (int var7 = 0; var7 < var3; var7++) {
         double var8 = var7 * var4;
         var6.add(new Location(var0.getWorld(), var0.getX() + var1 * Math.cos(var8), var0.getY(), var0.getZ() + var1 * Math.sin(var8)));
      }

      return var6;
   }

   private static boolean isSafeLocation(Location var0) {
      return BlockUtil.isTransparent(var0.getBlock())
         && BlockUtil.isTransparent(var0.clone().add(0.0, 1.0, 0.0).getBlock())
         && var0.clone().add(0.0, -1.0, 0.0).getBlock().getType().isSolid();
   }

   public static void updateTabVisibility(Player var0, Arena var1, boolean var2, boolean var3) {
      if (ConfigValue.tab_removenonplayers || ConfigValue.tab_removeplayers) {
         for (Player var5 : Bukkit.getOnlinePlayers()) {
            if (var5 != var0) {
               boolean var6 = var1.getPlayersHandler().contains(var5);
               boolean var7 = var1.getSpectators().contains(var5);
               boolean var8 = Service.arenasContainer.isPlaying(var5) || Service.spectatorsContainer.isSpectating(var5);
               if (!var3) {
                  if (ConfigValue.tab_removenonplayers) {
                     Version.getHandler().showPlayer(var0, var5);
                     if (var8) {
                        Version.getHandler().hidePlayer(var5, var0);
                     }
                  }

                  if (ConfigValue.tab_removeplayers) {
                     if (!var8) {
                        Version.getHandler().showPlayer(var5, var0);
                     } else {
                        Version.getHandler().hidePlayer(var0, var5);
                     }
                  }
               } else {
                  if (var6 || var7) {
                     if (var6) {
                        Version.getHandler().showPlayer(var0, var5);
                     }

                     if (!var2) {
                        Version.getHandler().showPlayer(var5, var0);
                     }
                  }

                  if (ConfigValue.tab_removeplayers && (var2 || !var6 && !var7)) {
                     Version.getHandler().hidePlayer(var5, var0);
                  }

                  if (ConfigValue.tab_removenonplayers && !var6) {
                     Version.getHandler().hidePlayer(var0, var5);
                  }
               }
            }
         }
      }
   }

   public static void showToActivePlayers(Player var0) {
      if (ConfigValue.tab_removenonplayers) {
         for (Player var2 : Service.arenasContainer.getPlayingPlayers()) {
            Version.getHandler().hidePlayer(var2, var0);
         }

         for (Player var6 : Service.spectatorsContainer.getSpectatingPlayers()) {
            Version.getHandler().hidePlayer(var6, var0);
         }
      }

      if (ConfigValue.tab_removeplayers) {
         for (Player var7 : Service.arenasContainer.getPlayingPlayers()) {
            Version.getHandler().hidePlayer(var0, var7);
         }

         for (Player var8 : Service.spectatorsContainer.getSpectatingPlayers()) {
            Version.getHandler().hidePlayer(var0, var8);
         }
      }
   }

   public static boolean canBreakBlock(Material var0, Material var1) {
      if (ConfigValue.placeableblock_whitelist_enabled
         && !ConfigValue.placeableblock_whitelist.contains(var1)
         && (var0 == var1 || !ConfigValue.placeableblock_whitelist.contains(var0))) {
         if (de.marcely.bedwars.core.Registry.SHOP_PRODUCTS_BY_MATERIAL.containsKey(var1)) {
            return true;
         }

         if (var0 == MaterialUtil.toBlockMaterial(SpecialItemType.TRAP.getItem().getItemStack().getType())) {
            return true;
         }

         if (ConfigValue.destroyable_fire && var0 == Material.FIRE) {
            return true;
         }

         if (var0.name().equals("WET_SPONGE")) {
            return true;
         }

         if (ConfigValue.giveitems_on_enabled) {
            for (ItemStack var3 : ConfigValue.giveitems_on_roundstart) {
               if (var3.getType() == var1) {
                  return true;
               }
            }

            for (ItemStack var5 : ConfigValue.giveitems_on_respawn) {
               if (var5.getType() == var1) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public static boolean isLocalLobbyEnabled() {
      return !ConfigValue.autojoin_enabled || ConfigValue.autojoin_way != de.marcely.bedwars.config.ConfigTypes.KickBehaviour.BungeeCord;
   }

   public static int getMinHeight(World var0) {
      return Version.getInfo().getMajorVersion() >= 17 ? ((VersionHandler17)Version.getHandler()).getMinHeight(var0) : 0;
   }

   public static int getMaxHeight(World var0) {
      return Version.getInfo().getMajorVersion() >= 17 ? ((VersionHandler17)Version.getHandler()).getMaxHeight(var0) : 255;
   }

   public static boolean hasPlaceholders(ItemMeta var0) {
      if (var0 == null) {
         return false;
      }

      if (var0.hasDisplayName() && StringUtil.countChar(var0.getDisplayName(), '%') >= 2) {
         return true;
      }

      if (var0.hasLore()) {
         for (String var2 : var0.getLore()) {
            if (StringUtil.countChar(var2, '%') >= 2) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean hasPlaceholders(ItemStack var0) {
      return hasPlaceholders(var0.getItemMeta());
   }

   public static ItemStack replacePlaceholders(ItemStack var0, Player var1) {
      ItemBuilder var2 = ItemBuilder.of(var0);
      if (var2.hasName()) {
         var2.name(Helper.get().replacePAPIPlaceholders(var2.name(), var1));
      }

      if (var2.hasLore()) {
         var2.computeLoreComponents(var1x -> Helper.get().replacePAPIPlaceholders(var1x, var1));
      }

      return var2.build();
   }

   public static void getBlockAsync(World var0, XYZ var1, Consumer<Block> var2) {
      getBlockAsync(var0, var1.getBlockX(), var1.getBlockY(), var1.getBlockZ(), var2);
   }

   public static void getBlockAsync(World var0, int var1, int var2, int var3, Consumer<Block> var4) {
      getChunkAsync(var0, var1 >> 4, var3 >> 4, var4x -> var4.accept(var4x.getBlock(Math.floorMod(var1, 16), var2, Math.floorMod(var3, 16))));
   }

   public static void getChunkAsync(World var0, int var1, int var2, Consumer<Chunk> var3) {
      if (!Version.getInfo().isPaper()) {
         var3.accept(var0.getChunkAt(var1, var2));
      } else {
         Version.getInfo().getPaperHandler().getChunkAtAsync(var0, var1, var2, var3);
      }
   }

   @Nullable
   public static World getWorldByFolder(File var0) {
      for (World var2 : Bukkit.getWorlds()) {
         File var3 = var2.getWorldFolder();
         if (var3.equals(var0) || var0.toPath().startsWith(var3.toPath())) {
            return var2;
         }
      }

      return null;
   }

   public static Plugin loadPlugin(File var0) { try {
      try {
         Plugin var1 = Bukkit.getPluginManager().loadPlugin(var0);
         if (var1 == null) {
            throw new InvalidPluginException("Failed to load plugin due to broken plugin file");
         } else {
            return var1;
         }
      } catch (InvalidPluginException var3) {
         String var2 = var3.getMessage();
         if (var2 != null) {
            if (var2.equals("Plugin didn't load any plugin providers?")) {
               Console.warnBoxed(
                  "THE FOLLOWING ERROR IS NOT CAUSED BY MBEDWARS\nThis is due to a bug caused by PaperMC.\nTry to update the latest version. If they haven't fixed it yet or it is not an option, try to move the file \""
                     + var0.getAbsolutePath()
                     + "\" into your plugins folder and restart the server.\nBump https://github.com/PaperMC/Paper/issues/8971 if you want it to be fixed as well."
               );
            } else if (var2.contains("Unknown/missing dependency plugins:") && var2.contains("MBedwars")) {
               Console.warnBoxed(
                  "THE FOLLOWING ERROR IS NOT CAUSED BY MBEDWARS\nThis is due to a bug caused by PaperMC.\nTry to update the latest version. If they haven't fixed it yet or it is not an option, try to move the file \""
                     + var0.getAbsolutePath()
                     + "\" into your plugins folder and restart the server.\nSend them this error if you are equally as annoyed as I am."
               );
            }
         }

         throw var3;
      }
    } catch (Throwable _st) { throw BukkitUtil._sneakyThrow(_st); } }

   public static void copyWorldBorder(WorldBorder var0, WorldBorder var1) {
      var1.setCenter(var0.getCenter());
      var1.setSize(var0.getSize());
      var1.setWarningDistance(var0.getWarningDistance());
      var1.setWarningTime(var0.getWarningTime());
      var1.setDamageAmount(var0.getDamageAmount());
      var1.setDamageBuffer(var0.getDamageBuffer());
   }

   public static void copyGameRules(World var0, World var1) {
      if (Version.getInfo().isAtLeast(Version.R1_13)) {
         ((VersionHandler13)Version.getHandler()).copyGameRules(var0, var1);
      } else {
         for (String var5 : var0.getGameRules()) {
            var1.setGameRuleValue(var5, var0.getGameRuleValue(var5));
         }
      }
   }

   public static void copyWorldProperties(World var0, World var1) {
      copyWorldBorder(var0.getWorldBorder(), var1.getWorldBorder());
      copyGameRules(var0, var1);
      var1.setDifficulty(var0.getDifficulty());
      var1.setTime(var0.getTime());
      var1.setFullTime(var0.getFullTime());
      var1.setStorm(var0.hasStorm());
      var1.setThundering(var0.isThundering());
      var1.setWeatherDuration(var0.getWeatherDuration());
      var1.setThunderDuration(var0.getThunderDuration());
      var1.setPVP(var0.getPVP());
      var1.setSpawnFlags(var0.getAllowMonsters(), var0.getAllowAnimals());
      var1.setSpawnLocation(var0.getSpawnLocation().getBlockX(), var0.getSpawnLocation().getBlockY(), var0.getSpawnLocation().getBlockZ());
      var1.setAmbientSpawnLimit(var0.getAmbientSpawnLimit());
      var1.setAnimalSpawnLimit(var0.getAnimalSpawnLimit());
      var1.setWaterAnimalSpawnLimit(var0.getWaterAnimalSpawnLimit());
   }

   @Nullable
   public static <T> T getByNamespacedKey(Class<T> var0, String var1, String var2) {
      if (Version.getInfo().getMajorVersion() < 13) {
         return null;
      }

      try {
         String[] var3 = StringUtil.split(var2, ':');
         String var4 = (var3.length == 1 ? "minecraft" : var3[0]).toLowerCase(Locale.ENGLISH);
         String var5 = var3[var3.length == 1 ? 0 : 1].toLowerCase(Locale.ENGLISH);
         NamespacedKey var6 = new NamespacedKey(var4, var5);
         return (T)var0.getMethod(var1, NamespacedKey.class).invoke(null, var6);
      } catch (IllegalArgumentException var7) {
         return null;
      } catch (Exception var8) {
         var8.printStackTrace();
         return null;
      }
   }

   public static Location floorLocation(Location var0) {
      var0.setX(var0.getBlockX());
      var0.setY(var0.getBlockY());
      var0.setZ(var0.getBlockZ());
      return var0;
   }

   public static void sendTitle(Player var0, String var1, String var2, int var3, int var4, int var5) {
      if (ConfigValue.title_inchat) {
         if (!var1.isEmpty()) {
            var0.sendMessage(var1);
         }

         if (!var2.isEmpty()) {
            var0.sendMessage(var2);
         }
      } else {
         Version.getHandler().sendTitle(var0, var1, var2, var3, var4, var5);
      }
   }

   public static void sendTitle(Player var0, String var1, String var2) {
      sendTitle(var0, var1, var2, 20, 100, 20);
   }

   public static void sendTitle(Player var0, @Nullable Message var1, @Nullable Message var2) {
      sendTitle(var0, var1, var2, 20, 100, 20);
   }

   public static void sendTitle(Player var0, @Nullable Message var1, @Nullable Message var2, int var3, int var4, int var5) {
      sendTitle(var0, var1 != null ? var1.done(var0) : "", var2 != null ? var2.done(var0) : "", var3, var4, var5);
   }

   @Nullable
   public static Either<Player, UUID> resolvePlayerOwner(Entity var0) {
      if (var0.getType() == EntityType.PLAYER) {
         return Either.left((Player)var0);
      }

      if (var0 instanceof Projectile) {
         Projectile var1 = (Projectile)var0;
         if (var1.getShooter() instanceof Player) {
            return Either.left((Player)var1.getShooter());
         }
      }

      UUID var3 = Util.getCompanionOwner(var0);
      if (var3 != null) {
         Player var2 = Bukkit.getPlayer(var3);
         return var2 != null ? Either.left(var2) : Either.right(var3);
      } else {
         return null;
      }
   }

   public static boolean hasOpenCustomInventory(Player var0) {
      InventoryType var1 = var0.getOpenInventory().getType();
      return var1 != InventoryType.CRAFTING && var1 != InventoryType.CREATIVE;
   }

   public static boolean hasRegisteredListeners(HandlerList var0) {
      return var0.getRegisteredListeners().length != 0;
   }

   public static World createWorld(WorldCreator var0) {
      World var1 = Bukkit.createWorld(var0);
      if (Version.getInfo().isPaper() && Version.getInfo().isNewerThan(Version.R1_21)) {
         Events.dispatchEvent(a_.WORLD_LOAD, new WorldLoadEvent(var1));
      }

      return var1;
   }

   public static void playPickupSound(Player var0) {
      ITEM_PICKUP_SOUND.setPitch(ThreadLocalRandom.current().nextFloat() * 1.4F + 1.3F);
      ITEM_PICKUP_SOUND.play(var0);
   }

   public static void playPickupSound(Location var0) {
      ITEM_PICKUP_SOUND.setPitch(ThreadLocalRandom.current().nextFloat() * 1.4F + 1.3F);
      ITEM_PICKUP_SOUND.play(var0);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
