package de.marcely.bedwars.config.shop;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.api.game.shop.BuyGroup;
import de.marcely.bedwars.api.game.shop.layout.ShopLayout;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutType;
import de.marcely.bedwars.api.game.shop.price.ShopPriceType;
import de.marcely.bedwars.api.game.shop.product.ShopProductType;
import de.marcely.bedwars.api.game.spawner.DropType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.DynamicItemStack;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.YamlConfigurationDescriptor;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.api.impl.shop.price.ImplBasicItemShopPrice;
import de.marcely.bedwars.api.impl.shop.product.ImplBasicItemShopProduct;
import de.marcely.bedwars.api.impl.shop.ImplBuyGroup;
import de.marcely.bedwars.api.impl.shop.product.ImplCommandShopProduct;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;
import de.marcely.bedwars.api.impl.shop.ImplShopPage;
import de.marcely.bedwars.api.impl.shop.price.ImplSpawnerItemShopPrice;
import de.marcely.bedwars.api.impl.shop.product.ImplSpawnerItemShopProduct;
import de.marcely.bedwars.api.impl.shop.product.ImplSpecialItemShopProduct;
import de.marcely.bedwars.arena.picker.CachedArenaCondition;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.config.legacy.OldShopConfig;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.shop.AbstractShopPrice;
import de.marcely.bedwars.shop.AbstractShopProduct;
import de.marcely.bedwars.util.ColorUtil;
import de.marcely.bedwars.util.Util;

public final class ShopConfig {
   public static String layoutName = ShopLayoutType.NORMAL.getLayout().getName();
   public static String bedrockLayoutName = "equally";

