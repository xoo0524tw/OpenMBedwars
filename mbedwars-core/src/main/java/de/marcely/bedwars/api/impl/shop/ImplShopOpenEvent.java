package de.marcely.bedwars.api.impl.shop;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayout;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.api.player.PlayerProperties;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import lombok.Generated;
import org.bukkit.entity.Player;
import de.marcely.bedwars.config.shop.ShopLayoutsPropertiesConfig;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.util.StringUtil;

public abstract class ImplShopOpenEvent implements OpenEvent {
   private final ShopLayout Gd;
   private final Player Ge;
   private final Arena Gf;
   private final PlayerProperties Gg;
   private final List<ShopPage> Gh;
   private final Object data;
   private final Supplier<ChestGUI> Gi;
   private ShopPage Gj;

   public void setOpenPage(ShopPage var1) {
      this.Gj = var1;
   }

   public String getSituationalGUITitle() {
      if (this.Gj != null && this.isGUITitleAsShopPage()) {
         Message var1 = (Message)ShopLayoutsPropertiesConfig.shopGuiTitlesByPage.get(this.Gj.getOriginal());
         return var1 != null ? var1.done(this.Ge, false) : StringUtil.stripColors(this.Gj.getDisplayName(this.Ge));
      } else {
         return ShopLayoutsPropertiesConfig.shopGuiTitle.done(this.Ge, false);
      }
   }

   public boolean isGUITitleAsShopPage() {
      return ShopLayoutsPropertiesConfig.shopGuiTitleAsPage;
   }

   public List<? extends ShopItem> getPageItems() {
      return this.Gj != null ? this.Gj.getVisiblePageItems(this.Gf, this.Ge) : new ArrayList<>();
   }

   public <T> T getData(T var1) {
      return (T)(this.data != null ? this.data : var1);
   }

   public ChestGUI getPostGUI() {
      return this.Gi.get();
   }

   @Generated
   public ShopLayout getLayout() {
      return this.Gd;
   }

   @Generated
   public Player getPlayer() {
      return this.Ge;
   }

   @Generated
   public Arena getArena() {
      return this.Gf;
   }

   @Generated
   public PlayerProperties getPlayerProperties() {
      return this.Gg;
   }

   @Generated
   public List<ShopPage> getPages() {
      return this.Gh;
   }

   @Generated
   public Object getData() {
      return this.data;
   }

   @Generated
   public Supplier<ChestGUI> getPostGuiSupplier() {
      return this.Gi;
   }

   @Generated
   public ShopPage getOpenPage() {
      return this.Gj;
   }

   @Generated
   public ImplShopOpenEvent(
      ShopLayout var1, Player var2, Arena var3, PlayerProperties var4, List<ShopPage> var5, Object var6, Supplier<ChestGUI> var7, ShopPage var8
   ) {
      this.Gd = var1;
      this.Ge = var2;
      this.Gf = var3;
      this.Gg = var4;
      this.Gh = var5;
      this.data = var6;
      this.Gi = var7;
      this.Gj = var8;
   }
}
