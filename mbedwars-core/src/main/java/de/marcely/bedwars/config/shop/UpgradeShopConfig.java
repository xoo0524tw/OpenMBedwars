package de.marcely.bedwars.config.shop;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.api.game.upgrade.Upgrade;
import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandlerType;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayout;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayoutType;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.YamlConfigurationDescriptor;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.api.impl.shop.upgrade.ImplUpgrade;
import de.marcely.bedwars.api.impl.shop.upgrade.ImplUpgradeLevel;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.arena.picker.CachedArenaCondition;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.config.legacy.OldUpgradeShopConfig;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.util.ColorUtil;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.StringUtil;

public final class UpgradeShopConfig {
   private static final int FILE_VERSION = 2;
   public static String layoutName = UpgradeShopLayoutType.NORMALV2.getLayout().getName();
   public static String bedrockLayoutName = "equally";
   public static int maxTrapsQueueable = 3;
   public static int ip = 15;
   public static boolean trapRemovable = true;
   public static ChatColor upgradeNamePurchasedColor = ChatColor.GREEN;
   public static ChatColor is = ChatColor.YELLOW;
   public static ChatColor upgradeNameCannotPurchaseColor = ChatColor.RED;
   public static ChatColor upgradeLevelsPurchasedColor = ChatColor.GREEN;
   public static ChatColor upgradeLevelsUnpurchasedColor = ChatColor.GRAY;
   public static String upgradeLevelsPlaceholderFormat = "{purchase-color}Tier {level}: {level-name} {level-roman}, &b{price-amount} {price-type}";
   public static List<String> upgradeMultiLevelLore = Arrays.asList("&7{description}", " ", "{levels}", " ", "{buy-state}");
   public static List<String> upgradeSingleLevelLore = Arrays.asList("&7{description}", " ", "&7Cost: &b{price-amount} {price-type}", " ", "{buy-state}");

