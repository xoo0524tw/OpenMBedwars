package de.marcely.bedwars.shop;

import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.price.ShopPrice;
import org.bukkit.entity.Player;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;

public abstract class AbstractShopPrice implements ShopPrice, Cloneable {
   public ImplShopItem Go;
   public Integer Gp = null;

   public AbstractShopPrice(ImplShopItem var1) {
      this.Go = var1;
   }

   public ShopItem getItem() {
      return this.Go;
   }

   public int getAmount(Player var1) {
      return this.Gp != null && Permissions.CUSTOM_PRICE_IN_SHOP.has(var1) ? this.Gp : this.getGeneralAmount();
   }

   public AbstractShopPrice clonePrice() {
      try {
         return (AbstractShopPrice)super.clone();
      } catch (CloneNotSupportedException var2) {
         var2.printStackTrace();
         return null;
      }
   }
}
