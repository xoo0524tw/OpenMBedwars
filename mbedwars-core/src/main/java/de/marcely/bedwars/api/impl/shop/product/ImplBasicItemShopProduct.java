package de.marcely.bedwars.api.impl.shop.product;

import de.marcely.bedwars.api.game.shop.product.BasicItemShopProduct;
import de.marcely.bedwars.api.game.shop.product.ShopProductType;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.DynamicItemStack;
import de.marcely.bedwars.tools.Validate;
import java.util.UUID;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.material.MItemStack;
import de.marcely.bedwars.compat.material.MMaterial;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.shop.AbstractItemShopProduct;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;

public final class ImplBasicItemShopProduct extends AbstractItemShopProduct implements BasicItemShopProduct, Cloneable {
   public DynamicItemStack Gw;

   public ImplBasicItemShopProduct(ImplShopItem var1) {
      super(var1);
   }

   public ImplBasicItemShopProduct(ImplShopItem var1, UUID var2) {
      super(var1, var2);
   }

   public ImplBasicItemShopProduct(ImplShopItem var1, MMaterial var2, int var3) {
      this(var1);
      this.Gw = DynamicItemStack.from(MItemStack.create(var2, var3));
   }

   public ImplBasicItemShopProduct(ImplShopItem var1, XMaterial var2, int var3) {
      this(var1);
      this.Gw = DynamicItemStack.from(MItemStack.create(var2, var3));
   }

   public ImplBasicItemShopProduct(ImplShopItem var1, ItemStack var2) {
      this(var1);
      this.Gw = DynamicItemStack.from(var2);
   }

   public ShopProductType getType() {
      return ShopProductType.ITEM;
   }

   @Override
   protected boolean supportsTeamDye() {
      return true;
   }

   public int getAmount() {
      return this.Gw.get().getAmount();
   }

   public boolean setAmount(int var1) {
      this.Gw.get().setAmount(var1);
      return true;
   }

   public ItemStack[] getItemStacks(@Nullable Player var1) {
      return var1 == null ? new ItemStack[]{this.Gw.getClone()} : new ItemStack[]{this.Gw.getClone(var1)};
   }

   @Override
   public void setItemStack(ItemStack var1) {
      Validate.notNull(var1, "itemStack");
      this.setDynamicItemStack(DynamicItemStack.from(var1));
   }

   public DynamicItemStack getDynamicItemStack() {
      return this.Gw;
   }

   public void setDynamicItemStack(DynamicItemStack var1) {
      Validate.notNull(var1, "is");
      Validate.isTrue(var1.get().hasItemMeta(), "No ItemMeta");
      this.unregisterProduct();
      this.Gw = var1.clone();
      this.registerProduct();
   }

   @Override
   protected String getFallbackDisplayName(@Nullable CommandSender var1) {
      return MaterialUtil.formatName(this.Gw.get().getType());
   }

   public ImplBasicItemShopProduct cloneBasicItemProduct() {
      ImplBasicItemShopProduct var1 = (ImplBasicItemShopProduct)super.cloneProduct();
      var1.Gw = this.Gw != null ? this.Gw.clone() : null;
      return var1;
   }
}