   public static void load() {
      if (!Files.upgradeShopFile.exists()) {
         if (Files.legacyUpgradeShopFile.exists()) {
            OldUpgradeShopConfig.migrate();
            save();
            return;
         }

         if (generateDefaults()) {
            save();
         }
      }

      YamlConfiguration var0 = new YamlConfiguration();

      try {
         BufferedReader var1 = java.nio.file.Files.newBufferedReader(Files.upgradeShopFile.toPath(), StandardCharsets.UTF_8);

         try {
            var0.load(var1);
         } catch (Throwable var17) {
            if (var1 != null) {
               try {
                  var1.close();
               } catch (Throwable var16) {
                  var17.addSuppressed(var16);
               }
            }

            throw var17;
         }

         if (var1 != null) {
            var1.close();
         }
      } catch (Exception var18) {
         var18.printStackTrace();
         return;
      }

      Registry.UPGRADE.clear();
      layoutName = var0.getString("layout-name", layoutName);
      bedrockLayoutName = var0.getString("layout-name-bedrock", bedrockLayoutName);
      maxTrapsQueueable = var0.getInt("max-traps-queueable", maxTrapsQueueable);
      ip = var0.getInt("trap-trigger-queue-duration", ip);
      trapRemovable = var0.getBoolean("trap-removable", trapRemovable);
      upgradeNamePurchasedColor = readChatColor(var0, "upgrade-name-purchased-color", upgradeNamePurchasedColor);
      is = readChatColor(var0, "upgrade-name-purchasable-color", is);
      upgradeNameCannotPurchaseColor = readChatColor(var0, "upgrade-name-cannot-purchase-color", upgradeNameCannotPurchaseColor);
      upgradeLevelsPurchasedColor = readChatColor(var0, "upgrade-levels-purchased-color", upgradeLevelsPurchasedColor);
      upgradeLevelsUnpurchasedColor = readChatColor(var0, "upgrade-levels-unpurchased-color", upgradeLevelsUnpurchasedColor);
      upgradeLevelsPlaceholderFormat = var0.getString("upgrade-levels-placeholder-format", upgradeLevelsPlaceholderFormat);
      List var19 = var0.getStringList("upgrade-multi-level-lore");
      if (var19 != null) {
         upgradeMultiLevelLore = var19;
      }

      List var2 = var0.getStringList("upgrade-single-level-lore");
      if (var2 != null) {
         upgradeSingleLevelLore = var2;
      }

      ConfigurationSection var3 = var0.getConfigurationSection("upgrades");
      if (var3 == null) {
         Console.warnConfig("Failed to load upgrades, as upgrades configuration section is null", "UpgradeShop");
      } else {
         for (String var5 : var3.getKeys(false)) {
            if (!var3.isConfigurationSection(var5)) {
               Console.warnConfig("Skipped upgrade \"" + var5 + "\": failed to load as it's not a valid configuration section", "UpgradeShop");
            } else {
               ConfigurationSection var6 = var3.getConfigurationSection(var5);
               String var7 = var6.getString("restriction");
               ConfigurationSection var8 = var6.getConfigurationSection("levels");
               ConfigurationSection var9 = var6.getConfigurationSection("repeatable-level");
               ImplUpgrade var10 = null;
               if (var8 != null) {
                  if (var9 != null) {
                     Console.warnConfig("You can not have both a repeatable level, and a tier group of levels. Loading only the tiered group of levels.", "UpgradeShop");
                  }

                  var10 = new ImplUpgrade(var5, false, false);
                  Set var11 = FastUtil.newObjectSet();

                  for (String var13 : var8.getKeys(false)) {
                     if (!var8.isConfigurationSection(var13)) {
                        Console.warnConfig("Skipped level \"" + var13 + "\": failed to load as it's not a valid section", "UpgradeShop");
                     } else {
                        ConfigurationSection var14 = var8.getConfigurationSection(var13);
                        UpgradeLevel var15 = parseUpgradeLevel(var13, var10, var14);
                        if (var15 != null) {
                           var11.add(var15);
                        }
                     }
                  }

                  var10.setLevels(var11);
               } else if (var9 != null) {
                  var10 = new ImplUpgrade(var5, true, var6.getBoolean("price-auto-scale", true));
                  UpgradeLevel var21 = parseUpgradeLevel("lvl-1", var10, var9);
                  if (var21 == null) {
                     Console.warnConfig("Skipped upgrade \"" + var5 + "\": failed to add upgrade, as upgrade levels could be loaded", "UpgradeShop");
                     continue;
                  }

                  var10.setLevels(new HashSet<>(Collections.singleton(var21)));
               }

               if (var10 == null) {
                  Console.warnConfig("No levels found for upgrade: " + var5 + ". Skipped.", "UpgradeShop");
               } else if (var10.getLevels().isEmpty()) {
                  Console.warnConfig("No lvl-1 for: " + var5 + ". Skipped.", "UpgradeShop");
               } else {
                  if (var7 != null) {
                     var10.setCachedRestriction(
                        new CachedArenaCondition(
                           var7,
                           var2x -> Console.warnConfig(
                              "Failed to add restriction on the upgrade \""
                                 + var5
                                 + "\". The condition you entered, \""
                                 + var7
                                 + "\" does not seem to be formatted correctly ("
                                 + var2x.getMessage()
                                 + "). Please check your syntax!",
                              "UpgradeShop"
                           )
                        )
                     );
                  }

                  Registry.UPGRADE.put(var10.getId(), var10);
               }
            }
         }

         int var20 = var0.getInt("file-version", -1);
         if (var20 != 2) {
            save();
         }
      }
   }

