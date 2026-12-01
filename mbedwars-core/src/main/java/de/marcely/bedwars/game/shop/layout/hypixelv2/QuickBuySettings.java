package de.marcely.bedwars.game.shop.layout.hypixelv2;

import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Arrays;
import lombok.Generated;

public final class QuickBuySettings {
   private ShopItem[] items;
   private boolean isDefault;
   private boolean isSharedRef;

   private QuickBuySettings(ShopItem[] var1, boolean var2, boolean var3) {
      this.items = var1;
      this.isDefault = var2;
      this.isSharedRef = var3;
   }

   public int size() {
      return this.items.length;
   }

   public ShopItem get(int var1) {
      return this.items[var1];
   }

   public void set(int var1, @Nullable ShopItem var2) {
      if (!Util.equalsBy(this.items[var1], var2, ShopItem::getOriginal)) {
         this.unsetDefault();
         this.items[var1] = var2;
      }
   }

   public ShopItem[] getAll() {
      this.unsetSharedRef();
      return this.items;
   }

   private void unsetDefault() {
      if (this.isDefault) {
         this.isDefault = false;
         this.unsetSharedRef();
      }
   }

   private void unsetSharedRef() {
      if (this.isSharedRef) {
         this.items = Arrays.copyOf(this.items, this.size());
         this.isSharedRef = false;
      }
   }

   static QuickBuySettings fromLoaded(ShopItem[] var0) {
      return new QuickBuySettings(var0, false, false);
   }

   static QuickBuySettings fromDefault(ShopItem[] var0, boolean var1) {
      return new QuickBuySettings(var0, true, var1);
   }

   @Generated
   public boolean isDefault() {
      return this.isDefault;
   }
}
