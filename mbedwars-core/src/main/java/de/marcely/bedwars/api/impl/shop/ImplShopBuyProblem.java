package de.marcely.bedwars.api.impl.shop;

import de.marcely.bedwars.api.event.player.PlayerBuyInShopEvent;
import de.marcely.bedwars.api.event.player.PlayerBuyInShopEvent.Problem;
import de.marcely.bedwars.api.event.player.PlayerBuyInShopEvent.DefaultProblem;
import de.marcely.bedwars.api.game.shop.price.ShopPrice;
import de.marcely.bedwars.tools.VarSound;
import java.lang.reflect.Field;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ImplShopBuyProblem extends PlayerBuyInShopEvent.Problem {
   private final Messages message;
   private final VarSound sound;

   public ImplShopBuyProblem(Messages var1, VarSound var2) {
      this.message = var1;
      this.sound = var2;
   }

   @Override
   public Plugin getPlugin() {
      return MBedwars.instance;
   }

   @Override
   public void handleNotification(PlayerBuyInShopEvent var1) {
      Player var2 = var1.getPlayer();
      if (this.message != null) {
         Message var3 = Message.of(this.message);
         if (this.message == Messages.TooFew_Materials) {
            ItemStack[] var4 = var2.getInventory().getContents();
            String var5 = "Nothing";
            int var6 = 0;

            for (ShopPrice var8 : var1.getItem().getPrices()) {
               int var9 = var8.getMissingAmount(var2, var4);
               if (var9 >= var6) {
                  var5 = var8.getDisplayName(var2);
                  var6 = var9;
               }
            }

            var3.withPlaceholder("missing-name", ChatColor.stripColor(var5)).withPlaceholder("missing-amount", var6);
         }

         var3.send(var2);
      }

      if (this.sound != null) {
         this.sound.play(var2);
      }
   }

   public static void initDefaults() {
      registerProblem(DefaultProblem.NOT_ENOUGH_ITEMS, Messages.TooFew_Materials, Sounds.VILLAGERSHOP_BUYFAIL_TOOFEWMATERIALS);
      registerProblem(DefaultProblem.NO_INVENTORY_SPACE, Messages.No_Inventory_Space, Sounds.VILLAGERSHOP_BUYFAIL_NO_INVENTORY_SPACE);
      registerProblem(DefaultProblem.INSUFFICIENT_PERMISSIONS, Messages.No_Permissions, Sounds.VILLAGERSHOP_BUYFAIL_INSUFFICIENT_PERMISSIONS);
      registerProblem(DefaultProblem.ONETIMEPURCHASE, Messages.OneTimePurchase, Sounds.VILLAGERSHOP_BUYFAIL_ONETIMEPURCHASE);
      registerProblem(DefaultProblem.BUYGROUP, Messages.Shop_BuyGroup_Buy_LowerTier, Sounds.VILLAGERSHOP_BUYFAIL_BUYGROUP);
      registerProblem(DefaultProblem.NOT_IN_RUNNING_ARENA, Messages.Shop_Player_Not_In_Running_Arena, Sounds.VILLAGERSHOP_BUYFAIL_NOT_IN_RUNNING_ARENA);
      registerProblem(DefaultProblem.SILENT, null, null);
   }

   public static void registerProblem(DefaultProblem var0, Messages var1, VarSound var2) {
      try {
         Field var3 = DefaultProblem.class.getDeclaredField("instance");
         var3.setAccessible(true);
         var3.set(var0, new ImplShopBuyProblem(var1, var2));
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }
}