   public static UpgradeLevel parseUpgradeLevel(String var0, Upgrade var1, ConfigurationSection var2) {
      Integer var3 = StringUtil.parseInt(var0.replace("lvl-", ""));
      if (var3 == null) {
         Console.warnConfig(
            "Failed to load upgrade level \""
               + var0
               + "\" from upgrade \""
               + var1.getId()
               + "\" because \""
               + var0
               + "\" is not a valid upgrade name. Please use the format \"lvl-#\".",
            "UpgradeShop"
         );
         return null;
      }

      String var4 = var2.getString("icon", null);
      String var5 = var2.getString("handler", null);
      int var6 = var2.getInt("force-slot", -1);
      double var7 = var2.getDouble("amplifier", 1.0);
      int var9 = var2.getInt("duration", 0);
      String var10 = var2.getString("price.spawner", null);
      int var11 = var2.getInt("price.amount", 1);
      ImplUpgradeLevel var12 = new ImplUpgradeLevel(var1, var3);
      if (var4 != null) {
         ItemStack var13 = ItemStackUtil.parseItemStack(var4);
         if (var13 != null && var13.getItemMeta() != null) {
            var12.setIcon(var13);
         } else {
            Console.warnConfig("Upgrade with id \"" + var1.getId() + "\": Failed to parse icon \"" + var4 + "\"", "UpgradeShop");
         }
      } else {
         var12.setIcon(new ItemStack(Material.STONE));
      }

      if (var5 == null) {
         Console.warnConfig("Failed to load upgrade level \"" + var0 + "\" from upgrade \"" + var1.getId() + "\" because the handler is null.", "UpgradeShop");
         return null;
      }

      if (var10 != null) {
         DropType var14 = (DropType)Registry.DROP_TYPE.get(var10).orElse(null);
         if (var14 != null) {
            var12.setPriceDropType(var14);
            var12.setForceSlot(var6 >= 0 ? var6 : null);
            var12.setRegularPriceAmount(var11);
            var12.setTriggerHandlerId(var5);
            var12.setAmplifier(var7);
            var12.setDuration(var9);
            return var12;
         } else {
            Console.warnConfig("Upgrade with id \"" + var1.getId() + "\": Failed to parse spawner \"" + var10 + "\"", "UpgradeShop");
            return null;
         }
      } else {
         Console.warnConfig("Failed to load upgrade with id \"" + var1.getId() + "\": Price is null!", "UpgradeShop");
         return null;
      }
   }

