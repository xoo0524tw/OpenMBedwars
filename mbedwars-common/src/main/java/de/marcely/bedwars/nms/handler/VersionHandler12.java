package de.marcely.bedwars.nms.handler;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.gui.VillagerOffer;
import de.marcely.bedwars.tools.gui.type.VillagerGUI;
import java.util.ArrayList;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.AbstractArrow.PickupStatus;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantRecipe;

public abstract class VersionHandler12 extends VersionHandler10 {
   public VersionHandler12(int var1) {
      super(var1);
   }

   public abstract void fireworkBoost(Player var1, ItemStack var2);

   @Override
   public void sendActionBar(Player var1, String var2) {
      var1.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(var2));
   }

   @Override
   public String getLocale(Player var1) {
      return var1.getLocale();
   }

   @Override
   public void sendTitle(Player var1, String var2, String var3, int var4, int var5, int var6) {
      var1.sendTitle(var2, var3, var4, var5, var6);
   }

   @Nullable
   @Override
   public Sound getSound(String var1) {
      var1 = Helper.get().replaceFirst(var1, "MINECRAFT:", "");

      try {
         return Sound.valueOf(var1.replace('.', '_'));
      } catch (IllegalArgumentException var3) {
         return null;
      }
   }

   @Override
   public float getEntityWidth(Entity var1) {
      return (float)var1.getWidth();
   }

   @Override
   public float getEntityHeight(Entity var1) {
      return (float)var1.getHeight();
   }

   @Override
   public void openVillagerGUI(VillagerGUI var1, Player var2) {
      Merchant var3 = Bukkit.createMerchant(var1.getTitle());
      ArrayList var4 = new ArrayList();

      for (VillagerOffer var6 : var1.getOffers()) {
         MerchantRecipe var7 = new MerchantRecipe(var6.getResult(), Integer.MAX_VALUE);
         var7.addIngredient(var6.getFirstPrice());
         if (var6.hasSecondPrice()) {
            var7.addIngredient(var6.getSecondPrice());
         }

         var4.add(var7);
      }

      var3.setRecipes(var4);
      var2.openMerchant(var3, true);
   }

   @Override
   public void setArrowPickupable(Arrow var1, boolean var2) {
      var1.setPickupStatus(var2 ? PickupStatus.ALLOWED : PickupStatus.DISALLOWED);
   }
}
