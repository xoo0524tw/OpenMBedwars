package de.marcely.bedwars.shop;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerShopProductGivingDetermineEvent;
import de.marcely.bedwars.api.event.player.PlayerShopProductGivingDetermineEvent.ExecutableCommand;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.product.ItemShopProduct;
import de.marcely.bedwars.api.game.shop.product.ShopProductType;
import de.marcely.bedwars.api.game.upgrade.TeamEnchantment;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import java.util.Collection;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.nbt.CompoundValue;
import de.marcely.bedwars.nbt.value.IntArrayValue;
import de.marcely.bedwars.nbt.value.IntValue;
import de.marcely.bedwars.nbt.ValueBase;

public abstract class AbstractItemShopProduct extends AbstractShopProduct implements ItemShopProduct {
   private static final String Gr = "mbw-shop-product-id";

   public AbstractItemShopProduct(ImplShopItem var1) {
      super(var1);
   }

   public AbstractItemShopProduct(ImplShopItem var1, UUID var2) {
      super(var1, var2);
   }

   protected abstract boolean supportsTeamDye();

   public ItemStack[] getItemStacks() {
      return this.getItemStacks(null);
   }

   public void setItemStack(ItemStack var1) {
      throw new UnsupportedOperationException("You may not change the ItemStack of a " + this.getType().name());
   }

   @Override
   protected PlayerShopProductGivingDetermineEvent fireGivingDetermineEvent(Player var1, @Nullable Team var2, @Nullable Arena var3, int var4) {
      ItemStack[] var5;
      if (var4 <= 0) {
         var5 = new ItemStack[0];
      } else {
         de.marcely.bedwars.arena.Arena var6 = var3 != null ? (de.marcely.bedwars.arena.Arena)var3.getNative() : null;
         ItemStack[] var7 = this.getItemStacks(var1);
         var5 = new ItemStack[var7.length];

         for (int var8 = 0; var8 < var7.length; var8++) {
            ItemStack var9 = var7[var8];
            ItemBuilder var10 = ItemBuilder.of(var9);
            if (ConfigValue.dye_block && this.supportsTeamDye() && var2 != null) {
               var10.dye(var2);
            }

            var10.amount(var10.amount() * var4);
            ShopItem var11 = this.getItem();
            UUID var12 = this.getId();
            if (!var10.hasName()) {
               String var13 = var11.getDisplayName(var1);
               if (!var13.isEmpty()) {
                  var10.name(ChatColor.WHITE + var13);
               }
            }

            if (this.isUnbreakable()) {
               var10.unbreakable();
            }

            if (var2 != null && var6 != null) {
               Collection<TeamEnchantment> var17 = var6.getTeamsHandler().getEnchantmentsForItem(var2, var9);
               if (var17 != null) {
                  for (TeamEnchantment var15 : var17) {
                     var10.addEnchant(var15.getEnchantment(), var15.getLevel() + var10.enchantLevel(var15.getEnchantment()), true);
                  }

                  writeUpgradeEnchantsNbt(var10.getInternalMeta(), var17);
               }
            }

            if (this.getType() != ShopProductType.SPAWNER_ITEM) {
               Version.getHandler()
                  .setCustomTag(
                     var10.getInternalMeta(),
                     "mbw-shop-product-id",
                     new IntArrayValue(new long[]{var12.getMostSignificantBits(), var12.getLeastSignificantBits()})
                  );
            }

            var5[var8] = var10.build();
         }
      }

      PlayerShopProductGivingDetermineEvent var16 = new PlayerShopProductGivingDetermineEvent(
         var1, var2, var3, var4, this, var5, new ExecutableCommand[0], null
      );
      Bukkit.getPluginManager().callEvent(var16);
      return var16;
   }

   public ItemStack applyPickupFormatting(ItemStack var1, Player var2, @Nullable Team var3) {
      ShopItem var4 = this.getItem();
      UUID var5 = this.getId();
      ItemBuilder var6 = ItemBuilder.of(var1);
      if (ConfigValue.dye_block && ConfigValue.redye_blocks_onpickup && var3 != null) {
         var6.dye(var3);
      }

      String var7 = var4.getDisplayName(var2);
      if (!var7.isEmpty()) {
         var6.name(ChatColor.WHITE + var7);
      }

      Version.getHandler()
         .setCustomTag(var6.getInternalMeta(), "mbw-shop-product-id", new IntArrayValue(new long[]{var5.getMostSignificantBits(), var5.getLeastSignificantBits()}));
      return var6.build();
   }

   public static void writeUpgradeEnchantsNbt(ItemMeta var0, Collection<TeamEnchantment> var1) {
      CompoundValue var2 = new CompoundValue();
      var1.forEach(var1x -> var2.put(var1x.getEnchantment().getName(), new IntValue(var1x.getLevel())));
      Version.getHandler().setCustomTag(var0, "mbw-upgrade-enchants", var2);
   }

   @Nullable
   public static AbstractItemShopProduct fromItemMeta(ItemMeta var0) {
      ValueBase var1 = Version.getHandler().getCustomTag(var0, "mbw-shop-product-id");
      if (var1 == null) {
         return null;
      }

      long[] var2 = var1.asLongArray();
      return (AbstractItemShopProduct)Registry.SHOP_PRODUCT_BY_UUID.get(new UUID(var2[0], var2[1])).orElse(null);
   }
}
