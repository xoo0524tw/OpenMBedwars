package de.marcely.bedwars.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.material.CustomItemStack;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.SpecialItemUse;

public final class PlayerItemConsume implements Listener {
   @EventHandler
   public void onPlayerItemConsume(PlayerItemConsumeEvent var1) {
      Player var2 = var1.getPlayer();
      Arena var3 = Service.arenasContainer.getArenaByPlayer(var2);
      ItemStack var4 = var1.getItem();
      if (var3 != null) {
         ItemMeta var5 = var4.getItemMeta();
         CustomItemStack var6 = CustomItemStack.fromItemMeta(var5);
         if (var6 == CustomItemStack.SPECIAL_ITEM) {
            boolean var7 = !Version.getHandler().isMainHandConsume(var1);
            boolean var8 = SpecialItemUse.tryUse(var2, var3, null, null, var5, var4, var7, var1.isCancelled());
            var1.setCancelled(var8);
         }
      }
   }
}