   public static void load() {
      Registry.SHOP_PAGE.clear();
      Registry.SHOP_ITEM.clear();
      Registry.BUY_GROUP.clear();
      Registry.SHOP_PRODUCT_BY_UUID.clear();
      Registry.SHOP_PRODUCTS_BY_MATERIAL.clear();
      Registry.BUY_GROUP.clear();
      if (!Files.shopFile.exists()) {
         if (Files.legacyShopFile.exists()) {
            OldShopConfig.migrate();
            save();
            return;
         }

         DefaultShopConfig.generateDefaults();
      }

      YamlConfiguration var0 = new YamlConfiguration();

      try {
         BufferedReader var1 = java.nio.file.Files.newBufferedReader(Files.shopFile.toPath(), StandardCharsets.UTF_8);

         try {
            var0.load(var1);
         } catch (Throwable var31) {
            if (var1 != null) {
               try {
                  var1.close();
               } catch (Throwable var30) {
                  var31.addSuppressed(var30);
               }
            }

            throw var31;
         }

         if (var1 != null) {
            var1.close();
         }
      } catch (Exception var32) {
         var32.printStackTrace();
         return;
      }

      String var33 = var0.getString("layout-name");
      String var2 = var0.getString("layout-name-bedrock");
      List<String> var3 = var0.getStringList("stacked-buygroups");
      if (var33 != null) {
         layoutName = var33;
      }

      if (var2 != null) {
         bedrockLayoutName = var2;
      }

      if (var3 != null) {
         for (String var5 : var3) {
            getOrCreateBuyGroup(var5).setStacked(true);
         }
      }

      ConfigurationSection var34 = Util.getConfigSection(var0, "pages");
      if (var34 != null) {
         for (String var36 : var34.getKeys(false)) {
            ConfigurationSection var37 = Util.getConfigSection(var34, var36);
            if (var37 != null) {
               ImplShopPage var38 = new ImplShopPage(var36);
               String var6 = var37.getString("icon");
               int var7 = var37.getInt("force-slot", -1);
               if (var6 != null) {
                  DynamicItemStack var8 = DynamicItemStack.from(var6);
                  if (var8 != null) {
                     if (var8.get().getItemMeta() != null) {
                        var38.setDynamicIcon(var8);
                     } else {
                        Console.warnConfig("It's not possible to use the material '" + var6 + "'!", "Shop");
                     }
                  } else {
                     Console.warnConfig("The material '" + var6 + "' doesn't exists!", "Shop");
                  }
               }

               if (var7 > 0) {
                  var38.setForceSlot(var7);
               }

               for (ConfigurationSection var10 : Util.getConfigSectionList(var37, "items")) {
                  String var11 = var10.getString("icon", "STONE");
                  DynamicItemStack var12 = DynamicItemStack.from(var11);
                  String var13 = var10.getString("name", "");
                  String var14 = var10.getString("id");
                  boolean var15 = false;
                  if (var14 == null) {
                     var14 = ImplShopItem.generateId(var38, var13, var12 != null ? var12.get() : null);
                     var15 = true;
                  } else if (Registry.SHOP_ITEM.containsKey(var14)) {
                     Console.warnConfig("Failed to add item \"" + var13 + "\" as the id \"" + var14 + "\" is already taken", "Shop");
                     continue;
                  }

                  ImplShopItem var16 = new ImplShopItem(var14, var15, var38, var13);
                  String var17 = var10.getString("restriction");
                  ConfigurationSection var18 = var10.getConfigurationSection("buy-group");
                  List<ConfigurationSection> var19 = Util.getConfigSectionList(var10, "products");
                  List<ConfigurationSection> var20 = Util.getConfigSectionList(var10, "prices");

                  for (ConfigurationSection var22 : var19) {
                     AbstractShopProduct var23 = null;
                     UUID var24 = UUID.randomUUID();
                     String var25 = var22.getString("type", "");
                     ShopProductType var26 = ShopProductType.getById(var25);
                     if (var25.trim().isEmpty()) {
                        Console.warnConfig("Failed to add a product to item \"" + var16.getName() + "\" as the the \"type\" config is missing!", "Shop");
                     } else if (var26 == null) {
                        Console.warnConfig("Failed to add a product to item \"" + var16.getName() + "\" as \"" + var25 + "\" is not a valid type!", "Shop");
                     } else {
                        switch (var26) {
                           case ITEM:
                              ImplBasicItemShopProduct var52 = new ImplBasicItemShopProduct(var16, var24);
                              String var57 = var22.getString("material", "");
                              if (var57.trim().isEmpty()) {
                                 Console.warnConfig("Failed to add a product to item \"" + var16.getName() + "\" as the the \"material\" config is missing!", "Shop");
                                 continue;
                              }

                              DynamicItemStack var60 = DynamicItemStack.from(var57);
                              if (var60 == null) {
                                 Console.warnConfig("Failed to add a product; \"" + var57 + "\" is not a valid material", "Shop");
                                 continue;
                              }

                              if (var60.get().getItemMeta() == null) {
                                 Console.warnConfig("Failed to add a product; \"" + var57 + "\" is not allowed and could crash the plugin", "Shop");
                                 continue;
                              }

                              var52.Gw = var60;
                              var23 = var52;
                              break;
                           case SPECIAL_ITEM:
                              ImplSpecialItemShopProduct var51 = new ImplSpecialItemShopProduct(var16, var24);
                              String var56 = var22.getString("special-id", "");
                              if (var56.trim().isEmpty()) {
                                 Console.warnConfig("Failed to add a product to item \"" + var16.getName() + "\" as the the \"special-id\" config is missing!", "Shop");
                                 continue;
                              }

                              var51.Gx = var56;
                              var23 = var51;
                              break;
                           case SPAWNER_ITEM:
                              ImplSpawnerItemShopProduct var50 = new ImplSpawnerItemShopProduct(var16, var24);
                              String var55 = var22.getString("spawner-id", "");
                              Optional var29 = Registry.DROP_TYPE.get(var55);
                              if (var55.trim().isEmpty()) {
                                 Console.warnConfig("Failed to add a product to item \"" + var16.getName() + "\" as the the \"spawner-id\" config is missing!", "Shop");
                                 continue;
                              }

                              if (!var29.isPresent()) {
                                 Console.warnConfig("Failed to add a product; \"" + var55 + "\" is not present within the spawners config file", "Shop");
                                 continue;
                              }

                              var50.dropType = (DropType)var29.get();
                              var23 = var50;
                              break;
                           case COMMAND:
                              ImplCommandShopProduct var27 = new ImplCommandShopProduct(var16, var24);
                              String var28 = var22.getString("command", null);
                              if (var28 == null) {
                                 Console.warnConfig("Failed to add a product to item \"" + var16.getName() + "\" as the the \"command\" config is missing!", "Shop");
                                 continue;
                              }

                              var27.command = var28;
                              var27.asConsole = var22.getBoolean("as-console", false);
                              var23 = var27;
                        }

                        var23.setAmount(var22.getInt("amount", 1));
                        var23.setAutoWear(var22.getBoolean("auto-wear", false));
                        var23.setUnbreakable(var22.getBoolean("unbreakable", false));
                        ((AbstractShopProduct)var23).Gv = var22.getString("display-name", null);
                        var16.products.add(var23);
                     }
                  }

                  for (ConfigurationSection var42 : var20) {
                     AbstractShopPrice var44 = null;
                     String var46 = var42.getString("type", "");
                     ShopPriceType var47 = ShopPriceType.getById(var46);
                     if (var46.trim().isEmpty()) {
                        Console.warnConfig("Failed to add a price to item \"" + var16.getName() + "\" as the the \"type\" config is missing!", "Shop");
                     } else if (var47 == null) {
                        Console.warnConfig("Failed to add a price to item \"" + var16.getName() + "\" as \"" + var46 + "\" is not a valid type!", "Shop");
                     } else {
                        switch (var47) {
                           case SPAWNER_ITEM:
                              ImplSpawnerItemShopPrice var49 = new ImplSpawnerItemShopPrice(var16);
                              String var54 = var42.getString("spawner-id", "");
                              Optional var59 = Registry.DROP_TYPE.get(var54);
                              if (var54.trim().isEmpty()) {
                                 Console.warnConfig("Failed to add a price to item \"" + var16.getName() + "\" as the the \"spawner-id\" config is missing!", "Shop");
                                 continue;
                              }

                              if (!var59.isPresent()) {
                                 Console.warnConfig("Failed to add a price; \"" + var54 + "\" is not present within the spawners config file", "Shop");
                                 continue;
                              }

                              var49.dropType = (DropType)var59.get();
                              var44 = var49;
                              break;
                           case ITEM:
                              ImplBasicItemShopPrice var48 = new ImplBasicItemShopPrice(var16);
                              String var53 = var42.getString("material", "");
                              if (var53.trim().isEmpty()) {
                                 Console.warnConfig("Failed to add a price to item \"" + var16.getName() + "\" as the the \"material\" config is missing!", "Shop");
                                 continue;
                              }

                              ItemStack var58 = ItemStackUtil.parseItemStack(var53);
                              if (var58 == null) {
                                 Console.warnConfig("Failed to add a price; \"" + var53 + "\" is not a valid material", "Shop");
                                 continue;
                              }

                              if (var58.getItemMeta() == null) {
                                 Console.warnConfig("Failed to add a price; \"" + var53 + "\" is not allowed and could crash the plugin", "Shop");
                                 continue;
                              }

                              var48.item = var58;
                              var44 = var48;
                        }

                        var44.setGeneralAmount(var42.getInt("amount", 1));
                        ((AbstractShopPrice)var44).Gp = var42.isInt("amount-perm") ? var42.getInt("amount-perm") : null;
                        var16.prices.add(var44);
                     }
                  }

                  if (var16.getProducts().isEmpty()) {
                     Console.warnConfig("Failed to add the item \"" + var16.getName() + "\", as it seems to have no products", "Shop");
                  } else {
                     if (var12 != null) {
                        if (var12.get().getItemMeta() != null) {
                           var16.setDynamicIcon(var12);
                        } else {
                           Console.warnConfig("Failed to set icon \"" + var11 + "\"; It's not allowed and could crash the plugin", "Shop");
                        }
                     } else {
                        Console.warnConfig("Invalid icon \"" + var11 + "\"! Check the icon of the item \"" + var16.getName() + "\"", "Shop");
                     }

                     var16.setCapsMultiply(var10.getInt("caps-multiply", 1));
                     var16.setForceSlot(var10.getInt("force-slot", -1) >= 0 ? var10.getInt("force-slot") : null);
                     var16.setKeptOnDeath(var10.getBoolean("keep-on-death"));
                     var16.setOneTimePurchase(var10.getBoolean("one-time-purchase"));
                     var16.setRawBuyPermissionId(var10.getString("permission-id", null));
                     if (var10.isList("description")) {
                        var16.setConfigDescription(String.join("\n", var10.getStringList("description")));
                     } else {
                        var16.setConfigDescription(var10.getString("description"));
                     }

                     if (var17 != null) {
                        var16.setCachedRestriction(
                           new CachedArenaCondition(
                              var17,
                              var2x -> Console.warnConfig(
                                 "Failed to add restriction on \""
                                    + var16.getName()
                                    + "\". The condition you entered, \""
                                    + var17
                                    + "\" does not seem to be formatted correctly ("
                                    + var2x.getMessage()
                                    + "). Please check your syntax!",
                                 "Shop"
                              )
                           )
                        );
                     }

                     if (var18 != null) {
                        String var41 = var18.getString("name", null);
                        int var43 = var18.getInt("level", 0);
                        if (var41 == null) {
                           Console.warnConfig("Failed to add a buy-group for \"" + var16.getName() + "\", as the \"name\" config is missing", "Shop");
                           continue;
                        }

                        if (!var18.isInt("level")) {
                           Console.warnConfig("Failed to add a buy-group for \"" + var16.getName() + "\", as the \"level\" config is missing", "Shop");
                           continue;
                        }

                        ImplBuyGroup var45 = getOrCreateBuyGroup(var41);
                        if (!var45.levels.containsKey(var43)) {
                           var45.levels.put(var43, new ArrayList());
                        }

                        var16.setBuyGroupLevel(var43);
                        var16.setBuyGroup(var45);
                     }

                     var38.addItem(var16);
                  }
               }

               Registry.SHOP_PAGE.put(var38.getName(), var38);
            }
         }
      }

      Registry.BUY_GROUP.getValues().forEach(ImplBuyGroup::freeze);
   }

