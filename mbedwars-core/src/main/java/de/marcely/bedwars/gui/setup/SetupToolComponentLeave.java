package de.marcely.bedwars.gui.setup;

import de.marcely.bedwars.gui.setup.SetupToolSession.HotbarItem.a_;
import org.bukkit.Material;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class SetupToolComponentLeave extends SetupToolComponent {
   public SetupToolComponentLeave(SetupToolSession var1) {
      super(var1);
   }

   @Override
   public void onRegister() {
      this.setSlot(8, new a_().item(new ItemStack(Material.CHEST)).name(Message.of(Messages.Lobby_Item_Leave)).useListener(var1 -> {
         if (var1.getAction() == Action.RIGHT_CLICK_BLOCK || var1.getAction() == Action.RIGHT_CLICK_AIR) {
            this.Yd.getManager().deactivate(this.Yd.getPlayer());
         }
      }));
   }
}
