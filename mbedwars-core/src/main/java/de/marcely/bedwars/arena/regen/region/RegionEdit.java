package de.marcely.bedwars.arena.regen.region;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.compat.material.ItemStackUtil;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.PluginHook;
import de.marcely.bedwars.hook.worldedit.WorldEditInjection;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.Util;

public final class RegionEdit extends PluginHook {
   private WorldEditInjection Dk = null;

   @Override
   public HookTarget getTarget() {
      return HookTarget.RegionEdit;
   }

   @Override
   public void onEnable(Plugin var1) {
      Plugin var2 = Bukkit.getServer().getPluginManager().getPlugin("WorldEdit");
      if (var2 != null && var2.isEnabled()) {
         this.Dk = WorldEditInjection.create(var2);
      }
   }

   @Override
   public void onDisable() {
   }

   public boolean hasWorldEdit() {
      return this.Dk != null;
   }

   public void onPlayerInteract(PlayerInteractEvent var1) {
      if (this.Dk == null && var1.getClickedBlock() != null && var1.getItem() != null) {
         ItemStack var2 = var1.getItem();
         if (var1.getItem().getType() == XMaterial.WOODEN_AXE.get()) {
            String var3 = ItemStackUtil.getDisplayName(var1.getItem());
            if (var3.equals(Util.POSITION_AXE_TITLE)) {
               var1.setCancelled(true);
               RegionEditPlayer var4 = this.getPlayerSelection(var1.getPlayer());
               Location var5 = var1.getClickedBlock().getLocation();
               if (var1.getAction() == Action.LEFT_CLICK_BLOCK) {
                  var4.setPos1(var5);
                  Message.of(Messages.WorldEdit_Changed)
                     .withPlaceholder("id", "1")
                     .withPlaceholder("x", "" + var5.getBlockX())
                     .withPlaceholder("y", "" + var5.getBlockY())
                     .withPlaceholder("z", "" + var5.getBlockZ())
                     .send(var1.getPlayer());
               } else if (var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
                  var4.setPos2(var5);
                  Message.of(Messages.WorldEdit_Changed)
                     .withPlaceholder("id", "2")
                     .withPlaceholder("x", "" + var5.getBlockX())
                     .withPlaceholder("y", "" + var5.getBlockY())
                     .withPlaceholder("z", "" + var5.getBlockZ())
                     .send(var1.getPlayer());
               }
            }
         }
      }
   }

   public RegionEditPlayer getPlayerSelection(Player var1) {
      return (RegionEditPlayer)Service.weakMetadataStore
         .computeIfAbsent(var1, Key.REGION_EDIT_SELECTION, () -> (RegionEditPlayer)(this.Dk != null ? new RegionEditPlayerWorldEdit(var1, this.Dk) : new RegionEditPlayerBasic(var1)));
   }
}