   public static void save() {
      YamlConfigurationDescriptor var0 = new YamlConfigurationDescriptor();
      var0.addComment("########################");
      var0.addComment("# Visit the wiki page for further info: https://s.marcely.de/mbww10");
      var0.addComment("########################");
      var0.addEmptyLine();
      var0.addComment("Do not change this");
      var0.set("file-version", 2);
      var0.addEmptyLine();
      var0.addComment("Change the layout of the shop here");
      var0.addComment("The purpose of a layout configure how the upgrade shop displays all the upgrades");
      var0.addComment("You are able to choose between:");

      for (PluginEntry var2 : Registry.UPGRADE_SHOP_LAYOUT.getValues()) {
         var0.addComment("- " + ((UpgradeShopLayout)var2.get()).getName());
      }

      var0.set("layout-name", layoutName);
      var0.addEmptyLine();
      var0.addComment("You may also display players playing Minecraft's Bedrock Edition a different layout");
      var0.addComment("Use \"equally\" to display the same layout as with the \"layout-name\" config");
      var0.set("layout-name-bedrock", bedrockLayoutName);
      var0.addEmptyLine();
      ConfigurationSection var13 = var0.createSection("upgrades");

      for (Upgrade var3 : Registry.UPGRADE.getValues()) {
         ConfigurationSection var4 = var13.createSection(var3.getId().replace("bedwars:", "").replace("_", "-"));

         for (UpgradeLevel var6 : var3.getLevels()) {
            int var7 = var6.getLevel();
            if (var3.getRestriction() != null) {
               var4.set("restriction", var3.getRestriction().serialize(true));
            }

            String var8;
            if (var6.getUpgrade().isRepeatable()) {
               var8 = "repeatable-level";
               if (var6.getUpgrade().isPriceAutoScaling()) {
                  var4.set("price-auto-scale", true);
               }
            } else {
               var8 = "levels.lvl-" + var7;
            }

            ConfigurationSection var9 = var4.createSection(var8);
            var9.set("icon", ItemStackUtil.serializeItemStack(var6.getIcon()));
            if (var6.getForceSlot() != null) {
               var9.set("force-slot", var6.getForceSlot());
            }

            var9.set("handler", var6.getTriggerHandlerId());
            var9.set("amplifier", var6.getAmplifier());
            var9.set("duration", var6.getDuration());
            var9.set("price.spawner", var6.getPriceDropType().getId());
            var9.set("price.amount", var6.getRegularPriceAmount());
         }
      }

      var0.addEmptyLine();
      var0.addEmptyLine();
      var0.addComment("The max amount of traps a team can own at one time");
      var0.set("max-traps-queueable", maxTrapsQueueable);
      var0.addEmptyLine();
      var0.addComment("The minimum time between a teams trap triggers");
      var0.set("trap-trigger-queue-duration", ip);
      var0.addEmptyLine();
      var0.addComment("Whether players are able to remove bought traps");
      var0.addComment("This will display an additional lore line in the shop");
      var0.addComment("Only the original buyer of the trap may remove it. No spawners are being given back/refunded");
      var0.set("trap-removable", trapRemovable);
      var0.addEmptyLine();
      var0.addComment("Colors used to build upgrade icons (names, and lore)");
      var0.set("upgrade-name-purchased-color", ColorUtil.formatBungeeColor(upgradeNamePurchasedColor));
      var0.set("upgrade-name-purchasable-color", ColorUtil.formatBungeeColor(is));
      var0.set("upgrade-name-cannot-purchase-color", ColorUtil.formatBungeeColor(upgradeNameCannotPurchaseColor));
      var0.set("upgrade-levels-purchased-color", ColorUtil.formatBungeeColor(upgradeLevelsPurchasedColor));
      var0.set("upgrade-levels-unpurchased-color", ColorUtil.formatBungeeColor(upgradeLevelsUnpurchasedColor));
      var0.addEmptyLine();
      var0.addComment("The levels placeholder displays all the levels with an upgrade");
      var0.set("upgrade-levels-placeholder-format", upgradeLevelsPlaceholderFormat);
      var0.addEmptyLine();
      var0.addComment("Lore format used in the shop for upgrades with more than one level");
      var0.set("upgrade-multi-level-lore", upgradeMultiLevelLore);
      var0.addEmptyLine();
      var0.addComment("Lore format used in the shop for upgrades with a single level");
      var0.set("upgrade-single-level-lore", upgradeSingleLevelLore);

      try {
         BufferedWriter var15 = java.nio.file.Files.newBufferedWriter(Files.upgradeShopFile.toPath(), StandardCharsets.UTF_8);

         try {
            var15.write(var0.saveToString());
         } catch (Throwable var11) {
            if (var15 != null) {
               try {
                  var15.close();
               } catch (Throwable var10) {
                  var11.addSuppressed(var10);
               }
            }

            throw var11;
         }

         if (var15 != null) {
            var15.close();
         }
      } catch (IOException var12) {
         var12.printStackTrace();
      }
   }

   private static ChatColor readChatColor(FileConfiguration var0, String var1, ChatColor var2) {
      String var3 = var0.getString(var1);
      if (var3 == null) {
         return var2;
      }

      ChatColor var4 = ColorUtil.parseBungeeChatColor(var3);
      return var4 != null ? var4 : var2;
   }

