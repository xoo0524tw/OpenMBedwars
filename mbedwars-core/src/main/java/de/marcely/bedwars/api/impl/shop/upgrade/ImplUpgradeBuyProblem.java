package de.marcely.bedwars.api.impl.shop.upgrade;

import de.marcely.bedwars.api.event.player.PlayerBuyUpgradeEvent;
import de.marcely.bedwars.api.event.player.PlayerBuyUpgradeEvent.Problem;
import de.marcely.bedwars.api.event.player.PlayerBuyUpgradeEvent.DefaultProblem;
import de.marcely.bedwars.tools.VarSound;
import java.lang.reflect.Field;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class ImplUpgradeBuyProblem extends PlayerBuyUpgradeEvent.Problem {
   private final Messages message;
   private final VarSound sound;

   public ImplUpgradeBuyProblem(Messages var1, VarSound var2) {
      this.message = var1;
      this.sound = var2;
   }

   @Override
   public Plugin getPlugin() {
      return MBedwars.instance;
   }

   @Override
   public void handleNotification(PlayerBuyUpgradeEvent var1) {
      if (this.message != null) {
         Player var2 = var1.getPlayer();
         Message var3 = Message.of(this.message);
         if (this.message == Messages.UpgradeShop_TooFew_Materials) {
            DropType var4 = (DropType)var1.getUpgradeLevel().getPriceDropType();
            String var5 = ChatColor.stripColor(var4.getName(var2));
            int var6 = var1.getUpgradeLevel().getPriceAmount(var2);
            int var7 = Math.max(0, var6 - var4.getHoldingAmount(var2));
            var3.withPlaceholder("missing-name", ChatColor.stripColor(var5)).withPlaceholder("missing-amount", var7);
         }

         var3.send(var2);
         this.sound.play(var2);
      }
   }

   public static void initDefaults() {
      registerProblem(DefaultProblem.NOT_ENOUGH_ITEMS, Messages.UpgradeShop_TooFew_Materials, Sounds.UPGRADESHOP_BUYFAIL_TOOFEWMATERIALS);
      registerProblem(DefaultProblem.MAX_UPGRADE_VALUE, Messages.UpgradeShop_Max_Upgrade, Sounds.UPGRADESHOP_BUYFAIL_MAXLEVEL);
   }

   public static void registerProblem(DefaultProblem var0, Messages var1, VarSound var2) {
      try {
         Field var3 = DefaultProblem.class.getDeclaredField("instance");
         var3.setAccessible(true);
         var3.set(var0, new ImplUpgradeBuyProblem(var1, var2));
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }
}
