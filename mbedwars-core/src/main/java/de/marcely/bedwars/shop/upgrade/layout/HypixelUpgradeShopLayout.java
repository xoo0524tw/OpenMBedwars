package de.marcely.bedwars.shop.upgrade.layout;

import de.marcely.bedwars.api.game.upgrade.UpgradeLevel;
import de.marcely.bedwars.api.game.upgrade.layout.UpgradeShopLayoutHandler.OpenEvent;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.AddItemCondition;
import de.marcely.bedwars.tools.gui.CenterFormat;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.shop.upgrade.AbstractUpgradeShopLayoutHandler;
import de.marcely.bedwars.shop.upgrade.UpgradeShop;

public final class HypixelUpgradeShopLayout extends AbstractUpgradeShopLayoutHandler {
   private ItemStack trapMenuIcon = XMaterial.LADDER.parseItem();

   public void readConfigProperties(ConfigurationSection var1) {
      this.trapMenuIcon = readItemStack(var1, "trap-menu-icon", this.trapMenuIcon);
   }

   public void writeConfigProperties(ConfigurationSection var1) {
      var1.set("trap-menu-icon", ItemStackUtil.serializeItemStack(this.trapMenuIcon));
   }

   public GUI build(OpenEvent var1) {
      boolean var2 = (Boolean)var1.getData(false);
      ChestGUI var3 = new ChestGUI(var2 ? 3 : 5, var1.getDefaultGUITitle());
      if (!var2) {
         ArrayList<GUIItem> var4 = new ArrayList<>();

         for (UpgradeLevel var6 : var1.getUpgradeLevels()) {
            if (!var6.isTrap()) {
               var4.add(var1.build(var6, false));
            }
         }

         if (this.hasTraps(var1.getUpgradeLevels())) {
            ItemStack var10 = ItemBuilder.of(this.trapMenuIcon).cloned().friendlyDescription(Message.of(Messages.UpgradeShop_HyPixel_Traps_Menu_Button).done(var1.getPlayer()), ChatColor.GRAY).build();
            var4.add(new GUIItem(var10, (var1x, var2x, var3x) -> var1.refresh(true)));
         }

         for (GUIItem var15 : var4) {
            var3.addItem(var15, AddItemCondition.within(0, 8, 1, 1));
         }

         var3.formatRow(1, CenterFormat.CENTRALIZED);
         AddItemCondition var7 = AddItemCondition.within(0, 8, 2, 2);
         ItemStack var12 = ItemBuilder.of(XMaterial.GRAY_STAINED_GLASS_PANE)
            .friendlyDescription(Message.of(Messages.UpgradeShop_HyPixel_Separator).done(var1.getPlayer()), ChatColor.GRAY)
            .build();

         for (int var16 = 0; var16 < 9; var16++) {
            var3.addItem(var12, var7);
         }

         UpgradeShop.populateTrapQueueRow(var3, var1, 3);
      } else {
         for (UpgradeLevel var13 : var1.getUpgradeLevels()) {
            if (var13.isTrap()) {
               var3.addItem(var1.build(var13, false), AddItemCondition.within(0, 8, 1, 1));
            }
         }

         ItemStack var9 = ItemBuilder.of(XMaterial.ARROW).friendlyDescription(Message.of(Messages.UpgradeShop_HyPixel_Back_Button).done(var1.getPlayer()), ChatColor.GRAY).build();
         GUIItem var14 = new GUIItem(var9, (var1x, var2x, var3x) -> var1.refresh(false));
         var3.setItem(var14, 4, 2);
      }

      return var3;
   }

   private boolean hasTraps(List<UpgradeLevel> var1) {
      for (UpgradeLevel var3 : var1) {
         if (var3.isTrap()) {
            return true;
         }
      }

      return false;
   }
}
