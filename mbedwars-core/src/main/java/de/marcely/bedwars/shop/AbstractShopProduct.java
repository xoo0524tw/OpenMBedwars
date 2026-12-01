package de.marcely.bedwars.shop;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerShopProductGivingDetermineEvent;
import de.marcely.bedwars.api.event.player.PlayerShopProductGivingDetermineEvent.ExecutableCommand;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.product.ShopProduct;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.nbt.ValueBase;

public abstract class AbstractShopProduct implements ShopProduct, Cloneable {
   public ImplShopItem Go;
   private final UUID Gs;
   private boolean Gt = false;
   private boolean Gu = false;
   public String Gv;

   public AbstractShopProduct(ImplShopItem var1) {
      this(var1, UUID.randomUUID());
   }

   public AbstractShopProduct(ImplShopItem var1, UUID var2) {
      this.Go = var1;
      this.Gs = var2;
   }

   protected abstract String getFallbackDisplayName(@Nullable CommandSender var1);

   protected abstract PlayerShopProductGivingDetermineEvent fireGivingDetermineEvent(Player var1, @Nullable Team var2, @Nullable Arena var3, int var4);

   public ShopItem getItem() {
      return this.Go;
   }

   public UUID getId() {
      return this.Gs;
   }

   public String getDisplayName(@Nullable CommandSender var1) {
      return this.Gv == null ? this.getFallbackDisplayName(var1) : Message.ofString(this.Gv).done(var1);
   }

   public boolean isAutoWear() {
      return this.Gt;
   }

   public void setAutoWear(boolean var1) {
      this.Gt = var1;
   }

   public boolean isUnbreakable() {
      return this.Gu;
   }

   public void setUnbreakable(boolean var1) {
      this.Gu = var1;
   }

   public ItemStack[] getGivingItems(Player var1, @Nullable Team var2, @Nullable Arena var3, int var4) {
      return this.fireGivingDetermineEvent(var1, var2, var3, var4).getGivingItems();
   }

   public void give(Player var1, @Nullable Team var2, @Nullable Arena var3, int var4) {
      this.give(var1, var2, var3, var4, null);
   }

   public void give(Player var1, @Nullable Team var2, @Nullable Arena var3, int var4, @Nullable Integer var5) {
      PlayerShopProductGivingDetermineEvent var6 = this.fireGivingDetermineEvent(var1, var2, var3, var4);

      for (ItemStack var10 : var6.getGivingItems()) {
         if (!this.isAutoWear() || !BukkitUtil.equipArmor(var1, var10)) {
            BukkitUtil.giveItem(var1, var10, true, var5 != null ? var5 : -1);
         }
      }

      for (int var13 = 0; var13 < var4; var13++) {
         for (ExecutableCommand var11 : var6.getExecutingCommands()) {
            if (var11.isAsConsole()) {
               Bukkit.dispatchCommand(Bukkit.getConsoleSender(), var11.getCommand());
            } else {
               Bukkit.dispatchCommand(var1, var11.getCommand());
            }
         }
      }

      if (var6.getCallingDropTypeHandler() != null) {
         try {
            var6.getCallingDropTypeHandler().give(var1, var4);
         } catch (Exception var12) {
            var12.printStackTrace();
         }
      }
   }

   public void forEachMaterial(Consumer<Material> var1) {
      if (this instanceof AbstractItemShopProduct) {
         for (ItemStack var5 : ((AbstractItemShopProduct)this).getItemStacks()) {
            var1.accept(var5.getType());
            if (Version.getInfo().getMajorVersion() >= 13) {
               MaterialDyeGroup var6 = MaterialDyeGroup.fromMaterial(var5.getType());
               if (var6 != null) {
                  for (Material var8 : var6.getMaterials()) {
                     if (var8 != var5.getType()) {
                        var1.accept(var8);
                     }
                  }
               }
            }
         }
      }
   }

   public void registerProduct() {
      if (!this.Go.isClone() && this.Go.exists()) {
         Registry.SHOP_PRODUCT_BY_UUID.put(this.Gs, this);
         this.forEachMaterial(var1 -> Registry.SHOP_PRODUCTS_BY_MATERIAL.compute(var1, var1x -> {
            if (var1x == null) {
               var1x = new ArrayList();
            } else if (var1x.contains(this)) {
               return var1x;
            }

            var1x.add(this);
            return var1x;
         }));
      }
   }

   public void unregisterProduct() {
      if (!this.Go.isClone() && this.Go.exists()) {
         Registry.SHOP_PRODUCT_BY_UUID.remove(this.Gs, this);
         this.forEachMaterial(var1 -> Registry.SHOP_PRODUCTS_BY_MATERIAL.compute(var1, var1x -> {
            if (var1x == null) {
               return null;
            }

            var1x.remove(this);
            return var1x.isEmpty() ? null : var1x;
         }));
      }
   }

   public AbstractShopProduct cloneProduct() {
      try {
         return (AbstractShopProduct)super.clone();
      } catch (CloneNotSupportedException var2) {
         var2.printStackTrace();
         return null;
      }
   }

   @Nullable
   public static Map<Enchantment, Integer> readUpgradeEnchantsNbt(ItemMeta var0) {
      ValueBase var1 = Version.getHandler().getCustomTag(var0, "mbw-upgrade-enchants");
      if (var1 == null) {
         return null;
      }

      HashMap var2 = new HashMap();

      for (Entry var4 : var1.asEntries()) {
         var2.put(Enchantment.getByName((String)var4.getKey()), ((ValueBase)var4.getValue()).asInt());
      }

      return var2;
   }
}
