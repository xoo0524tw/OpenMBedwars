package de.marcely.bedwars.config.shop;

import com.google.common.collect.ImmutableMap;
import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayout;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayout;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.YamlConfigurationDescriptor;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.logging.Level;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.shop.upgrade.AbstractUpgradeShopLayoutHandler;

public final class ShopLayoutsPropertiesConfig {
   public static Map<String, ConfigurationSection> unloadedLayoutProperties = new HashMap<>();
   public static Message shopGuiTitle = Message.ofString("%ItemShop%");
   public static boolean shopGuiTitleAsPage = true;
   public static Map<ShopPage, Message> shopGuiTitlesByPage = Collections.emptyMap();
   public static Message upgradeShopGuiTitle = Message.ofString("%UpgradeShop%");
   public static ItemStack unqueuedTrapIcon = XMaterial.LIGHT_GRAY_STAINED_GLASS.parseItem();

   public static void load() {
      if (!Files.shopLayoutsPropertiesFile.exists()) {
         save();
      } else {
         YamlConfiguration var0 = new YamlConfiguration();

         try {
            Service.parallelFileIO.read(Files.shopLayoutsPropertiesFile, var1 -> var0.load(var1));
         } catch (Exception var2) {
            var2.printStackTrace();
            return;
         }

         unloadedLayoutProperties.clear();
         readCategoryProperties(var0, "shop", Registry.SHOP_LAYOUT, (var0x, var1) -> var0x.getHandler().readConfigProperties(var1), ShopLayout::getName, ShopLayoutsPropertiesConfig::readGlobalShopProperties);
         readCategoryProperties(
            var0,
            "upgrade-shop",
            Registry.UPGRADE_SHOP_LAYOUT,
            (var0x, var1) -> var0x.getHandler().readConfigProperties(var1),
            UpgradeShopLayout::getName,
            ShopLayoutsPropertiesConfig::readGlobalUpgradeShopProperties
         );
         saveWithExisting(var0);
      }
   }

   private static <T> void readCategoryProperties(
      Configuration var0,
      String var1,
      Registry<String, PluginEntry<T>> var2,
      BiConsumer<T, ConfigurationSection> var3,
      Function<T, String> var4,
      Consumer<ConfigurationSection> var5
   ) {
      ConfigurationSection var6 = var0.getConfigurationSection(var1);
      if (var6 != null) {
         for (String var8 : var6.getKeys(false)) {
            ConfigurationSection var9 = var6.getConfigurationSection(var8);
            if (var9 != null) {
               if (var8.equalsIgnoreCase("global")) {
                  var5.accept(var9);
               } else {
                  T var10 = var2.get(var8).map(PluginEntry::get).orElse(null);
                  if (var10 == null) {
                     unloadedLayoutProperties.put(var1 + "." + var8.toLowerCase(Locale.ENGLISH), var9);
                  } else {
                     try {
                        var3.accept(var10, var9);
                     } catch (Exception var12) {
                        MBedwars.instance.getLogger().log(Level.SEVERE, "Failed to read layout properties for " + (String)var4.apply(var10), var12);
                     }
                  }
               }
            }
         }
      }
   }

   public static void save() {
      saveWithExisting((Configuration)null);
   }

   private static void saveWithExisting(@Nullable Configuration var0) {
      YamlConfigurationDescriptor var1 = new YamlConfigurationDescriptor();
      var1.addComment("########################");
      var1.addComment("# Visit the wiki page for further info: https://s.marcely.de/mbww19");
      var1.addComment("########################");
      var1.addEmptyLine();
      var1.addEmptyLine();
      AtomicBoolean var2 = new AtomicBoolean(var0 == null);
      writeCategoryProperties(
         var1,
         "shop",
         "Shop",
         var0,
         var2,
         Registry.SHOP_LAYOUT,
         (var0x, var1x) -> var0x.getHandler().writeConfigProperties(var1x),
         ShopLayout::getName,
         ShopLayoutsPropertiesConfig::writeGlobalShopProperties
      );
      var1.addEmptyLine();
      var1.addEmptyLine();
      writeCategoryProperties(
         var1,
         "upgrade-shop",
         "Upgrade Shop",
         var0,
         var2,
         Registry.UPGRADE_SHOP_LAYOUT,
         (var0x, var1x) -> var0x.getHandler().writeConfigProperties(var1x),
         UpgradeShopLayout::getName,
         ShopLayoutsPropertiesConfig::writeGlobalUpgradeShopProperties
      );
      if (var2.get()) {
         try {
            Service.parallelFileIO.writeAtomic(Files.shopLayoutsPropertiesFile, var1x -> var1x.write(var1.saveToString()));
         } catch (Exception var4) {
            Console.warnConfig("Failed to save the file", "Shop Layout Properties");
            var4.printStackTrace();
         }
      }
   }

