package de.marcely.bedwars.shop.upgrade.layout;

import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.AddItemCondition;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.MathUtil;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.shop.upgrade.AbstractUpgradeShopLayoutHandler;
import de.marcely.bedwars.shop.upgrade.UpgradeShop;

public final class HypixelV2UpgradeShopLayout extends AbstractUpgradeShopLayoutHandler {
   public int guiOffsetTop = 1;
   public int guiHeight = 6;
   public ItemStack seperatorMaterial = XMaterial.GRAY_STAINED_GLASS_PANE.parseItem();

   public void readConfigProperties(ConfigurationSection var1) {
      this.guiOffsetTop = MathUtil.clamp(var1.getInt("gui-offset-top", this.guiOffsetTop), 0, 2);
      this.guiHeight = MathUtil.clamp(var1.getInt("gui-height", this.guiHeight), 4, 6);
      this.seperatorMaterial = readItemStack(var1, "seperator-material", this.seperatorMaterial);
   }

   public void writeConfigProperties(ConfigurationSection var1) {
      var1.set("gui-offset-top", this.guiOffsetTop);
      var1.set("gui-height", this.guiHeight);
      var1.set("seperator-material", ItemStackUtil.serializeItemStack(this.seperatorMaterial));
   }

   public GUI build(OpenEvent var1) {
      ChestGUI var2 = new ChestGUI(this.guiHeight, var1.getDefaultGUITitle());
      int var3 = this.guiOffsetTop;
      int var4 = this.guiOffsetTop + 1;
      int var5 = this.guiOffsetTop + 2;
      int var6 = this.guiOffsetTop + 3;

      for (UpgradeLevel var8 : var1.getUpgradeLevels()) {
         GUIItem var9 = var1.build(var8);
         if (!var8.isTrap()) {
            ItemStack var10 = var9.getItem();
            ItemMeta var11 = var10.getItemMeta();
            if (var8.getUpgrade().getLevels().size() > 1) {
               var11.setDisplayName(var11.getDisplayName() + " " + Util.toRomanNumeral(var8.getLevel()));
            }

            ItemStackUtil.setMaxStackSize99(var11);
            var10.setAmount(var8.getLevel());
            var10.setItemMeta(var11);
            var2.addItem(var9, AddItemCondition.within(1, 3, var3, var4));
         } else {
            var2.addItem(var9, AddItemCondition.within(5, 7, var3, var4));
         }
      }

      AddItemCondition var12 = AddItemCondition.within(0, 8, var5, var5);
      ItemStack var13 = ItemBuilder.of(this.seperatorMaterial)
         .cloned()
         .friendlyDescription(Message.of(Messages.UpgradeShop_HyPixel_Separator).done(var1.getPlayer()), ChatColor.GRAY)
         .build();

      for (int var14 = 0; var14 < 9; var14++) {
         var2.addItem(var13, var12);
      }

      UpgradeShop.populateTrapQueueRow(var2, var1, var6);
      return var2;
   }
}
