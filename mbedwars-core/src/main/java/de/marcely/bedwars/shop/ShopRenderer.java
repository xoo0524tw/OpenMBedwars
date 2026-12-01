package de.marcely.bedwars.shop;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.arena.picker.condition.ArenaConditionGroup;
import de.marcely.bedwars.api.event.ShopGUIPostProcessEvent;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopOpenCause;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.game.shop.layout.ShopLayout;
import de.marcely.bedwars.api.game.shop.price.ItemShopPrice;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.gui.ClickListener;
import de.marcely.bedwars.tools.gui.ClickableGUI;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.VillagerOffer;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import de.marcely.bedwars.tools.gui.type.VillagerGUI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;
import de.marcely.bedwars.api.impl.shop.ImplShopOpenEvent;
import de.marcely.bedwars.api.impl.shop.ImplShopPage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.nbt.value.IntArrayValue;
import de.marcely.bedwars.shop.upgrade.ActiveTeamEnchantments;
import de.marcely.bedwars.util.Util;

public final class ShopRenderer {
   public static ShopGUIPostProcessEvent renderShop(
      final ShopLayout var0,
      @Nullable final ShopPage var1,
      @Nullable final Object var2,
      final Player var3,
      @Nullable final Arena var4,
      PlayerProperties var5,
      List<ShopPage> var6,
      final ShopOpenCause var7,
      Supplier<ChestGUI> var8
   ) {
      final IdentityHashMap var9 = new IdentityHashMap(0);
      ImplShopOpenEvent var10 = new ImplShopOpenEvent(var0, var3, var4 != null ? var4.getApiArena() : null, var5, var6, var2, var8, var1) {
         public void refresh() {
            Service.synchronizer.runOnMainThread(() -> Shop.open(var3, var4, (ImplShopPage)this.getOpenPage(), var0, ShopOpenCause.CHANGE_PAGE, var2, this));
         }

         public GUIItem build(final ShopItem var1x) {
            final ImplShopOpenEvent var2x = this;
            return new GUIItem(var1x.getIcon(), new ClickListener() {
               public void onClick(Player var1xx, boolean var2xx, boolean var3x) {
                  this.handleBuyClick(var1xx, var3x, null);
               }

               public void onNumClick(Player var1xx, int var2xx) {
                  this.handleBuyClick(var1xx, false, var2xx - 1);
               }

               public void handleBuyClick(Player var1xx, boolean var2xx, @Nullable Integer var3x) {
                  ItemBuilder.of(var1x.getIcon()).name(ChatColor.WHITE + var1x.getName()).clearLore().build();
                  Shop.buyItem(var4, var1xx, (ImplShopItem)var1x, var2xx, var3x, var7, true, null, var1, var0, var2, var2x);
               }
            });
         }

         public GUIItem build(ShopPage var1x, Object var2x) {
            return new GUIItem(
               var1x.getIcon(),
               (var7xx, var8x, var9xx) -> {
                  if (var1 == null
                     || !var1x.getName().equals(var1.getName())
                     || var2x != null && var2 == null
                     || var2x == null && var2 != null
                     || var2x != null && !var2x.equals(var2)) {
                     Shop.open(var7xx, var4, (ImplShopPage)var1x, var0, ShopOpenCause.CHANGE_PAGE, var2x, this);
                  }
               },
               var1x
            );
         }

         public VillagerOffer buildOffer(ShopItem var1x) {
            ItemStack var2x = var1x.getIcon();
            ItemMeta var3x = var2x.getItemMeta();
            UUID var4x = VillagerOffer.getNextId();
            Version.getHandler().setCustomTag(var3x, "offer-id", new IntArrayValue(new long[]{var4x.getMostSignificantBits(), var4x.getLeastSignificantBits()}));
            var2x.setItemMeta(var3x);
            List var6x = var1x.getPrices()
               .stream()
               .filter(var0xx -> var0xx instanceof ItemShopPrice)
               .flatMap(var0xx -> Arrays.stream(((ItemShopPrice)var0xx).getItemStacks()))
               .collect(Collectors.toList());
            VillagerOffer var5x;
            if (var6x.isEmpty()) {
               var5x = new VillagerOffer(var2x, new ItemStack(Material.BARRIER));
            } else {
               var5x = new VillagerOffer(var2x, var6x);
            }

            var9.put(var5x, var1x);
            return var5x;
         }

         public GUIItem buildHome(ItemStack var1x) {
            return new GUIItem(var1x, (var5x, var6x, var7xx) -> {
               if (var1 != null || var2 != null) {
                  Shop.open(var5x, var4, null, var0, ShopOpenCause.CHANGE_PAGE, null, this);
               }
            });
         }
      };

      GUI var11;
      try {
         var11 = var0.getHandler().build(var10);
      } catch (Throwable var22) {
         var22.printStackTrace();
         return null;
      }

      if (!var9.isEmpty() && var11 instanceof VillagerGUI) {
         VillagerGUI var12 = (VillagerGUI)var11;
         var12.registerTradeListener(var8x -> {
            var8x.setCancelled(true);
            ShopItem var9x = (ShopItem)var9.get(var8x.getOffer());
            if (var9x != null) {
               ItemStack[] var10x = new ItemStack[]{var8x.getFirstGivenPrice(), var8x.getSecondGivenPrice()};
               Shop.buyItem(var4, var3, (ImplShopItem)var9x, var8x.isShiftClick(), null, var7, true, var10x, var1, var0, var2, var10);
               var8x.getInventory().setItem(0, var10x[0]);
               var8x.getInventory().setItem(1, var10x[1]);
            }
         });
      }

      if (var11 instanceof ClickableGUI) {
         ClickableGUI var23 = (ClickableGUI)var11;
         ArrayList var13 = new ArrayList(0);

         for (int var14 = 0; var14 < var23.getSize(); var14++) {
            GUIItem var15 = var23.getItem(var14);
            if (var15 != null && var15.getAttachement() != null) {
               byte var16 = -1;
               ItemStack var17 = null;
               if (var15.getAttachement() instanceof ShopItem) {
                  var17 = ((ImplShopItem)var15.getAttachement()).getOriginal().getIcon();
                  var16 = 0;
               } else if (var15.getAttachement() instanceof ShopPage) {
                  var17 = ((ImplShopPage)var15.getAttachement()).getOriginalImpl().getIcon();
                  var16 = 1;
               }

               if (var17 != null) {
                  ItemMeta var18 = var17.getItemMeta();
                  if (var18 != null) {
                     List var19 = var18.getLore();
                     if (var19 != null) {
                        ItemStack var20 = var15.getItem();
                        ItemMeta var21 = var20.getItemMeta();
                        var21.setLore(var19);
                        var20.setItemMeta(var21);
                        var23.setItem(var15 = new GUIItem(var20, var15.getListener(), var15.getAttachement()), var14);
                     }
                  }
               }

               Integer var24 = null;
               if (var16 == 0) {
                  var24 = ((ShopItem)var15.getAttachement()).getForceSlot();
               } else if (var16 == 1) {
                  var24 = ((ShopPage)var15.getAttachement()).getForceSlot();
               }

               if (var24 != null) {
                  var23.setItem((GUIItem)null, var14);
                  var13.add(new Pair(var15, var24));
               }
            }
         }

         Util.populateGui(var23, var13);
      }

      return new ShopGUIPostProcessEvent(var3, var0, var1, var11);
   }