   private static <T> void writeCategoryProperties(
      YamlConfigurationDescriptor var0,
      String var1,
      String var2,
      @Nullable Configuration var3,
      AtomicBoolean var4,
      Registry<String, PluginEntry<T>> var5,
      BiConsumer<T, ConfigurationSection> var6,
      Function<T, String> var7,
      Supplier<ConfigurationSection> var8
   ) {
      var0.addComment("####### " + var2 + " #######");
      String var9 = var1 + ".global";
      ConfigurationSection var10 = (ConfigurationSection)var8.get();
      var0.set(var9, var10);
      if (!var4.get() && var3 != null && hasMissingKeys(var3.getConfigurationSection(var9), var10)) {
         var4.set(true);
      }

      Iterator<T> var16 = var5.getValues().stream().map(PluginEntry::get).iterator();

      while (var16.hasNext()) {
         T var17 = var16.next();
         String var11 = (String)var7.apply(var17);
         String var12 = var1 + "." + var11.toLowerCase(Locale.ENGLISH);

         try {
            MemoryConfiguration var13 = new MemoryConfiguration();
            var6.accept(var17, var13);
            if (!var13.getKeys(false).isEmpty()) {
               var0.set(var12, var13);
               if (var3 != null && !var4.get()) {
                  ConfigurationSection var14 = var3.getConfigurationSection(var12);
                  if (hasMissingKeys(var14, var13)) {
                     var4.set(true);
                  }
               }
            }
         } catch (Exception var15) {
            MBedwars.instance.getLogger().log(Level.SEVERE, "Failed to save layout properties for " + var11, var15);
         }
      }

      for (Entry var19 : unloadedLayoutProperties.entrySet()) {
         if (((String)var19.getKey()).startsWith(var1 + ".")) {
            var0.set((String)var19.getKey(), var19.getValue());
         }
      }
   }

   public static void loadShopLayoutProperties(ShopLayout var0) {
      loadOrUpdateLayoutProperties("shop", var0.getName(), var1 -> var0.getHandler().readConfigProperties(var1), var1 -> var0.getHandler().writeConfigProperties(var1));
   }

   public static void loadUpgradeShopLayoutProperties(UpgradeShopLayout var0) {
      loadOrUpdateLayoutProperties("upgrade-shop", var0.getName(), var1 -> var0.getHandler().readConfigProperties(var1), var1 -> var0.getHandler().writeConfigProperties(var1));
   }

   private static <T> void loadOrUpdateLayoutProperties(String var0, String var1, Consumer<ConfigurationSection> var2, Consumer<ConfigurationSection> var3) {
      try {
         ConfigurationSection var4 = unloadedLayoutProperties.get(var0 + "." + var1.toLowerCase(Locale.ENGLISH));
         if (var4 != null) {
            var2.accept(var4);
         }

         MemoryConfiguration var5 = new MemoryConfiguration();
         var3.accept(var5);
         if (var5.getKeys(false).isEmpty()) {
            return;
         }

         if (hasMissingKeys(var4, var5)) {
            save();
         }
      } catch (Exception var6) {
         MBedwars.instance.getLogger().log(Level.SEVERE, "Failed to post init read/update layout properties for " + var1, var6);
      }
   }

   private static boolean hasMissingKeys(@Nullable ConfigurationSection var0, ConfigurationSection var1) {
      if (var0 == null) {
         return true;
      }

      for (String var3 : var1.getKeys(false)) {
         if (!var0.contains(var3)) {
            return true;
         }
      }

      return false;
   }

   private static ConfigurationSection writeGlobalShopProperties() {
      MemoryConfiguration var0 = new MemoryConfiguration();
      var0.set("gui-title", shopGuiTitle.getInputString());
      var0.set("gui-title-as-page", shopGuiTitleAsPage);
      MemoryConfiguration var1 = new MemoryConfiguration();

      for (Entry var3 : shopGuiTitlesByPage.entrySet()) {
         var1.set(((ShopPage)var3.getKey()).getName(), ((Message)var3.getValue()).getInputString());
      }

      var0.set("gui-titles-by-page", var1);
      return var0;
   }

   private static void readGlobalShopProperties(ConfigurationSection var0) {
      shopGuiTitle = Message.ofString(var0.getString("gui-title", shopGuiTitle.getInputString()));
      shopGuiTitleAsPage = var0.getBoolean("gui-title-as-page", shopGuiTitleAsPage);
      ConfigurationSection var1 = var0.getConfigurationSection("gui-titles-by-page");
      if (var1 != null) {
         HashMap var2 = new HashMap();

         for (String var4 : var1.getKeys(false)) {
            Optional var5 = Registry.SHOP_PAGE.get(var4);
            if (var5.isPresent()) {
               var2.put((ShopPage)var5.get(), Message.ofString(var1.getString(var4)));
            } else {
               Console.warnConfig("Unknown shop page: " + var4, "Shop Layout Properties");
            }
         }

         shopGuiTitlesByPage = ImmutableMap.copyOf(var2);
      }
   }

   private static ConfigurationSection writeGlobalUpgradeShopProperties() {
      MemoryConfiguration var0 = new MemoryConfiguration();
      var0.set("gui-title", upgradeShopGuiTitle.getInputString());
      var0.set("unqueued-trap-icon", ItemStackUtil.serializeItemStack(unqueuedTrapIcon));
      return var0;
   }

   private static void readGlobalUpgradeShopProperties(ConfigurationSection var0) {
      upgradeShopGuiTitle = Message.ofString(var0.getString("gui-title", upgradeShopGuiTitle.getInputString()));
      unqueuedTrapIcon = AbstractUpgradeShopLayoutHandler.readItemStack(var0, "unqueued-trap-icon", unqueuedTrapIcon);
   }
}
