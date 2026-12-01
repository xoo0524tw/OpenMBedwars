package de.marcely.bedwars.gui.setup;

import de.marcely.bedwars.gui.setup.SetupToolSession.HotbarItem.a_;
import de.marcely.bedwars.api.event.player.PlayerInteractHologramEntityEvent;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.api.world.hologram.skin.DamageableSkin;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class SetupToolComponentDealer extends SetupToolComponent {
   public SetupToolComponentDealer(SetupToolSession var1) {
      super(var1);
   }

   @Override
   public void onRegister() {
      this.setSlot(6, new a_().item(XMaterial.VILLAGER_SPAWN_EGG.parseItem()).name(Message.of(Messages.SetupTool_Dealer)).useListener(this::onInteract).holoListener(this::onInteractHologram));
   }

   private void onInteract(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.RIGHT_CLICK_BLOCK || var1.getAction() == Action.RIGHT_CLICK_AIR) {
         Player var2 = this.Yd.getPlayer();
         ChestGUI var3 = new ChestGUI(3, Message.of(Messages.SetupTool_SelectType).done(var2));
         var3.setItem(
            ItemBuilder.of(XMaterial.VILLAGER_SPAWN_EGG).name(ChatColor.WHITE + Message.of(Messages.SetupTool_Type_Dealer).done(var2)).build(),
            2,
            1,
            (var1x, var2x, var3x) -> this.spawnDealer(HologramControllerType.DEALER)
         );
         var3.setItem(
            ItemBuilder.of(XMaterial.COW_SPAWN_EGG).name(ChatColor.WHITE + Message.of(Messages.SetupTool_Type_UpgradeDealer).done(var2)).build(),
            6,
            1,
            (var1x, var2x, var3x) -> this.spawnDealer(HologramControllerType.UPGRADE_DEALER)
         );
         Sounds.SETUPGUI_CLICK_PRIMARY.play(var2);
         var3.open(var2);
      }
   }

   private void spawnDealer(HologramControllerType var1) {
      Player var2 = this.Yd.getPlayer();
      ((ImplWorldStorage)Registry.WORLD_STORAGE.get(var2.getWorld().getName()).get()).spawnHologram(var1, var2.getLocation()).setPersistent(true);
      if (var1 == HologramControllerType.DEALER) {
         Message.of(Messages.Spawned_Dealer).send(var2);
      } else {
         Message.of(Messages.Spawned_UpgradeDealer).send(var2);
      }

      var2.closeInventory();
      Sounds.SETUPGUI_CLICK_SWITCH.play(var2);
   }

   private void onInteractHologram(PlayerInteractHologramEntityEvent var1) {
      if (var1.isPunch()) {
         HologramEntity var2 = var1.getEntity();
         if (var2.isPersistent()) {
            HologramControllerType var3 = var2.getControllerType();
            if (var3 == HologramControllerType.DEALER || var3 == HologramControllerType.UPGRADE_DEALER) {
               ((DamageableSkin)var2.getSkin()).setHealth(0.0F);
            }
         }
      }
   }
}
