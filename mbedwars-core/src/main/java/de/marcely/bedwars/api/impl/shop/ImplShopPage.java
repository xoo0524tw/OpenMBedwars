package de.marcely.bedwars.api.impl.shop;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.DynamicItemStack;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.picker.CachedArenaCondition;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;

public final class ImplShopPage implements ShopPage, Cloneable {
   private final String Gk;
   private final Message Gl;
   private DynamicItemStack dynamicIcon = DynamicItemStack.from(new ItemStack(Material.STONE));
   public List<ImplShopItem> Gm;
   private CachedArenaCondition cachedRestriction = CachedArenaCondition.EMPTY;
   private Integer forceSlot = null;
   private ImplShopPage Gn;

   public ImplShopPage(String var1) {
      this.Gk = var1;
      this.Gl = Message.ofString(var1);
      this.Gm = new ArrayList<>();
   }

   public String getName() {
      return this.Gk;
   }

   public String getDisplayName(CommandSender var1) {
      return this.Gl.done(var1, false);
   }

   public ItemStack getIcon() {
      return this.dynamicIcon.getClone();
   }

   public void setIcon(ItemStack var1) {
      Validate.notNull(var1, "icon");
      this.dynamicIcon = DynamicItemStack.from(var1.clone());
   }

   public void setDynamicIcon(DynamicItemStack var1) {
      Validate.notNull(var1, "icon");
      this.dynamicIcon = var1.clone();
   }

   public List<? extends ShopItem> getItems() {
      return Collections.unmodifiableList(this.Gm);
   }

   public List<? extends ShopItem> getVisiblePageItems(@Nullable Arena var1, @Nullable Player var2) {
      de.marcely.bedwars.arena.Arena var3 = var1 != null ? (de.marcely.bedwars.arena.Arena)var1.getNative() : null;
      PlayerRecord var4 = var1 != null && var2 != null ? var3.getPlayersHandler().getRecord(var2) : null;
      ArrayList var5 = new ArrayList();
      ArrayList var6 = new ArrayList(Registry.BUY_GROUP.size());

      for (ShopItem var8 : this.Gm) {
         ArenaConditionGroup var9 = var8.getRestriction();
         ImplBuyGroup var10 = var8.getBuyGroup() != null ? ((ImplBuyGroup)var8.getBuyGroup()).getOriginalImpl() : null;
         if (var9 == null || var1 == null || var9.check(var1)) {
            if (var10 == null || !var10.isStacked()) {
               var5.add(var8);
            } else if (!var6.contains(var10)) {
               if (var4 != null) {
                  var5.addAll(var10.getItems(var4.getNextBuyGroupLevel(var10)));
               } else {
                  var5.addAll(var10.getItems(1));
               }

               var6.add(var10);
            }
         }
      }

      return Collections.unmodifiableList(var5);
   }

   public boolean removeItem(ShopItem var1) {
      Validate.notNull(var1, "shopItem");
      ImplShopItem var2 = (ImplShopItem)var1;
      if (!this.Gm.remove(var2)) {
         return false;
      }

      var2.unregisterItem();
      return true;
   }

   public int removeConnectedItems(ShopItem var1) {
      Validate.notNull(var1, "shopItem");
      ShopItem var2 = var1.getOriginal();
      Collection<ImplShopItem> var3 = this.Gm.stream().filter(var1x -> var1x.getOriginal() == var2).collect(Collectors.toList());
      var3.forEach(this::removeItem);
      return var3.size();
   }

   public boolean addItem(ShopItem var1) {
      Validate.notNull(var1, "shopItem");
      Validate.isTrue(
         !this.isClone() || var1.isClone(),
         "shopItem must be cloned using ShopItem#clone() as this page is cloned.This is a safety measure to prevent further complications."
      );
      if (!this.isClone() && Registry.SHOP_ITEM.containsKey(var1.getId())) {
         throw new IllegalStateException("ShopItem with id '" + var1.getId() + "' is already added for some page");
      }

      ImplShopItem var2 = (ImplShopItem)var1;
      var2.page = this;
      this.Gm.add(var2);
      var2.registerItem();
      return true;
   }

   public ShopItem addItem(String var1, ItemStack var2) {
      Validate.notNull(var1, "name");
      Validate.notNull(var2, "icon");
      String var3 = ImplShopItem.generateId(this, var1, var2);
      ImplShopItem var4 = new ImplShopItem(var3, true, this.getOriginalImpl(), var1);
      if (this.isClone()) {
         var4 = (ImplShopItem)var4.clone();
         var4.page = this;
      }

      this.Gm.add(var4);
      var4.registerItem();
      return var4;
   }

   @Nullable
   public ArenaConditionGroup getRestriction() {
      return this.cachedRestriction.getConditionGroup();
   }

   public void setRestriction(@Nullable ArenaConditionGroup var1) {
      if (var1 == null) {
         this.cachedRestriction = CachedArenaCondition.EMPTY;
      } else {
         this.cachedRestriction = new CachedArenaCondition(var1);
      }
   }

   public void setCachedRestriction(CachedArenaCondition var1) {
      this.cachedRestriction = var1;
   }

   public Integer getForceSlot() {
      return this.forceSlot;
   }

   public void setForceSlot(Integer var1) {
      this.forceSlot = var1;
   }

   public boolean isClone() {
      return this.Gn != null;
   }

   @Override
   public ShopPage getOriginal() {
      return this.getOriginalImpl();
   }

   public ImplShopPage getOriginalImpl() {
      return this.Gn != null ? this.Gn.getOriginalImpl() : this;
   }

   @Override
   public ShopPage clone() {
      return this.cloneImpl();
   }

   public ImplShopPage cloneImpl() {
      try {
         ImplShopPage var1 = (ImplShopPage)super.clone();
         var1.Gm = new ArrayList<>(this.Gm.size());

         for (ImplShopItem var3 : this.Gm) {
            var3 = (ImplShopItem)var3.clone();
            var3.page = var1;
            var1.Gm.add(var3);
         }

         var1.dynamicIcon = this.dynamicIcon.clone();
         var1.Gn = this;
         return var1;
      } catch (CloneNotSupportedException var4) {
         var4.printStackTrace();
         return null;
      }
   }

   public boolean exists() {
      return this.Gn != null ? this.Gn.exists() : Registry.SHOP_PAGE.containsEntry(this.Gk, this);
   }

   @Generated
   public DynamicItemStack getDynamicIcon() {
      return this.dynamicIcon;
   }
}
