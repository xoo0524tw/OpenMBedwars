package de.marcely.bedwars.api.impl.shop.product;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.game.shop.product.ShopProductType;
import de.marcely.bedwars.api.game.shop.product.SpecialItemShopProduct;
import de.marcely.bedwars.api.game.specialitem.SpecialItem;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.api.impl.item.ImplCustomSpecialItem;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.shop.AbstractItemShopProduct;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;

public final class ImplSpecialItemShopProduct extends AbstractItemShopProduct implements SpecialItemShopProduct, Cloneable {
   public String Gx;
   public int Gq = 1;

   public ImplSpecialItemShopProduct(ImplShopItem var1) {
      super(var1);
   }

   public ImplSpecialItemShopProduct(ImplShopItem var1, UUID var2) {
      super(var1, var2);
   }

   public ShopProductType getType() {
      return ShopProductType.SPECIAL_ITEM;
   }

   @Override
   protected boolean supportsTeamDye() {
      return false;
   }

   public int getAmount() {
      return this.Gq;
   }

   public boolean setAmount(int var1) {
      this.Gq = Integer.max(1, var1);
      return true;
   }

   public ItemStack[] getItemStacks(@Nullable Player var1) {
      SpecialItem var2 = this.getSpecialItem();
      if (var2 == null) {
         return new ItemStack[0];
      }

      ItemStack var3 = var2.getItemStack();
      var3.setAmount(this.Gq);
      return new ItemStack[]{var3};
   }

   @Override
   protected String getFallbackDisplayName(@Nullable CommandSender var1) {
      SpecialItem var2 = this.getSpecialItem();
      return var2 != null ? var2.getName(var1) : "No special item under id";
   }

   public SpecialItem getSpecialItem() {
      Optional var1 = Registry.SPECIAL_ITEM.get(this.Gx);
      return var1.isPresent() ? (SpecialItem)((PluginEntry)var1.get()).get() : null;
   }

   public String getSpecialItemId() {
      return this.Gx;
   }

   public void setSpecialItem(SpecialItem var1) {
      Validate.notNull(var1, "item");
      this.Gx = var1.getId();
   }

   public void setSpecialItemId(String var1) {
      Validate.notNull(var1, "specialItemId");
      this.Gx = var1;
   }

   @Override
   public ItemStack applyPickupFormatting(ItemStack var1, Player var2, @Nullable Team var3) {
      SpecialItem var4 = this.getSpecialItem();
      var1 = super.applyPickupFormatting(var1, var2, var3);
      if (var4 != null) {
         var1 = ImplCustomSpecialItem.tagItemStack(var1, this.getSpecialItemId());
      }

      return var1;
   }

   public ImplSpecialItemShopProduct cloneSpecialItemProduct() {
      return (ImplSpecialItemShopProduct)super.cloneProduct();
   }
}
