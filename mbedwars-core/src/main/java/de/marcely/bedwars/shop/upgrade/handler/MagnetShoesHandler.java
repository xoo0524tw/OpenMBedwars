package de.marcely.bedwars.shop.upgrade.handler;

import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.game.specialitem.SpecialItemType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import de.marcely.bedwars.specialitem.DefaultSpecialItemUseSession;

public final class MagnetShoesHandler extends DefaultSpecialItemUseSession {
   public MagnetShoesHandler(PlayerUseSpecialItemEvent var1) {
      super(var1);
   }

   @Override
   public void handleUse(PlayerUseSpecialItemEvent var1) {
      PlayerInventory var2 = var1.getPlayer().getInventory();
      int var3 = var1.getInventorySlot();
      var1.setTakingItem(false);
      var2.setBoots(var2.getItem(var3));
      var2.setItem(var3, null);
      this.stop();
   }

   @Override
   public void handleStop() {
   }

   public static boolean isWearingMagnetShoes(Player var0) {
      ItemStack var1 = var0.getInventory().getBoots();
      return var1 != null && SpecialItemType.MAGNETIC_SHOES.getItem().isSpecialItem(var1);
   }
}
