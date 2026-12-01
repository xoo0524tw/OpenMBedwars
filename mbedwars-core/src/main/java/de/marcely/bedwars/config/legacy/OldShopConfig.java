package de.marcely.bedwars.config.legacy;

import de.marcely.bedwars.api.game.spawner.DropType;
import de.marcely.bedwars.libraries.configmanager2.ConfigManager;
import de.marcely.bedwars.libraries.configmanager2.objects.Config;
import de.marcely.bedwars.libraries.configmanager2.objects.Tree;
import de.marcely.bedwars.tools.DynamicItemStack;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.api.impl.shop.price.ImplBasicItemShopPrice;
import de.marcely.bedwars.api.impl.shop.product.ImplBasicItemShopProduct;
import de.marcely.bedwars.api.impl.shop.ImplBuyGroup;
import de.marcely.bedwars.api.impl.shop.product.ImplCommandShopProduct;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;
import de.marcely.bedwars.api.impl.shop.ImplShopPage;
import de.marcely.bedwars.api.impl.shop.price.ImplSpawnerItemShopPrice;
import de.marcely.bedwars.api.impl.shop.product.ImplSpawnerItemShopProduct;
import de.marcely.bedwars.api.impl.shop.product.ImplSpecialItemShopProduct;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.shop.ShopConfig;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.shop.AbstractItemShopProduct;
import de.marcely.bedwars.shop.AbstractShopPrice;
import de.marcely.bedwars.shop.AbstractShopProduct;
import de.marcely.bedwars.util.StringUtil;

