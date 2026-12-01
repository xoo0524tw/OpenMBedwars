package de.marcely.bedwars.gui.setup;

import de.marcely.bedwars.gui.setup.SetupToolSession.HotbarItem.a_;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType.SlotType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class SetupToolComponentFreeBuild extends SetupToolComponent {
   public SetupToolComponentFreeBuild(SetupToolSession var1) {
      super(var1);
   }

   @Override
   public void onRegister() {
      this.resetSlot();
   }

   public void resetSlot() {
      Player var1 = this.Yd.getPlayer();
      this.setSlot(
         0,
         new a_()
            .item(XMaterial.RED_STAINED_GLASS_PANE.parseItem())
            .name(Message.ofString("" + ChatColor.GRAY + ChatColor.ITALIC + "< " + Message.of(Messages.SetupTool_FreeBuild).done(var1) + " >"))
            .useListener(this::onInteract)
            .invListener(this::onInventoryClick)
      );
   }

   public boolean isPlaceholderItem(ItemStack var1) {
      return var1 != null && var1.getType() == XMaterial.RED_STAINED_GLASS_PANE.get() ? var1.getItemMeta().hasDisplayName() : false;
   }

   private void onInteract(PlayerInteractEvent var1) {
      if (var1.getAction() != Action.RIGHT_CLICK_BLOCK || !this.isPlaceholderItem(var1.getItem())) {
         var1.setCancelled(false);
      }
   }

   private void onInventoryClick(InventoryClickEvent var1) {
      if (var1.getSlotType() == SlotType.QUICKBAR) {
         Player var2 = (Player)var1.getWhoClicked();
         PlayerInventory var3 = var2.getInventory();
         int var4 = var1.getSlot();
         ItemStack var5 = var3.getItem(var4);
         boolean var6 = var5 == null || var5.getType() == Material.AIR;
         ItemStack var7 = var1.getCurrentItem();
         boolean var8 = var7 == null || var7.getType() == Material.AIR;
         ItemStack var9 = var1.getCursor();
         boolean var10 = var9 == null || var9.getType() == Material.AIR;
         if (var6 && var8 && !var10) {
            var2.getInventory().setItem(0, var9);
            var2.getInventory().setHeldItemSlot(0);
         } else {
            if (var4 == 0) {
               if (var10) {
                  this.resetSlot();
               } else {
                  var1.setCancelled(false);
               }
            }
         }
      }
   }
}
