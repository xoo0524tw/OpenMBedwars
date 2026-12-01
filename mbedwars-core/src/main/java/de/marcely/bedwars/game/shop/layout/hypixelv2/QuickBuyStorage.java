package de.marcely.bedwars.game.shop.layout.hypixelv2;

import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.libraries.com.google.gson.JsonArray;
import de.marcely.bedwars.libraries.com.google.gson.JsonElement;
import de.marcely.bedwars.libraries.com.google.gson.JsonNull;
import de.marcely.bedwars.libraries.com.google.gson.JsonObject;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Optional;
import org.bukkit.Material;

public final class QuickBuyStorage {
   final HypixelV2ShopLayout layout;
   final QuickBuyDefaultGen defaultGen;

   QuickBuyStorage(HypixelV2ShopLayout var1) {
      this.layout = var1;
      this.defaultGen = new QuickBuyDefaultGen(var1);
   }

   QuickBuySettings load(@Nullable Arena var1, OpenEvent var2, int var3) {
      return this.load(var1, (PlayerProperties)var2.getPlayerProperties(), var3, var2.getPages(), true);
   }

   public QuickBuySettings load(@Nullable Arena var1, PlayerProperties var2, int var3, Collection<? extends ShopPage> var4, boolean var5) {
      try {
         ShopItem[] var6 = loadThrowableItems(var1, var2, var3, var4);
         if (var6 != null) {
            return QuickBuySettings.fromLoaded(var6);
         }
      } catch (Exception var7) {
         Console.warn("HyPixelV2 quick buy of " + var2.getPlayerUUID() + " got corrupted");
         var7.printStackTrace();
      }

      return var5 ? this.defaultGen.constructCloned(var3, var4) : this.defaultGen.contructUncloned(var3);
   }

   private static ShopItem[] loadThrowableItems(@Nullable Arena var0, PlayerProperties var1, int var2, Collection<? extends ShopPage> var3) {
      Optional var4 = var1.get("bedwars:shopdesign_hypixelv2_quickbuy");
      if (!var4.isPresent()) {
         return null;
      }

      JsonArray var5 = (JsonArray)Util.GSON.fromJson((String)var4.get(), JsonArray.class);
      if (var5 == null) {
         return null;
      }

      ShopItem[] var6 = new ShopItem[var2];

      for (int var7 = 0; var7 < Math.min(var5.size(), var2); var7++) {
         JsonElement var8 = var5.get(var7);
         if (!var8.isJsonNull()) {
            String var9 = null;
            Material var10 = null;
            if (var8.isJsonObject()) {
               JsonObject var11 = var8.getAsJsonObject();
               var9 = var11.get("name").getAsString();
               var10 = MaterialUtil.parseMaterial(var11.get("icon").getAsString());
            } else if (var8.isJsonPrimitive()) {
               var9 = var8.getAsString();
            }

            if (var9 != null) {
               var6[var7] = identifyItem(var0, var9, var10, var3);
            }
         }
      }

      if (var5.size() != var6.length) {
         saveItems(var1, var6);
      }

      return var6;
   }

   @Nullable
   private static ShopItem identifyItem(@Nullable Arena var0, String var1, @Nullable Material var2, Collection<? extends ShopPage> var3) {
      MaterialDyeGroup var4 = null;
      if (var2 != null && Version.getInfo().getMajorVersion() >= 13) {
         var4 = MaterialDyeGroup.fromMaterial(var2);
      }

      for (ShopPage var6 : var3) {
         for (ShopItem var8 : var6.getItems()) {
            ImplShopItem var9 = (ImplShopItem)var8.getOriginal();
            boolean var10 = (var2 == null || var9.getDynamicIcon().get().getType() == var2) && var9.getName().equals(var1);
            if (!var10 && var4 != null) {
               MaterialDyeGroup var11 = MaterialDyeGroup.fromMaterial(var9.getDynamicIcon().get().getType());
               if (var11 == var4) {
                  var10 = true;
               }
            }

            ArenaConditionGroup var12 = var9.getRestriction();
            if (var10 && (var0 == null || var12 == null || var12.check((de.marcely.bedwars.api.arena.Arena)var0.getApiArena()))) {
               return var8;
            }
         }
      }

      return null;
   }

   static void save(OpenEvent var0, QuickBuySettings var1) {
      save((PlayerProperties)var0.getPlayerProperties(), var1);
   }

   static void save(PlayerProperties var0, QuickBuySettings var1) {
      if (var1.isDefault()) {
         var0.remove("bedwars:shopdesign_hypixelv2_quickbuy");
      } else {
         saveItems(var0, var1.getAll());
      }
   }

   public static void saveItems(PlayerProperties var0, ShopItem[] var1) {
      JsonArray var2 = new JsonArray();
      int var3 = 0;

      for (ShopItem var7 : var1) {
         if (var7 == null) {
            var2.add(JsonNull.INSTANCE);
         } else {
            ImplShopItem var8 = (ImplShopItem)var7.getOriginal();
            JsonObject var9 = new JsonObject();
            var9.addProperty("name", var8.getName());
            var9.addProperty("icon", MaterialUtil.toConfigName(var8.getDynamicIcon().get().getType()));
            var2.add(var9);
            var3++;
         }
      }

      if (var3 >= 1) {
         var0.set("bedwars:shopdesign_hypixelv2_quickbuy", Util.GSON.toJson(var2));
      } else {
         var0.remove("bedwars:shopdesign_hypixelv2_quickbuy");
      }
   }
}
