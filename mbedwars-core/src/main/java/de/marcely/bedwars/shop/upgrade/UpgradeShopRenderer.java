package de.marcely.bedwars.shop.upgrade;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.UpgradeShopGUIPostProcessEvent;
import de.marcely.bedwars.api.game.upgrade.Upgrade;
import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.UpgradeShopOpenCause;
import de.marcely.bedwars.api.game.upgrade.UpgradeState;
import de.marcely.bedwars.api.game.upgrade.UpgradeTriggerHandler;
import de.marcely.bedwars.api.game.upgrade.Upgrade.State;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayout;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.gui.ClickableGUI;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.GUIItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.api.impl.shop.upgrade.ImplUpgrade;
import de.marcely.bedwars.api.impl.shop.upgrade.ImplUpgradeShopOpenEvent;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.stats.PlayerProperties;
import de.marcely.bedwars.config.shop.ShopLayoutsPropertiesConfig;
import de.marcely.bedwars.config.shop.UpgradeShopConfig;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;

public final class UpgradeShopRenderer {
   public static UpgradeShopGUIPostProcessEvent renderUpgradeShop(
      final UpgradeShopLayout var0,
      @Nullable final Object var1,
      final Player var2,
      @Nullable final Team var3,
      @Nullable final Arena var4,
      PlayerProperties var5,
      List<UpgradeLevel> var6,
      final UpgradeState var7
   ) {
      ImplUpgradeShopOpenEvent var8 = new ImplUpgradeShopOpenEvent(
         var0, var2, var4 != null ? var4.getApiArena() : null, var3, var5, var6, var7, ShopLayoutsPropertiesConfig.upgradeShopGuiTitle.done(var2, false), var1
      ) {
         public void refresh() {
            Service.synchronizer.runOnMainThread(() -> UpgradeShop.open(var2, var4, var3, var0, UpgradeShopOpenCause.REFRESH, var1));
         }

         public void refresh(Object var1x) {
            Service.synchronizer.runOnMainThread(() -> UpgradeShop.open(var2, var4, var3, var0, UpgradeShopOpenCause.REFRESH, var1x));
         }

         public State getUpgradeState(Upgrade var1x) {
            return ((ImplUpgrade)var1x).getState(var2, var7);
         }

         public GUIItem build(UpgradeLevel var1x) {
            return this.build(var1x, null);
         }

         public GUIItem build(UpgradeLevel var1x, Object var2x) {
            Upgrade var3x = var1x.getUpgrade();
            State var4x = ((ImplUpgrade)var3x).getState(var2, var7);
            ItemStack var5x = UpgradeShopRenderer.renderUpgradeIcon(var1x, var2, var4x);
            return new GUIItem(var5x, (var5xx, var6x, var7xx) -> {
               boolean var8x = UpgradeShop.buyUpgrade(var3x, var5xx, var3, var4);
               if (var8x) {
                  if (var2x != null) {
                     this.refresh(var2x);
                  } else {
                     this.refresh();
                  }
               }
            }, var1x);
         }

         public List<GUIItem> buildTrapsQueue() {
            return UpgradeShop.buildTrapQueueItems(var2, var7);
         }
      };

      GUI var9;
      try {
         var9 = var0.getHandler().build(var8);
      } catch (Throwable var15) {
         var15.printStackTrace();
         return null;
      }

      if (var9 instanceof ClickableGUI) {
         ClickableGUI var10 = (ClickableGUI)var9;
         ArrayList var11 = new ArrayList(0);

         for (int var12 = 0; var12 < var10.getSize(); var12++) {
            GUIItem var13 = var10.getItem(var12);
            if (var13 != null && var13.getAttachement() != null) {
               Integer var14 = ((UpgradeLevel)var13.getAttachement()).getForceSlot();
               if (var14 != null) {
                  var10.setItem((GUIItem)null, var12);
                  var11.add(new Pair(var13, var14));
               }
            }
         }

         Util.populateGui(var10, var11);
      }

      return new UpgradeShopGUIPostProcessEvent(var2, var0, var9);
   }

