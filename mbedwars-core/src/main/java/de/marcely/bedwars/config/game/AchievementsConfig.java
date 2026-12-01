package de.marcely.bedwars.config.game;

import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.product.ItemShopProduct;
import de.marcely.bedwars.api.game.shop.product.ShopProduct;
import de.marcely.bedwars.api.player.PlayerAchievement;
import de.marcely.bedwars.tools.YamlConfigurationDescriptor;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.legacy.OldAchievementsConfig;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;

public final class AchievementsConfig {
   public static ShopItem bestBowShopItem = null;

   public static void load() {
      if (!Files.achievementsFile.exists()) {
         if (Files.legacyAchievementsFile.exists()) {
            OldAchievementsConfig.migrate();
         }

         save();
      } else {
         YamlConfiguration var0 = new YamlConfiguration();

         try {
            BufferedReader var1 = java.nio.file.Files.newBufferedReader(Files.achievementsFile.toPath(), StandardCharsets.UTF_8);

            try {
               var0.load(var1);
            } catch (Throwable var19) {
               if (var1 != null) {
                  try {
                     var1.close();
                  } catch (Throwable var18) {
                     var19.addSuppressed(var18);
                  }
               }

               throw var19;
            }

            if (var1 != null) {
               var1.close();
            }
         } catch (Exception var20) {
            var20.printStackTrace();
         }

         for (String var2 : var0.getKeys(false)) {
            PlayerAchievement var3 = (PlayerAchievement)Registry.PLAYER_ACHIEVEMENT.get(var2).orElse(null);
            if (var3 != null) {
               ConfigurationSection var4 = var0.getConfigurationSection(var2);
               var3.setEnabled(var4.getBoolean("enabled", true));
            }
         }

         double var22 = 0.0;
         int var23 = 0;

         for (ShopPage var5 : Registry.SHOP_PAGE.getValues()) {
            for (ShopItem var7 : var5.getItems()) {
               for (ShopProduct var9 : var7.getProducts()) {
                  if (var9 instanceof ItemShopProduct) {
                     ItemStack[] var10 = ((ItemShopProduct)var9).getItemStacks();

                     for (ItemStack var14 : var10) {
                        if (var14.getType() == Material.BOW) {
                           int var15 = var14.getEnchantments().values().stream().reduce(0, Integer::sum);
                           double var16 = Version.getHandler().getEffectiveItemDamage(var14);
                           if (var22 < var16 || var22 == var16 && var15 >= var23) {
                              var23 = var15;
                              var22 = var16;
                              bestBowShopItem = var7;
                           }
                        }
                     }
                  }
               }
            }
         }

         save();
      }
   }

   public static void save() {
      YamlConfigurationDescriptor var0 = new YamlConfigurationDescriptor();
      var0.addComment("########################");
      var0.addComment("# Visit the wiki page for further info: https://s.marcely.de/mbww21");
      var0.addComment("########################");
      var0.addEmptyLine();
      var0.addEmptyLine();

      for (PlayerAchievement var2 : Registry.PLAYER_ACHIEVEMENT.getValues()) {
         ConfigurationSection var3 = var0.createSection(var2.getId());
         var3.set("enabled", var2.isEnabled());
      }

      try {
         BufferedWriter var7 = java.nio.file.Files.newBufferedWriter(Files.achievementsFile.toPath(), StandardCharsets.UTF_8);

         try {
            var7.write(var0.saveToString());
         } catch (Throwable var5) {
            if (var7 != null) {
               try {
                  var7.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }
            }

            throw var5;
         }

         if (var7 != null) {
            var7.close();
         }
      } catch (IOException var6) {
         var6.printStackTrace();
      }
   }
}
