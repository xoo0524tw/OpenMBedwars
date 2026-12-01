package de.marcely.bedwars.game.shop.layout.hypixelv2;

import de.marcely.bedwars.shop.AbstractShopLayoutHandler;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.api.impl.shop.ImplBuyGroup;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.util.MathUtil;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.AddItemCondition;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.ClickListener.Silent;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class HypixelV2ShopLayout extends AbstractShopLayoutHandler {
   boolean isQuickbuyEnabled = true;
   boolean quickBuyGenerateAutomatic = true;
   List<String> quickBuyDefaultItems = new ArrayList<>();
   int guiHeight = 6;
   ItemStack quickBuyIcon = XMaterial.NETHER_STAR.parseItem();
   ItemStack quickBuyEmptyIcon = XMaterial.RED_STAINED_GLASS_PANE.parseItem();
   ItemStack seperatorMaterialInactive = XMaterial.GRAY_STAINED_GLASS_PANE.parseItem();
   ItemStack seperatorMaterialActive = XMaterial.GREEN_STAINED_GLASS_PANE.parseItem();
   final ItemRenderer itemRenderer = new ItemRenderer(this);
   public final QuickBuyStorage quickBuyStorage = new QuickBuyStorage(this);

   public void readConfigProperties(ConfigurationSection var1) {
      this.isQuickbuyEnabled = var1.getBoolean("quickbuy-enabled", this.isQuickbuyEnabled);
      this.quickBuyIcon = this.readItemStack(var1, "quickbuy-icon", this.quickBuyIcon);
      this.quickBuyEmptyIcon = this.readItemStack(var1, "quickbuy-empty-icon", this.quickBuyEmptyIcon);
      this.quickBuyGenerateAutomatic = var1.getBoolean("quickbuy-generate-automatic", true);
      this.quickBuyDefaultItems = var1.getStringList("quickbuy-default-items");
      this.guiHeight = MathUtil.clamp(var1.getInt("gui-height", this.guiHeight), 3, 6);
      this.seperatorMaterialInactive = this.readItemStack(var1, "seperator-material-inactive", this.seperatorMaterialInactive);
      this.seperatorMaterialActive = this.readItemStack(var1, "seperator-material-active", this.seperatorMaterialActive);
      this.seperatorMaterialActive = this.readItemStack(var1, "seperator-material-active", this.seperatorMaterialActive);
   }

   public void writeConfigProperties(ConfigurationSection var1) {
      var1.set("quickbuy-enabled", this.isQuickbuyEnabled);
      var1.set("quickbuy-icon", ItemStackUtil.serializeItemStack(this.quickBuyIcon));
      var1.set("quickbuy-empty-icon", ItemStackUtil.serializeItemStack(this.quickBuyEmptyIcon));
      var1.set("quickbuy-generate-automatic", this.quickBuyGenerateAutomatic);
      var1.set("quickbuy-default-items", this.quickBuyDefaultItems);
      var1.set("gui-height", this.guiHeight);
      var1.set("seperator-material-inactive", ItemStackUtil.serializeItemStack(this.seperatorMaterialInactive));
      var1.set("seperator-material-active", ItemStackUtil.serializeItemStack(this.seperatorMaterialActive));
   }

   public GUI build(OpenEvent var1) {
      ChestGUI var2 = new ChestGUI(0, var1.getSituationalGUITitle());
      DrawSession var3 = new DrawSession(var2, var1);
      Player var4 = var3.player;
      Arena var5 = var3.arena;
      if (var1.getPages().isEmpty()) {
         ItemStack var21 = ItemBuilder.of(XMaterial.BARRIER).name(ChatColor.RED + "/").build();
         var2.setHeight(3);
         var2.setItem(var21, 4, 1);
         return var2;
      }

      if (this.isQuickbuyEnabled && var1.getData() != null) {
         ShopItem var20 = (ShopItem)var1.getData();
         this.drawQuickBuyPlaceMenu(var3, var20);
         return var2;
      }

      ShopPage var6 = var1.getOpenPage();
      if (var6 == null && !this.isQuickbuyEnabled) {
         var1.setOpenPage(var6 = (ShopPage)var1.getPages().get(0));
         var2.setTitle(var1.getSituationalGUITitle());
      }

      if (this.isQuickbuyEnabled) {
         ItemBuilder var7 = ItemBuilder.of(this.quickBuyIcon).cloned().name(Message.of(Messages.Shop_D_HyPixelV2_QuickBuy_PageItem).done(var4));
         if (var6 != null) {
            var7.addLoreNLable(Message.of(Messages.Shop_D_HyPixelV2_ClickToView).done(var4));
         }

         var2.addItem(var1.buildHome(var7.build()));
      }

      for (ShopPage var8 : var1.getPages()) {
         ItemBuilder var9 = ItemBuilder.of(var8.getIcon());
         this.formatPageName(var9, var8, var4, var0 -> ChatColor.GREEN + var0);
         if (var6 == null || var8 != var6) {
            var9.addLoreNLable(Message.of(Messages.Shop_D_HyPixelV2_ClickToView).done(var4));
         }

         var8.setIcon(var9.build());
         var2.addItem(var1.build(var8));
      }

      int var23 = this.isQuickbuyEnabled ? 1 : 0;
      int var25 = 0;
      if (var6 != null) {
         if (var6.getForceSlot() != null) {
            var25 = var6.getForceSlot() % 9;
         } else {
            var25 = (var1.getPages().indexOf(var6) + var23) % 9;
         }
      }

      var2.setHeight(var2.getHeight() + 1);
      ItemStack var28 = this.getSeperator(var4, false);
      ItemStack var10 = this.getSeperator(var4, true);

      for (int var11 = 0; var11 < 9; var11++) {
         boolean var12 = var25 == var11;
         ItemStack var13 = var12 ? var10 : var28;
         var2.setItem(var13, var11, var2.getHeight() - 1);
      }

      var23 = var2.getHeight();
      if (var23 < this.guiHeight) {
         var2.setHeight(this.guiHeight);
      }

      if (var6 != null) {
         for (ShopItem var29 : var6.getVisiblePageItems(var5 != null ? var5.getApiArena() : null, var4)) {
            GUIItem var31 = this.itemRenderer.getFinal(var29, var3);
            if (var31 != null) {
               var2.addItem(var31, AddItemCondition.within(1, 7, var23, this.guiHeight));
            }
         }
      } else {
         var25 = this.guiHeight == 6 ? 1 : 0;
         int var30 = (this.guiHeight - var23 - var25) * 7;
         QuickBuySettings var32 = this.quickBuyStorage.load(var5, var1, var30);
         Supplier var33 = this.itemRenderer.getEmpty(var4, false);
         if (var32 != null) {
            GUIItem var34 = null;

            for (int var35 = 0; var35 < this.guiHeight - var23 - var25; var35++) {
               for (int var14 = 0; var14 < 7; var14++) {
                  int var15 = var35 * 7 + var14;
                  ShopItem var16 = var32.get(var15);
                  if (var16 != null && var16.hasBuyGroup()) {
                     ImplBuyGroup var17 = (ImplBuyGroup)var16.getBuyGroup();
                     if (var17.isStacked()) {
                        int var18;
                        if (var3.playerRecord != null) {
                           var18 = var3.playerRecord.getNextBuyGroupLevel(var17.getOriginalImpl());
                        } else {
                           var18 = var17.getLowestLevel();
                        }

                        Collection var19 = var17.getItems(var18);
                        if (var19 != null && var19.stream().findFirst().isPresent()) {
                           var16 = (ShopItem)var19.stream().findFirst().get();
                        }
                     }
                  }

                  int var36 = var14 + 1;
                  int var37 = var35 + var23;
                  GUIItem var38 = var16 != null ? this.itemRenderer.getFinal(var16, var3, false, var32, var33, var15, var36, var37) : null;
                  if (var38 == null) {
                     if (var34 == null) {
                        var34 = new GUIItem((ItemStack)var33.get(), Silent.INSTANCE);
                     }

                     var38 = var34;
                  }

                  var2.setItem(var38, var36, var37);
               }
            }
         }
      }

      return var2;
   }

   private ItemStack getSeperator(Player var1, boolean var2) {
      ItemStack var3 = var2 ? this.seperatorMaterialActive : this.seperatorMaterialInactive;
      return ItemBuilder.of(var3).cloned().name(Message.of(Messages.Shop_D_HyPixelV2_Seperator_Categories).done(var1)).lore(new String[]{Message.of(Messages.Shop_D_HyPixelV2_Seperator_Items).done(var1)}).build();
   }

   private void drawQuickBuyPlaceMenu(DrawSession var1, ShopItem var2) {
      ChestGUI var3 = var1.gui;
      Player var4 = var1.player;
      OpenEvent var5 = var1.event;
      if (var5.isGUITitleAsShopPage()) {
         var3.setTitle(Message.of(Messages.Shop_D_HyPixelV2_QuickBuy_Menu_Title).done(var4));
      }

      var3.setHeight(this.guiHeight);
      ItemStack var6 = this.itemRenderer.getBase(var2, var1, false, false);
      ItemStack var7 = ItemBuilder.of(var6).addEmptyLore().addLore(Message.of(Messages.Shop_D_HyPixelV2_QuickBuy_Menu_Representing).done(var4)).build();
      var3.setItem(var7, 4, 0);
      int var16 = this.guiHeight == 6 ? 1 : 0;
      int var17 = (int)Math.ceil((var5.getPages().size() + 1) / 9.0) + 1;
      int var8 = getQuickBuySlotsCount(var5.getPages().size());
      QuickBuySettings var9 = this.quickBuyStorage.load(Service.arenasContainer.getArenaByPlayer(var4), var5, var8);
      Supplier var10 = this.itemRenderer.getEmpty(var4, true);

      for (int var11 = 0; var11 < this.guiHeight - var17 - var16; var11++) {
         for (int var12 = 0; var12 < 7; var12++) {
            ShopItem var13 = var9.get(var11 * 7 + var12);
            ItemStack var14 = null;
            if (var13 != null) {
               var14 = this.itemRenderer.getBase(var13, var1, false, true);
            }

            if (var14 == null) {
               var14 = (ItemStack)var10.get();
            } else {
               ItemBuilder.of(var14).lore(new String[]{Message.of(Messages.Shop_D_HyPixelV2_QuickBuy_Menu_Replace).done(var4)}).build();
            }

            int var15 = var11 * 7 + var12;
            var3.setItem(var14, var12 + 1, var11 + var17, (var6x, var7x, var8x) -> {
               for (int var9x = 0; var9x < var9.size(); var9x++) {
                  if (var9x != var15) {
                     ShopItem var10x = var9.get(var9x);
                     if (var10x != null && var10x.getOriginal() == var2.getOriginal()) {
                        var9.set(var9x, null);
                     }
                  }
               }

               var9.set(var15, var2);
               QuickBuyStorage.save(var5, var9);
               var5.buildHome(new ItemStack(Material.AIR)).getListener().onClick(var4, var7x, var8x);
            });
         }
      }
   }

   public static int getQuickBuySlotsCount(int var0) {
      int var1 = Math.max(0, (int)(4.0 - Math.ceil((var0 + 1) / 9.0)));
      byte var2 = 7;
      return var1 * 7;
   }
}