   public static List<ShopPage> preparePages(Arena var0, Player var1, @Nullable Team var2, @Nullable ShopPage var3) {
      ArrayList var4 = new ArrayList(Registry.SHOP_PAGE.size());
      ActiveTeamEnchantments var5 = var0 != null ? var0.getTeamsHandler().getActiveEnchantments(var2) : null;
      if (var3 != null && !var3.isClone()) {
         var3 = var3.clone();
      }

      for (ImplShopPage var7 : Registry.SHOP_PAGE.getValues()) {
         ArenaConditionGroup var8 = var7.getRestriction();
         if (var8 == null || var0 == null || var8.check((de.marcely.bedwars.api.arena.Arena)var0.getApiArena())) {
            if (var3 != null && var3.getOriginal() == var7) {
               var7 = (ImplShopPage)var3;
            } else if (!var7.isClone()) {
               var7 = var7.cloneImpl();
            }

            ItemBuilder var9 = ItemBuilder.of(var7.getDynamicIcon().getClone(var1)).clearLore().hideAttributes();
            if (!var9.hasName()) {
               String var10 = var7.getDisplayName(var1);
               if (!var10.isEmpty()) {
                  var9.name(ChatColor.WHITE + var10);
               }
            }

            if (ConfigValue.dye_block && var2 != null) {
               var9.dye(var2);
            }

            var7.setIcon(var9.build());
            var4.add(var7);
            Iterator var14 = var7.Gm.iterator();

            while (var14.hasNext()) {
               ImplShopItem var15 = (ImplShopItem)var14.next();
               if (var15.getBuyGroupImpl() != null && var15.getBuyGroupLevel() == 0) {
                  var14.remove();
               } else {
                  ItemStack var11 = var15.getDynamicIcon().get(var1);
                  ItemBuilder var12 = ItemBuilder.of(var11);
                  String var13 = var15.getDisplayName(var1);
                  if (!var13.isEmpty()) {
                     var12.name(ChatColor.WHITE + var13);
                  }

                  if (ConfigValue.dye_block && var2 != null) {
                     var12.dye(var2);
                  }

                  if (var5 != null) {
                     var5.applyToBuilder(var11, var12);
                  }

                  var15.setIcon(var12.build());
               }
            }
         }
      }

      return var4;
   }
}