@Deprecated
public final class OldShopConfig {
   public static void migrate() {
      ConfigManager var0 = new ConfigManager(Files.legacyShopFile, false);
      Registry.SHOP_PAGE.clear();
      Registry.BUY_GROUP.clear();
      Registry.SHOP_PRODUCT_BY_UUID.clear();
      Registry.SHOP_PRODUCTS_BY_MATERIAL.clear();
      Registry.BUY_GROUP.clear();
      if (var0.exists()) {
         var0.load();
         String var1 = var0.getConfigString("design");
         String var2 = var0.getConfigString("layout-name");
         String var3 = var0.getConfigString("layout-name-bedrock");
         if (var2 != null) {
            ShopConfig.layoutName = var2;
         } else if (var1 != null) {
            ShopConfig.layoutName = var1;
         }

         if (var3 != null) {
            ShopConfig.bedrockLayoutName = var3;
         }

         Tree var4 = var0.getRootTree().getTreeChild("pages");
         if (var4 != null) {
            for (Tree var6 : var4.getTreeChilds()) {
               ImplShopPage var7 = new ImplShopPage(var6.getName());
               Tree var8 = var6.getTreeChild("items");
               Config var9 = var6.getConfigChild("icon");
               Config var10 = var6.getConfigChild("force-slot");
               if (var9 != null && var9.getValue() != null) {
                  ItemStack var11 = ItemStackUtil.parseItemStack(var9.getValue());
                  if (var11 != null) {
                     if (var11.getItemMeta() != null) {
                        var7.setIcon(var11);
                     } else {
                        Console.warnConfig("It's not possible to use the material '" + var9 + "'!", "Shop");
                     }
                  } else {
                     Console.warnConfig("The material '" + var9.getValue() + "' doesn't exists!", "Shop");
                  }
               }

               if (var10 != null && var10.getValue() != null) {
                  if (StringUtil.isInt(var10.getValue())) {
                     var7.setForceSlot(Integer.parseInt(var10.getValue()));
                  } else {
                     Console.warnConfig("Value of 'force-slot' isn't numeric", "Shop");
                  }
               }

               if (var8 != null) {
                  for (Tree var12 : var8.getTreeChilds()) {
                     String var13 = ImplShopItem.generateId(var7, var12.getName(), null);
                     ImplShopItem var14 = new ImplShopItem(var13, true, var7, var12.getName());
                     Tree var15 = var12.getTreeChild("products");
                     Tree var16 = var12.getTreeChild("prices");
                     Config var17 = var12.getConfigChild("icon");
                     Config var18 = var12.getConfigChild("caps-multiply");
                     List<Config> var19 = var12.getConfigChilds("icon-enchantment");
                     Config var20 = var12.getConfigChild("buy-group");
                     Config var21 = var12.getConfigChild("permission-id");
                     Config var22 = var12.getConfigChild("force-slot");
                     Config var23 = var12.getConfigChild("keep-on-death");
                     Config var24 = var12.getConfigChild("one-time-purchase");
                     if (var15 != null) {
                        for (Tree var26 : var15.getTreeChilds()) {
                           AbstractShopProduct var27 = null;
                           UUID var28 = UUID.randomUUID();
                           String var29 = var26.getName().toLowerCase();
                           Config var30 = var26.getConfigChild("amount");
                           Config var31 = var26.getConfigChild("material");
                           List<Config> var32 = var26.getConfigChilds("enchantment");
                           Config var33 = var26.getConfigChild("type");
                           Config var34 = var26.getConfigChild("auto-wear");
                           Config var35 = var26.getConfigChild("unbreakable");
                           Config var36 = var26.getConfigChild("display-name");
                           Config var37 = var26.getConfigChild("command");
                           Config var38 = var26.getConfigChild("as-console");
                           if (var29.equals("item")) {
                              ImplBasicItemShopProduct var39 = new ImplBasicItemShopProduct(var14, var28);
                              var27 = var39;
                              if (var31 != null && var31.getValue() != null) {
                                 DynamicItemStack var40 = DynamicItemStack.from(var31.getValue());
                                 if (var40 != null) {
                                    if (var40.get().getItemMeta() != null) {
                                       var39.Gw = var40;
                                    } else {
                                       Console.warnConfig("It's not possible to use the material '" + var31.getValue() + "'!", "Shop");
                                    }
                                 } else {
                                    Console.warnConfig("The material '" + var31.getValue() + "' doesn't exists!", "Shop");
                                 }
                              }

                              if (var39.Gw == null) {
                                 Console.warnConfig("Failed to add a item product because the material is missing (" + var14.getName() + ")", "Shop");
                                 continue;
                              }

                              for (Config var41 : var32) {
                                 if (var41.getValue() != null) {
                                    String[] var42 = var41.getValue().split("\\:");
                                    if (var42.length >= 2) {
                                       Enchantment var43 = BukkitUtil.parseEnchantment(var42[0]);
                                       if (var43 != null) {
                                          if (StringUtil.isInt(var42[1])) {
                                             int var44 = Integer.valueOf(var42[1]);
                                             ItemMeta var45 = var39.Gw.get().getItemMeta();
                                             var45.addEnchant(var43, var44, true);
                                             var39.Gw.get().setItemMeta(var45);
                                          } else {
                                             Console.warnConfig("'" + var42[1] + "' is not a number!", "Shop");
                                          }
                                       } else {
                                          Console.warnConfig("Unknown EnchantmentType '" + var42[0] + "'!", "Shop");
                                       }
                                    } else {
                                       Console.warnConfig("Incorrect construction at 'enchantment'. (correct: <enchantment type>:<level>)", "Shop");
                                    }
                                 }
                              }
                           } else if (var29.equals("special")) {
                              ImplSpecialItemShopProduct var77 = new ImplSpecialItemShopProduct(var14, var28);
                              var27 = var77;
                              if (var33 == null || var33.getValue() == null) {
                                 Console.warnConfig("Failed to add a special product because the type is missing (" + var14.getName() + ")", "Shop");
                                 continue;
                              }

                              var77.Gx = StringUtil.remove(var33.getValue(), ' ');
                           } else if (var29.equals("spawner")) {
                              ImplSpawnerItemShopProduct var78 = new ImplSpawnerItemShopProduct(var14, var28);
                              var27 = var78;
                              if (var33 == null || var33.getValue() == null) {
                                 Console.warnConfig("Failed to add a spawner product because the type is missing (" + var14.getName() + ")", "Shop");
                                 continue;
                              }

                              Optional var81 = Registry.DROP_TYPE.get(var33.getValue());
                              if (!var81.isPresent()) {
                                 Console.warnConfig("The spawner '" + var33.getValue() + "' doesn't exists! The product won't be added because of that.", "Shop");
                                 continue;
                              }

                              var78.dropType = (DropType)var81.get();
                           } else if (var29.equals("command")) {
                              ImplCommandShopProduct var79 = new ImplCommandShopProduct(var14, var28);
                              var27 = var79;
                              if (var37 == null) {
                                 Console.warnConfig("Failed to add a item product because the command is missing", "Shop");
                                 continue;
                              }

                              var79.command = var37.getValue();
                              if (StringUtil.isBoolean(var38.getValue())) {
                                 var79.asConsole = Boolean.parseBoolean(var38.getValue());
                              } else {
                                 Console.warnConfig("Value of 'as-console' isn't a boolean", "Shop");
                              }
                           }

                           if (var27 == null) {
                              Console.warnConfig("There's no product of the type \"" + var26.getName() + "\"!", "Shop");
                           } else {
                              if (var30 != null) {
                                 if (StringUtil.isInt(var30.getValue())) {
                                    var27.setAmount(Integer.valueOf(var30.getValue()));
                                 } else {
                                    Console.warnConfig("Value of 'amount' isn't numeric", "Shop");
                                 }
                              }

                              if (var34 != null) {
                                 if (StringUtil.isBoolean(var34.getValue())) {
                                    var27.setAutoWear(Boolean.parseBoolean(var34.getValue()));
                                 } else {
                                    Console.warnConfig("Value of 'auto-wear' isn't a boolean", "Shop");
                                 }
                              }

                              if (var35 != null) {
                                 if (StringUtil.isBoolean(var35.getValue())) {
                                    var27.setUnbreakable(Boolean.parseBoolean(var35.getValue()));
                                 } else {
                                    Console.warnConfig("Value of 'auto-unbreakable' isn't a boolean", "Shop");
                                 }
                              }

                              if (var36 != null) {
                                 ((AbstractShopProduct)var27).Gv = var36.getValue();
                              }

                              var14.products.add(var27);
                           }
                        }
                     }

                     if (var16 != null) {
                        for (Tree var52 : var16.getTreeChilds()) {
                           AbstractShopPrice var56 = null;
                           Config var60 = var52.getConfigChild("spawner");
                           Config var64 = var52.getConfigChild("amount");
                           Config var67 = var52.getConfigChild("amount-perm");
                           if (var60 != null && var60.getValue() != null) {
                              Optional var70 = Registry.DROP_TYPE.get(var60.getValue());
                              if (var60.getValue().startsWith("ITEM#")) {
                                 ItemStack var72 = ItemStackUtil.parseItemStack(StringUtil.replaceFirst(var60.getValue(), "ITEM#", ""));
                                 if (var72 != null) {
                                    ImplBasicItemShopPrice var75 = new ImplBasicItemShopPrice(var14);
                                    var56 = var75;
                                    var75.item = var72;
                                 } else {
                                    Console.warnConfig("Invalid material " + var60.getValue(), "Shop");
                                 }
                              } else if (var70.isPresent()) {
                                 ImplSpawnerItemShopPrice var73 = new ImplSpawnerItemShopPrice(var14);
                                 var56 = var73;
                                 var73.dropType = (DropType)var70.get();
                              } else {
                                 Console.warnConfig("Unknown spawner '" + var60.getValue() + "'!", "Shop");
                              }
                           }

                           if (var56 == null) {
                              Console.warnConfig("Failed to add a price because the spawner is missing", "Shop");
                           } else {
                              if (var64 != null && var64.getValue() != null) {
                                 if (StringUtil.isInt(var64.getValue())) {
                                    var56.setGeneralAmount(Integer.valueOf(var64.getValue()));
                                 } else {
                                    Console.warnConfig("Value of 'amount' isn't numeric", "Shop");
                                 }
                              }

                              if (var67 != null && var67.getValue() != null) {
                                 if (StringUtil.isInt(var67.getValue())) {
                                    ((AbstractShopPrice)var56).Gp = Integer.valueOf(var67.getValue());
                                 } else {
                                    Console.warnConfig("Value of 'amount-perm' isn't numeric", "Shop");
                                 }
                              }

                              var14.prices.add(var56);
                           }
                        }
                     }

                     if (var14.getProducts().isEmpty()) {
                        Console.warnConfig("Failed to add a item product because it hasn't any products", "Shop");
                     } else {
                        if (var17 != null && var17.getValue() != null) {
                           ItemStack var48 = ItemStackUtil.parseItemStack(var17.getValue());
                           if (var48 != null) {
                              if (var48.getItemMeta() != null) {
                                 var14.setIcon(var48);
                              } else {
                                 Console.warnConfig("It's not possible to use the material '" + var9 + "'!", "Shop");
                              }
                           } else {
                              Console.warnConfig("The material '" + var17.getValue() + "' doesn't exists!", "Shop");
                           }
                        }

                        for (Config var53 : var19) {
                           if (var53.getValue() != null) {
                              String[] var57 = var53.getValue().split("\\:");
                              if (var57.length >= 2) {
                                 Enchantment var61 = BukkitUtil.parseEnchantment(var57[0]);
                                 if (var61 != null) {
                                    if (StringUtil.isInt(var57[1])) {
                                       int var65 = Integer.valueOf(var57[1]);
                                       ItemMeta var68 = var14.getDynamicIcon().get().getItemMeta();
                                       var68.addEnchant(var61, var65, true);
                                       var14.getDynamicIcon().get().setItemMeta(var68);
                                    } else {
                                       Console.warnConfig("'" + var57[1] + "' is not a number!", "Shop");
                                    }
                                 } else {
                                    Console.warnConfig("Unknown EnchantmentType '" + var57[0] + "'!", "Shop");
                                 }
                              } else {
                                 Console.warnConfig("Incorrect construction at 'icon-enchantment'. (correct: <enchantment type>:<level>)", "Shop");
                              }
                           }
                        }

                        if (var18 != null && var18.getValue() != null) {
                           if (StringUtil.isInt(var18.getValue())) {
                              var14.setCapsMultiply(Integer.valueOf(var18.getValue()));
                           } else {
                              Console.warnConfig("Value of 'caps-multiply' isn't numeric", "Shop");
                           }
                        }

                        if (var22 != null && var22.getValue() != null) {
                           if (StringUtil.isInt(var22.getValue())) {
                              var14.setForceSlot(Integer.parseInt(var22.getValue()));
                           } else {
                              Console.warnConfig("Value of 'force-slot' isn't numeric", "Shop");
                           }
                        }

                        if (var23 != null && var23.getValue() != null) {
                           if (StringUtil.isBoolean(var23.getValue())) {
                              var14.setKeptOnDeath(Boolean.parseBoolean(var23.getValue()));
                           } else {
                              Console.warnConfig("Value of 'keep-on-death' isn't a boolean", "Shop");
                           }
                        }

                        if (var24 != null && var24.getValue() != null) {
                           if (StringUtil.isBoolean(var24.getValue())) {
                              var14.setOneTimePurchase(Boolean.parseBoolean(var24.getValue()));
                           } else {
                              Console.warnConfig("Value of 'one-time-purchase' isn't a boolean", "Shop");
                           }
                        }

                        if (var21 != null && var21.getValue() != null) {
                           var14.setRawBuyPermissionId(var21.getValue());
                        }

                        if (var20 != null) {
                           String[] var50 = var20.getValue().split(" ");
                           if (var50.length >= 2) {
                              if (StringUtil.isInt(var50[1])) {
                                 String var54 = var50[0];
                                 int var58 = Integer.parseInt(var50[1]);
                                 ImplBuyGroup var62 = (ImplBuyGroup)Registry.BUY_GROUP.get(var54).orElse(null);
                                 if (var62 == null) {
                                    Registry.BUY_GROUP.put(var54, var62 = new ImplBuyGroup(var54));
                                 }

                                 if (!var62.levels.containsKey(var58)) {
                                    var62.levels.put(var58, new ArrayList());
                                 }

                                 var14.setBuyGroupLevel(var58);
                                 var14.setBuyGroup(var62);
                              } else {
                                 Console.warnConfig("'level-of-item' of 'buy-group' isn't numeric", "Shop");
                              }
                           } else {
                              Console.warnConfig("Incorrect construction at 'buy-group'. (correct: <group name> <level of item>)", "Shop");
                           }
                        }

                        var7.Gm.add(var14);

                        for (AbstractShopProduct var55 : var14.products) {
                           Registry.SHOP_PRODUCT_BY_UUID.put(var55.getId(), var55);
                           Consumer<Material> var59 = var1x -> {
                              Collection var2x = (Collection)Registry.SHOP_PRODUCTS_BY_MATERIAL.get(var1x).orElse(null);
                              if (var2x == null) {
                                 var2x = new ArrayList();
                                 Registry.SHOP_PRODUCTS_BY_MATERIAL.put(var1x, var2x);
                              }

                              var2x.add(var55);
                           };
                           if (var55 instanceof AbstractItemShopProduct) {
                              ItemStack[] var63 = ((AbstractItemShopProduct)var55).getItemStacks();

                              for (ItemStack var74 : var63) {
                                 var59.accept(var74.getType());
                                 if (Version.getInfo().getMajorVersion() >= 13) {
                                    MaterialDyeGroup var76 = MaterialDyeGroup.fromMaterial(var74.getType());
                                    if (var76 != null) {
                                       var76.getMaterials().forEach(var59);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               Registry.SHOP_PAGE.put(var7.getName(), var7);
            }
         }

         Registry.BUY_GROUP.getValues().forEach(ImplBuyGroup::freeze);
         var0.getFile().delete();
      }
   }
}
