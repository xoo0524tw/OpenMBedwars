package de.marcely.bedwars.api.impl.shop.price;

import de.marcely.bedwars.api.game.shop.price.ShopPriceType;
import de.marcely.bedwars.api.game.shop.price.SpawnerItemShopPrice;
import de.marcely.bedwars.api.game.spawner.DropType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.shop.AbstractItemShopPrice;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;

public final class ImplSpawnerItemShopPrice extends AbstractItemShopPrice implements SpawnerItemShopPrice, Cloneable {
   public DropType dropType;
   public int Gq;

   public ImplSpawnerItemShopPrice(ImplShopItem var1) {
      super(var1);
   }

   public ShopPriceType getType() {
      return ShopPriceType.SPAWNER_ITEM;
   }

   public String getDisplayName(CommandSender var1) {
      return this.dropType.getName(var1);
   }

   public String getDisplayName(@Nullable CommandSender var1, int var2) {
      return this.dropType.getName(var1, var2);
   }

   public ItemStack getDisplayItem(Player var1) {
      ItemStack var2 = this.dropType.getIcon();
      var2.setAmount(this.Gq);
      return var2;
   }

   public int getGeneralAmount() {
      return this.Gq;
   }

   public boolean setGeneralAmount(int var1) {
      this.Gq = Integer.max(1, var1);
      return true;
   }

   public ItemStack[] getItemStacks() {
      ItemStack[] var1 = this.dropType.getDroppingMaterials();

      for (ItemStack var5 : var1) {
         var5.setAmount(var5.getAmount() * this.Gq);
      }

      return var1;
   }

   @Override
   public int getHoldingAmount(Player var1, @Nullable ItemStack[] var2) {
      if (this.dropType.getCustomHandler() != null) {
         try {
            return Math.max(0, this.dropType.getCustomHandler().getHoldingAmount(var1) / this.getAmount(var1));
         } catch (Exception var4) {
            var4.printStackTrace();
            return 0;
         }
      } else {
         return super.getHoldingAmount(var1, var2);
      }
   }

   @Override
   public int getMissingAmount(Player var1, @Nullable ItemStack[] var2) {
      if (this.dropType.getCustomHandler() != null) {
         try {
            return Math.max(0, this.getAmount(var1) - this.dropType.getCustomHandler().getHoldingAmount(var1));
         } catch (Exception var4) {
            var4.printStackTrace();
            return 0;
         }
      } else {
         return super.getMissingAmount(var1, var2);
      }
   }

   @Override
   public boolean take(Player var1, int var2, @Nullable ItemStack[] var3) {
      if (this.dropType.getCustomHandler() != null) {
         try {
            this.dropType.getCustomHandler().take(var1, var2 * this.getAmount(var1));
            return true;
         } catch (Exception var5) {
            var5.printStackTrace();
            return false;
         }
      } else {
         return super.take(var1, var2, var3);
      }
   }

   public DropType getDropType() {
      return this.dropType;
   }

   public void setDropType(DropType var1) {
      Validate.notNull(var1, "dropType");
      this.dropType = var1;
   }

   public ImplSpawnerItemShopPrice cloneSpawnerItemPrice() {
      return (ImplSpawnerItemShopPrice)super.clonePrice();
   }
}
