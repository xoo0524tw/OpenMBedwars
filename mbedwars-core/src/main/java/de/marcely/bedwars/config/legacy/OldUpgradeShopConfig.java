package de.marcely.bedwars.config.legacy;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.api.game.spawner.DropType;
import de.marcely.bedwars.api.game.upgrade.Upgrade;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandler;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandlerType;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayoutType;
import de.marcely.bedwars.libraries.configmanager2.ConfigManager;
import de.marcely.bedwars.libraries.configmanager2.objects.Config;
import de.marcely.bedwars.libraries.configmanager2.objects.Tree;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.api.impl.shop.upgrade.ImplUpgrade;
import de.marcely.bedwars.api.impl.shop.upgrade.ImplUpgradeLevel;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.config.shop.UpgradeShopConfig;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.StringUtil;

@Deprecated
public final class OldUpgradeShopConfig {
   public static void migrate() {
      ConfigManager var0 = new ConfigManager(Files.legacyUpgradeShopFile, false);
      Registry.UPGRADE.clear();
      if (var0.exists()) {
         var0.load();
         String var1 = var0.getConfigString("design");
         if (var1 != null) {
            if (StringUtil.isInt(var1)) {
               if (Integer.parseInt(var1) == 1) {
                  UpgradeShopConfig.layoutName = UpgradeShopLayoutType.HYPIXEL.getLayout().getName();
               }

               return;
            }

            UpgradeShopConfig.layoutName = var1;
         }

         UpgradeShopConfig.maxTrapsQueueable = 1;
         IdentityHashMap<ImplUpgrade, Set<?>> var2 = new IdentityHashMap<>();

         for (PluginEntry var4 : Registry.UPGRADE_TRIGGER_HANDLER.getValues()) {
            UpgradeTriggerHandler var5 = (UpgradeTriggerHandler)var4.get();
            ImplUpgrade var6 = new ImplUpgrade(var5.getId(), var5.isTrap(), var5.isTrap());
            var2.put(var6, FastUtil.newObjectSet());
         }

         for (Tree var24 : var0.getRootTree().getTreeChilds()) {
            if (var24.getName().startsWith("level-")) {
               String var26 = StringUtil.replaceFirst(var24.getName(), "level-", "");
               if (!StringUtil.isInt(var26)) {
                  Console.warnConfig("There is an issue with the upgrade at level '" + var26 + "': Level is not a number", "UpgradeShop");
               } else {
                  int var28 = Integer.parseInt(var26);

                  for (Tree var8 : var24.getTreeChilds()) {
                     String var9 = mapLegacyUpgradeId(StringUtil.replaceFirst(var8.getName(), "upgrade-", ""));
                     Upgrade var10 = null;

                     for (Entry var12 : var2.entrySet()) {
                        if (((ImplUpgrade)var12.getKey()).getId().equalsIgnoreCase(var9)) {
                           var10 = (Upgrade)var12.getKey();
                           break;
                        }
                     }

                     if (var10 == null) {
                        Console.warnConfig("Failed to update '" + var9 + "' at level '" + var28 + "' from .cm2 to .yml", "UpgradeShop");
                     } else if (var28 <= 1 || !var10.isRepeatable()) {
                        ImplUpgradeLevel var29 = new ImplUpgradeLevel(var10, var28);
                        Optional var30 = Registry.UPGRADE_TRIGGER_HANDLER.get(mapLegacyUpgradeId(var9));
                        UpgradeTriggerHandler var13 = var30.isPresent() ? (UpgradeTriggerHandler)((PluginEntry)var30.get()).get() : null;
                        if (var13 == null) {
                           Console.warnConfig("Failed to find upgrade handler for \"" + var9 + "\". Skipping.", "UpgradeShop");
                        } else {
                           var29.setTriggerHandlerId(var13.getId());
                           var29.setDuration(getDefaultDuration(var13.getType()));

                           for (Config var15 : var8.getChilds()) {
                              if (var15.getType() == 1) {
                                 String var16 = var15.getName().toLowerCase();
                                 String var17 = var15.getValue();
                                 switch (var16) {
                                    case "icon":
                                       ItemStack var20 = ItemStackUtil.parseItemStack(var17);
                                       if (var20 != null) {
                                          var29.setIcon(var20);
                                       } else {
                                          Console.warnConfig(
                                             "There is an issue with the upgrade '"
                                                + var10.getId().toLowerCase()
                                                + "' at level '"
                                                + var28
                                                + "': Value of 'price-type' isn't valid a material",
                                             "UpgradeShop"
                                          );
                                       }
                                       break;
                                    case "price-type":
                                       Optional var21 = Registry.DROP_TYPE.get(var17);
                                       if (var21.isPresent()) {
                                          var29.setPriceDropType((DropType)var21.get());
                                       } else {
                                          Console.warnConfig(
                                             "There is an issue with the upgrade '"
                                                + var10.getId().toLowerCase()
                                                + "' at level '"
                                                + var28
                                                + "': Value of 'price-type' isn't a valid spawner",
                                             "UpgradeShop"
                                          );
                                       }
                                       break;
                                    case "price-amount":
                                       if (StringUtil.isInt(var17)) {
                                          var29.setRegularPriceAmount(Integer.parseInt(var17));
                                       } else {
                                          Console.warnConfig(
                                             "There is an issue with the upgrade '"
                                                + var10.getId().toLowerCase()
                                                + "' at level '"
                                                + var28
                                                + "': Value of 'price-amount' isn't a number",
                                             "UpgradeShop"
                                          );
                                       }
                                       break;
                                    case "value":
                                       if (StringUtil.isDouble(var17)) {
                                          var29.setAmplifier(Double.parseDouble(var17));
                                       } else {
                                          Console.warnConfig(
                                             "There is an issue with the upgrade '"
                                                + var10.getId().toLowerCase()
                                                + "' at level '"
                                                + var28
                                                + "': Wrong value. Must be a double",
                                             "UpgradeShop"
                                          );
                                       }
                                 }
                              }
                           }

                           boolean var31 = true;
                           if (var29.getIcon() == null) {
                              Console.warnConfig(
                                 "There is an issue with the upgrade '" + var10.getId().toLowerCase() + "' at level '" + var28 + "': Missing config 'icon'",
                                 "UpgradeShop"
                              );
                              var31 = false;
                           }

                           if (var29.getPriceDropType() == null) {
                              Console.warnConfig(
                                 "There is an issue with the upgrade '"
                                    + var10.getId().toLowerCase()
                                    + "' at level '"
                                    + var28
                                    + "': Missing config 'price-type'",
                                 "UpgradeShop"
                              );
                              var31 = false;
                           }

                           if (var31) {
                              ((Set)var2.get(var10)).add(var29);
                           }
                        }
                     }
                  }
               }
            }
         }

         for (Entry var25 : var2.entrySet()) {
            if (!((Set)var25.getValue()).isEmpty()) {
               ImplUpgrade var27 = (ImplUpgrade)var25.getKey();
               var27.setLevels((Collection)var25.getValue());
               Registry.UPGRADE.put(var27.getId(), var27);
            }
         }

         var0.getFile().delete();
      }
   }

   public static int getDefaultDuration(UpgradeTriggerHandlerType var0) {
      switch (var0) {
         case MINING_FATIGUE_TRAP:
            return 8;
         case REGULAR_TRAP:
            return 10;
         default:
            return 0;
      }
   }

   public static String mapLegacyUpgradeId(String var0) {
      switch (var0.toLowerCase()) {
         case "team_sword_damage":
            return UpgradeTriggerHandlerType.SHARPNESS.getId();
         case "team_armor_resistance":
            return UpgradeTriggerHandlerType.ARMOR_PROTECTION.getId();
         case "spawn_healrange":
            return UpgradeTriggerHandlerType.HEAL_POOL.getId();
         case "spawn_itemspawner_multiplier":
            return UpgradeTriggerHandlerType.SPAWNER_MULTIPLIER.getId();
         case "spawn_enemy_miningfatique":
            return UpgradeTriggerHandlerType.MINING_FATIGUE_TRAP.getId();
         case "spawn_enemy_trap":
            return UpgradeTriggerHandlerType.REGULAR_TRAP.getId();
         default:
            return var0;
      }
   }
}
