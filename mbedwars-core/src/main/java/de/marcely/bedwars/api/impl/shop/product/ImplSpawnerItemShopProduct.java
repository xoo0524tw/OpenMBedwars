package de.marcely.bedwars.api.impl.shop.product;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerShopProductGivingDetermineEvent;
import de.marcely.bedwars.api.event.player.PlayerShopProductGivingDetermineEvent.ExecutableCommand;
import de.marcely.bedwars.api.game.shop.product.ShopProductType;
import de.marcely.bedwars.api.game.shop.product.SpawnerItemShopProduct;
import de.marcely.bedwars.api.game.spawner.DropType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.UUID;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.shop.AbstractItemShopProduct;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;

public final class ImplSpawnerItemShopProduct extends AbstractItemShopProduct implements SpawnerItemShopProduct, Cloneable {
   public DropType dropType;
   public int Gq = 1;

   public ImplSpawnerItemShopProduct(ImplShopItem var1) {
      super(var1);
   }

   public ImplSpawnerItemShopProduct(ImplShopItem var1, UUID var2) {
      super(var1, var2);
   }

   public ShopProductType getType() {
      return ShopProductType.SPAWNER_ITEM;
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
      ItemStack[] var2 = this.dropType.getDroppingMaterials();

      for (ItemStack var6 : var2) {
         var6.setAmount(this.Gq);
      }

      return var2;
   }

   @Override
   protected String getFallbackDisplayName(@Nullable CommandSender var1) {
      return this.dropType.getName(var1);
   }

   @Override
   protected PlayerShopProductGivingDetermineEvent fireGivingDetermineEvent(Player var1, @Nullable Team var2, @Nullable Arena var3, int var4) {
      return this.dropType.getCustomHandler() != null
         ? new PlayerShopProductGivingDetermineEvent(var1, var2, var3, var4, this, new ItemStack[0], new ExecutableCommand[0], this.dropType.getCustomHandler())
         : super.fireGivingDetermineEvent(var1, var2, var3, var4);
   }

   public DropType getDropType() {
      return this.dropType;
   }

   public void setDropType(DropType var1) {
      Validate.notNull(var1, "dropType");
      this.dropType = var1;
   }

   public ImplSpawnerItemShopProduct cloneSpawnerItemProduct() {
      return (ImplSpawnerItemShopProduct)super.cloneProduct();
   }
}