   private static boolean generateDefaults() {
      Optional var0 = Registry.DROP_TYPE.get("diamond");
      if ((var0 == null || !var0.isPresent()) && !Registry.DROP_TYPE.getValues().isEmpty()) {
         var0 = Registry.DROP_TYPE.getValues().stream().findAny();
      }

      if (var0 != null && var0.isPresent()) {
         ImplUpgrade var1 = new ImplUpgrade("sharpness", false, false);
         Set var2 = FastUtil.newObjectSet();
         var2.add(
            new ImplUpgradeLevel(
               var1,
               1,
               UpgradeTriggerHandlerType.SHARPNESS.getId(),
               XMaterial.IRON_SWORD.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               8,
               0,
               1.0
            )
         );
         var1.setLevels(var2);
         Registry.UPGRADE.put(var1.getId(), var1);
         ImplUpgrade var3 = new ImplUpgrade("protection", false, false);
         Set var4 = FastUtil.newObjectSet();
         var4.add(
            new ImplUpgradeLevel(
               var3,
               1,
               UpgradeTriggerHandlerType.ARMOR_PROTECTION.getId(),
               XMaterial.IRON_CHESTPLATE.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               4,
               0,
               1.0
            )
         );
         var4.add(
            new ImplUpgradeLevel(
               var3,
               2,
               UpgradeTriggerHandlerType.ARMOR_PROTECTION.getId(),
               XMaterial.IRON_CHESTPLATE.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               8,
               0,
               2.0
            )
         );
         var4.add(
            new ImplUpgradeLevel(
               var3,
               3,
               UpgradeTriggerHandlerType.ARMOR_PROTECTION.getId(),
               XMaterial.IRON_CHESTPLATE.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               12,
               0,
               3.0
            )
         );
         var4.add(
            new ImplUpgradeLevel(
               var3,
               4,
               UpgradeTriggerHandlerType.ARMOR_PROTECTION.getId(),
               XMaterial.IRON_CHESTPLATE.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               16,
               0,
               4.0
            )
         );
         var3.setLevels(var4);
         Registry.UPGRADE.put(var3.getId(), var3);
         ImplUpgrade var5 = new ImplUpgrade("haste", false, false);
         Set var6 = FastUtil.newObjectSet();
         var6.add(
            new ImplUpgradeLevel(
               var5,
               1,
               UpgradeTriggerHandlerType.HASTE.getId(),
               XMaterial.GOLDEN_PICKAXE.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               2,
               0,
               1.0
            )
         );
         var6.add(
            new ImplUpgradeLevel(
               var5,
               2,
               UpgradeTriggerHandlerType.HASTE.getId(),
               XMaterial.GOLDEN_PICKAXE.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               4,
               0,
               2.0
            )
         );
         var5.setLevels(var6);
         Registry.UPGRADE.put(var5.getId(), var5);
         ImplUpgrade var7 = new ImplUpgrade("spawner-multiplier", false, false);
         Set var8 = FastUtil.newObjectSet();
         var8.add(
            new ImplUpgradeLevel(
               var7,
               1,
               UpgradeTriggerHandlerType.SPAWNER_MULTIPLIER.getId(),
               XMaterial.FURNACE.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               2,
               0,
               1.5
            )
         );
         var8.add(
            new ImplUpgradeLevel(
               var7,
               2,
               UpgradeTriggerHandlerType.SPAWNER_MULTIPLIER.getId(),
               XMaterial.FURNACE.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               4,
               0,
               2.0
            )
         );
         var8.add(
            new ImplUpgradeLevel(
               var7,
               3,
               UpgradeTriggerHandlerType.SPAWNER_MULTIPLIER.getId(),
               XMaterial.FURNACE.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               6,
               0,
               2.5
            )
         );
         var8.add(
            new ImplUpgradeLevel(
               var7,
               4,
               UpgradeTriggerHandlerType.SPAWNER_MULTIPLIER.getId(),
               XMaterial.FURNACE.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               8,
               0,
               3.0
            )
         );
         var7.setLevels(var8);
         Registry.UPGRADE.put(var7.getId(), var7);
         ImplUpgrade var9 = new ImplUpgrade("heal-pool", false, false);
         Set var10 = FastUtil.newObjectSet();
         var10.add(
            new ImplUpgradeLevel(
               var9,
               1,
               UpgradeTriggerHandlerType.HEAL_POOL.getId(),
               XMaterial.BEACON.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               1,
               0,
               1.0
            )
         );
         var9.setLevels(var10);
         Registry.UPGRADE.put(var9.getId(), var9);
         ImplUpgrade var11 = new ImplUpgrade("feather-fall", false, false);
         Set var12 = FastUtil.newObjectSet();
         var12.add(
            new ImplUpgradeLevel(
               var11,
               1,
               UpgradeTriggerHandlerType.FEATHER_FALL.getId(),
               XMaterial.DIAMOND_BOOTS.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               1,
               0,
               1.0
            )
         );
         var12.add(
            new ImplUpgradeLevel(
               var11,
               2,
               UpgradeTriggerHandlerType.FEATHER_FALL.getId(),
               XMaterial.DIAMOND_BOOTS.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               2,
               0,
               2.0
            )
         );
         var11.setLevels(var12);
         Registry.UPGRADE.put(var11.getId(), var11);
         ImplUpgrade var13 = new ImplUpgrade("regular-trap", true, true);
         Set var14 = FastUtil.newObjectSet();
         var14.add(
            new ImplUpgradeLevel(
               var13,
               1,
               UpgradeTriggerHandlerType.REGULAR_TRAP.getId(),
               XMaterial.TRIPWIRE_HOOK.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               1,
               10,
               1.0
            )
         );
         var13.setLevels(var14);
         Registry.UPGRADE.put(var13.getId(), var13);
         ImplUpgrade var15 = new ImplUpgrade("counter-offensive-trap", true, true);
         Set var16 = FastUtil.newObjectSet();
         var16.add(
            new ImplUpgradeLevel(
               var13,
               1,
               UpgradeTriggerHandlerType.COUNTER_OFFENSIVE_TRAP.getId(),
               XMaterial.FEATHER.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               1,
               15,
               1.0
            )
         );
         var15.setLevels(var16);
         Registry.UPGRADE.put(var15.getId(), var15);
         ImplUpgrade var17 = new ImplUpgrade("alarm-trap", true, true);
         Set var18 = FastUtil.newObjectSet();
         var18.add(
            new ImplUpgradeLevel(
               var17,
               1,
               UpgradeTriggerHandlerType.ALARM_TRAP.getId(),
               XMaterial.REDSTONE_TORCH.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               1,
               0,
               1.0
            )
         );
         var17.setLevels(var18);
         Registry.UPGRADE.put(var17.getId(), var17);
         ImplUpgrade var19 = new ImplUpgrade("mining-fatigue-trap", true, true);
         Set var20 = FastUtil.newObjectSet();
         var20.add(
            new ImplUpgradeLevel(
               var19,
               1,
               UpgradeTriggerHandlerType.MINING_FATIGUE_TRAP.getId(),
               XMaterial.WOODEN_PICKAXE.parseItem(),
               (de.marcely.bedwars.api.game.spawner.DropType)var0.get(),
               1,
               8,
               1.0
            )
         );
         var19.setLevels(var20);
         Registry.UPGRADE.put(var19.getId(), var19);
         return true;
      } else {
         Console.warnConfig("UpgradeShop", "Failed to generate config, as no DropTypes are present!");
         return false;
      }
   }

   @Nullable
   public static UpgradeShopLayout getLayoutForPlayer(Player var0) {
      String var1 = layoutName;
      if (!bedrockLayoutName.equalsIgnoreCase("equally") && Helper.get().isBedrockPlayer(var0)) {
         var1 = bedrockLayoutName;
      }

      Optional var2 = Registry.UPGRADE_SHOP_LAYOUT.get(var1);
      return var2.isPresent() ? (UpgradeShopLayout)((PluginEntry)var2.get()).get() : null;
   }
}
