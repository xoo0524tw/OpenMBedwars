package de.marcely.bedwars.api.impl.item;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.DynamicItemStack;
import de.marcely.bedwars.tools.Helper;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.placeholder.PlaceholderHook;
import de.marcely.bedwars.util.StringUtil;

public abstract class ImplDynamicItemStack implements DynamicItemStack {
   public ItemStack getClone() {
      return this.get().clone();
   }

   public ItemStack getClone(Player var1) {
      return this.get(var1).clone();
   }

   public DynamicItemStack clone() {
      throw new IllegalStateException();
   }

   @Nullable
   public static DynamicItemStack from(String var0) {
      ItemStack var1 = ItemStackUtil.parseItemStack(var0);
      if (var1 == null) {
         return null;
      } else {
         return Service.hookManager.getHook(PlaceholderHook.class) != null && StringUtil.containsPlaceholder(var0) ? new ImplDynamicItemStack.PlaceholderDynamicItemStack(var1, var0) : new ImplDynamicItemStack.StaticDynamicItemStack(var1);
      }
   }

   public static DynamicItemStack from(ItemStack var0) {
      return new ImplDynamicItemStack.StaticDynamicItemStack(var0);
   }

   public static final class PlaceholderDynamicItemStack extends ImplDynamicItemStack {
      private final ItemStack Eo;
      private final String Ep;

      public ItemStack get() {
         return this.Eo;
      }

      public ItemStack get(Player var1) {
         String var2 = Helper.get().replacePAPIPlaceholders(this.Ep, var1);
         ItemStack var3 = ItemStackUtil.parseItemStack(var2);
         return var3 != null ? var3 : this.Eo;
      }

      @Override
      public ItemStack getClone(Player var1) {
         String var2 = Helper.get().replacePAPIPlaceholders(this.Ep, var1);
         ItemStack var3 = ItemStackUtil.parseItemStack(var2);
         return var3 != null ? var3 : this.Eo.clone();
      }

      @Override
      public DynamicItemStack clone() {
         return new ImplDynamicItemStack.PlaceholderDynamicItemStack(this.Eo.clone(), this.Ep);
      }

      public boolean isDynamic() {
         return true;
      }

      @Override
      public String toString() {
         return this.Ep;
      }

      @Override
      public int hashCode() {
         return this.Ep.hashCode();
      }

      @Override
      public boolean equals(Object var1) {
         if (!(var1 instanceof ImplDynamicItemStack.PlaceholderDynamicItemStack)) {
            return false;
         }

         ImplDynamicItemStack.PlaceholderDynamicItemStack var2 = (ImplDynamicItemStack.PlaceholderDynamicItemStack)var1;
         return this.Ep.equals(var2.Ep);
      }

      @Generated
      public PlaceholderDynamicItemStack(ItemStack var1, String var2) {
         this.Eo = var1;
         this.Ep = var2;
      }

      @Generated
      public String getInput() {
         return this.Ep;
      }
   }

   public static final class StaticDynamicItemStack extends ImplDynamicItemStack {
      private final ItemStack Eq;

      public String getInput() {
         return ItemStackUtil.serializeItemStack(this.Eq);
      }

      public ItemStack get() {
         return this.Eq;
      }

      public ItemStack get(Player var1) {
         return this.Eq;
      }

      @Override
      public DynamicItemStack clone() {
         return new ImplDynamicItemStack.StaticDynamicItemStack(this.Eq.clone());
      }

      public boolean isDynamic() {
         return false;
      }

      @Override
      public String toString() {
         return this.Eq.toString();
      }

      @Override
      public int hashCode() {
         return this.Eq.hashCode();
      }

      @Override
      public boolean equals(Object var1) {
         if (!(var1 instanceof ImplDynamicItemStack.StaticDynamicItemStack)) {
            return false;
         }

         ImplDynamicItemStack.StaticDynamicItemStack var2 = (ImplDynamicItemStack.StaticDynamicItemStack)var1;
         return this.Eq.equals(var2.Eq);
      }

      @Generated
      public StaticDynamicItemStack(ItemStack var1) {
         this.Eq = var1;
      }
   }
}