   private static ItemStack renderUpgradeIcon(UpgradeLevel var0, Player var1, State var2) {
      UpgradeTriggerHandler var3 = var0.getTriggerHandler();
      ChatColor var4 = var2 == State.MAXIMUM ? UpgradeShopConfig.upgradeNamePurchasedColor : (var2 == State.NOT_UPGRADEABLE ? UpgradeShopConfig.upgradeNameCannotPurchaseColor : UpgradeShopConfig.is);
      Message var5 = Message.ofString(var4 + (var3 != null ? var3.getName() : ""));
      ItemBuilder var6 = ItemBuilder.of(var0.getIcon()).name(var5.done(var1)).hideAttributes().clearLore();
      applyPlaceholders(var5, var1, var0, var4);
      ChatColor var7 = var2 == State.MAXIMUM ? UpgradeShopConfig.upgradeLevelsPurchasedColor : UpgradeShopConfig.upgradeLevelsUnpurchasedColor;

      for (String var10 : var0.getUpgrade().getLevels().size() > 1 ? UpgradeShopConfig.upgradeMultiLevelLore : UpgradeShopConfig.upgradeSingleLevelLore) {
         Message var11 = Message.ofString(var10);

         try {
            applyPlaceholders(var11, var1, var0, var7);
            if (var3 != null && var10.contains("{description}")) {
               for (String var22 : var3.getDescriptionLines()) {
                  Message var23 = Message.ofString(var22);
                  applyPlaceholders(var23, var1, var0, var7);

                  for (String var17 : StringUtil.wrapLines(new String[]{var23.done(var1)}, org.bukkit.ChatColor.GRAY)) {
                     var6.addLore(var11.withPlaceholder("description", var17).done(var1, false));
                  }
               }
            } else if (var10.contains("{levels}")) {
               for (UpgradeLevel var14 : var0.getUpgrade()
                  .getLevels()
                  .stream()
                  .sorted(Comparator.comparing(UpgradeLevel::getLevel))
                  .collect(Collectors.toList())) {
                  ChatColor var15 = var2 == State.MAXIMUM
                     ? UpgradeShopConfig.upgradeLevelsPurchasedColor
                     : (var14.getLevel() >= var0.getLevel() ? UpgradeShopConfig.upgradeLevelsUnpurchasedColor : UpgradeShopConfig.upgradeLevelsPurchasedColor);
                  Message var16 = Message.ofString(UpgradeShopConfig.upgradeLevelsPlaceholderFormat);
                  applyPlaceholders(var16, var1, var14, var15);
                  var11.withPlaceholder("levels", var16.done(var1));
                  var6.addLore(var11.done(var1, false));
               }
            } else {
               if (var10.contains("{buy-state}")) {
                  switch (var2) {
                     case MAXIMUM:
                        var11.withPlaceholder("buy-state", Message.of(Messages.UpgradeShop_BuyState_Maximum).done(var1));
                        break;
                     case NOT_UPGRADEABLE:
                        var11.withPlaceholder(
                           "buy-state",
                           Message.of(Messages.UpgradeShop_BuyState_Not_Purchasable)
                              .withPlaceholder("price-type", ChatColor.stripColor(var0.getPriceDropType().getPluralName(var1)))
                              .withPlaceholder("price-amount", var0.getPriceAmount(var1))
                              .done(var1)
                        );
                        break;
                     case UPGRADEABLE:
                        var11.withPlaceholder("buy-state", Message.of(Messages.UpgradeShop_BuyState_Purchasable).done(var1));
                  }
               }

               var6.addLore(var11.done(var1, false));
            }
         } finally {
            var11.free();
         }
      }

      return var6.build();
   }

   private static void applyPlaceholders(Message var0, Player var1, UpgradeLevel var2, ChatColor var3) {
      UpgradeTriggerHandler var4 = var2.getTriggerHandler();
      var0.withPlaceholder("purchase-color", var3)
         .withPlaceholder("level", var2.getLevel())
         .withPlaceholder("level-roman", Util.toRomanNumeral(var2.getLevel()))
         .withPlaceholder("level-name", var4 != null ? var4.getName(var1) : "")
         .withPlaceholder("amplifier", var2.getAmplifier())
         .withPlaceholder("amplifier-roman", Util.toRomanNumeral((int)var2.getAmplifier()))
         .withPlaceholder("price-amount", var2.getPriceAmount(var1))
         .withPlaceholder("price-type", var2.getPriceDropType().getName(var1, var2.getPriceAmount(var1)));
   }
}