   public static void save() {
      YamlConfigurationDescriptor var0 = new YamlConfigurationDescriptor();
      var0.addComment("Wiki Page: https://s.marcely.de/mbww7");
      var0.addComment("#### IMPORTANT #### #");
      var0.addComment("Names surrounded with % will be taken from the messages file.");
      var0.addComment("Make sure when creating something new to remove the %!");
      var0.addComment("################### #");
      var0.addEmptyLine();
      var0.addComment("Change the layout of the shop here");
      var0.addComment("The purpose of a layout is to order and display all the pages & items");
      var0.addComment("You are able to choose between:");

      for (PluginEntry var2 : Registry.SHOP_LAYOUT.getValues()) {
         ShopLayout var3 = (ShopLayout)var2.get();
         ArrayList<String> var4 = new ArrayList<>();
         if (var3.getType() == ShopLayoutType.PLUGIN) {
            var4.add("Custom");
         }

         if (var3.isBeta()) {
            var4.add("Beta");
         }

         if (var4.isEmpty()) {
            var0.addComment(" - " + var3.getName());
         } else {
            var0.addComment(" - " + var3.getName() + " (" + String.join(", ", var4.stream().toArray(String[]::new)) + ") ");
         }
      }

      var0.set("layout-name", layoutName);
      var0.addEmptyLine();
      var0.addComment("You may also display players playing Minecraft's Bedrock Edition a different layout");
      var0.addComment("Use \"equally\" to display the same layout as with the \"layout-name\" config");
      var0.set("layout-name-bedrock", bedrockLayoutName);
      var0.addEmptyLine();
      var0.addComment("Specify here which buygroups should display in single slot Buygroups here will only display one");
      var0.addComment("item at a time. You will need to purchase an item for the next one in line to be visiable");
      var0.set("stacked-buygroups", Registry.BUY_GROUP.getValues().stream().filter(ImplBuyGroup::isStacked).map(BuyGroup::getName).collect(Collectors.toList()));
      var0.addEmptyLine();
      var0.addComment("Configure the pages, items, products and prices here");
      MemoryConfiguration var19 = new MemoryConfiguration();

      for (ImplShopPage var22 : Registry.SHOP_PAGE.getValues()) {
         MemoryConfiguration var23 = new MemoryConfiguration();
         ArrayList var5 = new ArrayList();
         var23.set("icon", var22.getDynamicIcon().getInput());
         var23.set("force-slot", var22.getForceSlot());

         for (ImplShopItem var7 : var22.Gm) {
            MemoryConfiguration var8 = new MemoryConfiguration();
            ArrayList var9 = new ArrayList();
            ArrayList var10 = new ArrayList();
            if (!var7.isIdAutogenerated()) {
               var8.set("id", var7.getId());
            }

            if (!var7.getName().trim().isEmpty()) {
               var8.set("name", ColorUtil.untranslateColorCodes(var7.getName()));
            }

            var8.set("icon", var7.getDynamicIcon().getInput());
            if (var7.getDescription() != null) {
               var8.set("description", var7.getConfigDescription());
            }

            if (var7.getCapsMultiply() != 1) {
               var8.set("caps-multiply", var7.getCapsMultiply());
            }

            if (var7.getBuyGroupImpl() != null) {
               MemoryConfiguration var11 = new MemoryConfiguration();
               var11.set("name", var7.getBuyGroupImpl().getName());
               var11.set("level", var7.getBuyGroupLevel());
               var8.set("buy-group", var11);
            }

            if (var7.isKeptOnDeath()) {
               var8.set("keep-on-death", true);
            }

            if (var7.isOneTimePurchase()) {
               var8.set("one-time-purchase", true);
            }

            if (var7.getForceSlot() != null) {
               var8.set("force-slot", var7.getForceSlot());
            }

            for (AbstractShopProduct var12 : var7.products) {
               MemoryConfiguration var13 = new MemoryConfiguration();
               var13.set("type", var12.getType().getId());
               switch (var12.getType()) {
                  case ITEM:
                     ImplBasicItemShopProduct var30 = (ImplBasicItemShopProduct)var12;
                     DynamicItemStack var15 = var30.Gw.clone();
                     var15.get().setAmount(1);
                     var13.set("material", var15.getInput());
                     break;
                  case SPECIAL_ITEM:
                     ImplSpecialItemShopProduct var29 = (ImplSpecialItemShopProduct)var12;
                     var13.set("special-id", var29.Gx);
                     break;
                  case SPAWNER_ITEM:
                     ImplSpawnerItemShopProduct var28 = (ImplSpawnerItemShopProduct)var12;
                     var13.set("spawner-id", var28.dropType.getId());
                     break;
                  case COMMAND:
                     ImplCommandShopProduct var14 = (ImplCommandShopProduct)var12;
                     var13.set("command", var14.getCommand());
                     var13.set("as-console", var14.isAsConsole());
               }

               if (var12.Gv != null) {
                  var13.set("display-name", var12.Gv);
               }

               if (var12.isAutoWear()) {
                  var13.set("auto-wear", true);
               }

               if (var12.isUnbreakable()) {
                  var13.set("unbreakable", true);
               }

               var13.set("amount", var12.getAmount());
               var9.add(var13);
            }

            for (AbstractShopPrice var26 : var7.prices) {
               MemoryConfiguration var27 = new MemoryConfiguration();
               var27.set("type", var26.getType().getId());
               switch (var26.getType()) {
                  case SPAWNER_ITEM:
                     ImplSpawnerItemShopPrice var32 = (ImplSpawnerItemShopPrice)var26;
                     var27.set("spawner-id", var32.getDropType().getId());
                     break;
                  case ITEM:
                     ImplBasicItemShopPrice var31 = (ImplBasicItemShopPrice)var26;
                     ItemStack var33 = var31.item.clone();
                     var33.setAmount(1);
                     var27.set("material", var33);
               }

               var27.set("amount", var26.getGeneralAmount());
               if (var26.Gp != null) {
                  var27.set("amount-perm", var26.Gp);
               }

               var10.add(var27);
            }

            var8.set("products", var9);
            var8.set("prices", var10);
            var0.addEmptyLine(var8);
            var5.add(var8);
         }

         var23.set("items", var5);
         var0.addEmptyLine(var23);
         var19.set(var22.getName(), var23);
      }

      var0.set("pages", var19);

      try {
         BufferedWriter var20 = java.nio.file.Files.newBufferedWriter(Files.shopFile.toPath(), StandardCharsets.UTF_8);

         try {
            var20.write(var0.saveToString());
         } catch (Throwable var17) {
            if (var20 != null) {
               try {
                  var20.close();
               } catch (Throwable var16) {
                  var17.addSuppressed(var16);
               }
            }

            throw var17;
         }

         if (var20 != null) {
            var20.close();
         }
      } catch (IOException var18) {
         var18.printStackTrace();
      }
   }

   @Nullable
   public static ShopLayout getLayoutForPlayer(Player var0) {
      String var1 = layoutName;
      if (!bedrockLayoutName.equalsIgnoreCase("equally") && Helper.get().isBedrockPlayer(var0)) {
         var1 = bedrockLayoutName;
      }

      Optional var2 = Registry.SHOP_LAYOUT.get(var1);
      return var2.isPresent() ? (ShopLayout)((PluginEntry)var2.get()).get() : null;
   }

   private static ImplBuyGroup getOrCreateBuyGroup(String var0) {
      Optional var1 = Registry.BUY_GROUP.get(var0);
      if (var1.isPresent()) {
         return (ImplBuyGroup)var1.get();
      }

      ImplBuyGroup var2 = new ImplBuyGroup(var0);
      Registry.BUY_GROUP.put(var0, var2);
      return var2;
   }
}
