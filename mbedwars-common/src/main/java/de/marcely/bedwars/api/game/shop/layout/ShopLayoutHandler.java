package de.marcely.bedwars.api.game.shop.layout;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.game.shop.ShopItem;
import de.marcely.bedwars.api.game.shop.ShopPage;
import de.marcely.bedwars.api.player.PlayerProperties;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.VillagerOffer;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.List;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface ShopLayoutHandler {
   GUI build(ShopLayoutHandler.OpenEvent var1);

   default void readConfigProperties(ConfigurationSection var1) {
   }

   default void writeConfigProperties(ConfigurationSection var1) {
   }

   interface OpenEvent {
      ShopLayout getLayout();

      Player getPlayer();

      @Nullable
      Arena getArena();

      PlayerProperties getPlayerProperties();

      String getSituationalGUITitle();

      boolean isGUITitleAsShopPage();

      List<ShopPage> getPages();

      @Nullable
      ShopPage getOpenPage();

      void setOpenPage(@Nullable ShopPage var1);

      List<? extends ShopItem> getPageItems();

      Object getData();

      <T> T getData(T var1);

      void refresh();

      GUIItem build(ShopItem var1);

      default GUIItem build(ShopPage var1) {
         return this.build(var1, null);
      }

      GUIItem build(ShopPage var1, Object var2);

      VillagerOffer buildOffer(ShopItem var1);

      GUIItem buildHome(ItemStack var1);

      @Nullable
      ChestGUI getPostGUI();
   }
}
