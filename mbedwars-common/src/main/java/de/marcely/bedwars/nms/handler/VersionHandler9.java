package de.marcely.bedwars.nms.handler;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import de.marcely.bedwars.nms.VersionHandler;

public abstract class VersionHandler9 extends VersionHandler {
   public VersionHandler9(int var1) {
      super(var1);
   }

   public void playSound(Location var1, String var2, float var3, float var4) {
      var1.getWorld().playSound(var1, var2, var3, var4);
   }

   public void playSound(Player var1, Location var2, String var3, float var4, float var5) {
      var1.playSound(var2, var3, var4, var5);
   }

   @Override
   public boolean isMainHandInteract(PlayerInteractEvent var1) {
      return var1.getHand() == EquipmentSlot.HAND;
   }

   @Override
   public boolean isMainHandInteractEntity(PlayerInteractEntityEvent var1) {
      return var1.getHand() == EquipmentSlot.HAND;
   }

   @Override
   public boolean isMainHandConsume(PlayerItemConsumeEvent var1) {
      return var1.getItem().isSimilar(var1.getPlayer().getInventory().getItemInMainHand());
   }
}
