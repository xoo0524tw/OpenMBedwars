package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopOpenCause;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayout;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerOpenShopEvent extends PlayerEvent implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final ShopOpenCause cause;
   private final Arena arena;
   private ShopLayout layout;
   private ShopPage page;
   private Object layoutData;
   private boolean cancel = false;

   public PlayerOpenShopEvent(Player var1, @Nullable Arena var2, ShopLayout var3, ShopOpenCause var4, @Nullable ShopPage var5, @Nullable Object var6) {
      super(var1);
      this.arena = var2;
      this.layout = var3;
      this.cause = var4;
      this.page = var5;
      this.layoutData = var6;
      Validate.isTrue(var5 == null || var5.isClone(), "Page is not cloned");
   }

   @Nullable
   public Arena getArena() {
      return this.arena;
   }

   public ShopLayout getLayout() {
      return this.layout;
   }

   public void setLayout(ShopLayout var1) {
      Validate.notNull(var1, "layout");
      this.layout = var1;
   }

   @Nullable
   public ShopPage getClonedPage() {
      return this.page;
   }

   public void setPage(@Nullable ShopPage var1) {
      if (var1 != null) {
         var1 = var1.clone();
      }

      this.page = var1;
   }

   @Nullable
   public List<? extends ShopItem> getItems() {
      if (this.page == null) {
         return null;
      } else {
         return this.arena == null ? this.page.getItems() : this.page.getVisiblePageItems(this.arena, this.player);
      }
   }

   public boolean removeShopItem(ShopItem var1) {
      Validate.notNull(var1, "shopItem");
      Validate.isTrue(
         var1.isClone(),
         "shopItem is not cloned. This is rather a warning as no shopItems will be removed. You might want to use ShopPage#removeConnectedShopItems"
      );
      return this.page.removeItem(var1);
   }

   public boolean addShopItem(ShopItem var1) {
      return this.page == null ? false : this.page.addItem(var1);
   }

   @Nullable
   public Object getLayoutData() {
      return this.layoutData;
   }

   public void setLayoutData(@Nullable Object var1) {
      this.layoutData = var1;
   }

   public ShopOpenCause getCause() {
      return this.cause;
   }

   public boolean isCancelled() {
      return this.cancel;
   }

   public void setCancelled(boolean var1) {
      this.cancel = var1;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
