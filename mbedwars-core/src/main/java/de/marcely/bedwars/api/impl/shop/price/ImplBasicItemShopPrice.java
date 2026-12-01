package de.marcely.bedwars.api.impl.shop.price;

import de.marcely.bedwars.api.game.shop.price.BasicItemShopPrice;
import de.marcely.bedwars.api.game.shop.price.ShopPriceType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.shop.AbstractItemShopPrice;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;

public final class ImplBasicItemShopPrice extends AbstractItemShopPrice implements BasicItemShopPrice, Cloneable {
   public ItemStack item;

   public ImplBasicItemShopPrice(ImplShopItem var1) {
      super(var1);
   }

   public ShopPriceType getType() {
      return ShopPriceType.ITEM;
   }

   public String getDisplayName(CommandSender var1) {
      return MaterialUtil.formatName(this.item.getType());
   }

   public String getDisplayName(@Nullable CommandSender var1, int var2) {
      return MaterialUtil.formatName(this.item.getType());
   }

   public ItemStack getDisplayItem(Player var1) {
      return this.item.clone();
   }

   public int getGeneralAmount() {
      return this.item.getAmount();
   }

   public boolean setGeneralAmount(int var1) {
      this.item.setAmount(var1);
      return true;
   }

   public ItemStack[] getItemStacks() {
      return new ItemStack[]{this.item.clone()};
   }

   @Override
   public void setItemStack(ItemStack var1) {
      Validate.notNull(var1, "itemStack");
      Validate.isTrue(var1.hasItemMeta(), "No ItemMeta");
      this.item = var1.clone();
   }

   public ImplBasicItemShopPrice cloneBasicItemPrice() {
      ImplBasicItemShopPrice var1 = (ImplBasicItemShopPrice)super.clonePrice();
      var1.item = this.item != null ? this.item.clone() : null;
      return var1;
   }
}
