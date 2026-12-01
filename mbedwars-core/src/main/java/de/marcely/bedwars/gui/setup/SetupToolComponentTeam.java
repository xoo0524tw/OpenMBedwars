package de.marcely.bedwars.gui.setup;

import de.marcely.bedwars.gui.setup.SetupToolSession.HotbarItem.a_;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerInteractHologramEntityEvent;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import de.marcely.bedwars.api.world.hologram.skin.NPCHologramSkin;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.location.XYZYP;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.material.CustomItemStack;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.nbt.value.StringValue;

public final class SetupToolComponentTeam extends SetupToolComponent {
   public final Team Yi;
   private SetupToolComponentTeam.SpawnPreview Yj;

   public SetupToolComponentTeam(SetupToolSession var1, Team var2) {
      super(var1);
      this.Yi = var2;
   }

   @Override
   public void onRegister() {
      this.registerItems();
   }

   private void registerItems() {
      ItemStack var1 = this.Yi.newItemInstance();
      ItemMeta var2 = var1.getItemMeta();
      CustomItemStack.TEAM_BED.applyToItem(var1);
      Version.getHandler().setCustomTag(var2, "team", new StringValue(this.Yi.name()));
      var1.setItemMeta(var2);
      this.setSlot(4, new a_().item(var1).name(Message.of(Messages.SetupTool_Bed)).useListener(this::onBedInteract));
      this.setSlot(5, new a_().item(XMaterial.SHEEP_SPAWN_EGG.parseItem()).name(Message.of(Messages.SetupTool_SpawnPoint)).useListener(this::onSpawnInteract).holoListener(this::onInteractHologram));
   }

   private void onBedInteract(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.LEFT_CLICK_BLOCK) {
         Block var2 = var1.getClickedBlock();
         if (!MaterialUtil.isBed(var2.getType(), true)) {
            return;
         }
      }

      var1.setCancelled(false);
      Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> this.registerItems(), 1L);
   }

   private void onSpawnInteract(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.RIGHT_CLICK_BLOCK || var1.getAction() == Action.RIGHT_CLICK_AIR) {
         Arena var2 = this.Yd.getArena();
         Player var3 = this.Yd.getPlayer();
         Location var4 = var3.getLocation();
         var2.getTeamsHandler().setSpawnLocation(new XYZYP(var4), this.Yi);
         var2.save();
         Message.of(Messages.Changed_TeamSpawn).withPlaceholder("color", this.Yi.getDisplayName(var3)).withPlaceholder("colorcode", "" + this.Yi.getBungeeChatColor()).send(var3);
         Sounds.SETUPGUI_CLICK_PRIMARY.play(var3);
         if (this.Yj != null) {
            this.Yj.cancel();
         }

         this.Yj = SetupToolComponentTeam.SpawnPreview.create(var4, this.Yi, var3);
      }
   }

   private void onInteractHologram(PlayerInteractHologramEntityEvent var1) {
      if (var1.isPunch()) {
         if (this.Yj != null && this.Yj.Yk == var1.getEntity()) {
            this.Yj.cancel();
         }
      }
   }

   @Generated
   public Team getTeam() {
      return this.Yi;
   }

   public static final class SpawnPreview {
      private final HologramEntity Yk;
      private final BukkitTask Yl;

      public void cancel() {
         this.Yk.remove();
         this.Yl.cancel();
      }

      public static SetupToolComponentTeam.SpawnPreview create(Location var0, Team var1, Player var2) {
         ImplWorldStorage var3 = ImplWorldStorage.getOrLoad(var0.getWorld());
         final HologramEntity var4 = var3.spawnHologram(HologramSkinType.NPC, var0);
         NPCHologramSkin var5 = (NPCHologramSkin)var4.getSkin();
         var5.getEquipment().setItem(Slot.MAIN_HAND, MaterialDyeGroup.WOOL.createItem(var1.getDyeColor()));
         var5.getEquipment().setItem(Slot.HELMET, ItemBuilder.of(XMaterial.LEATHER_HELMET).dye(var1).build());
         byte var6 = 11;
         final Consumer var7 = var3x -> var4.setDisplayName(
            Message.of(Messages.SetupTool_SpawnPoint_Preview).withPlaceholder("team", var1.getBungeeChatColor() + var1.getDisplayName(var2)).withPlaceholder("time", var3x).done(var2)
         );
         var7.accept(11);
         BukkitTask var8 = (new BukkitRunnable() {
            public int Ym = 11;

            public void run() {
               if (--this.Ym <= 0) {
                  var4.remove();
                  this.cancel();
               } else {
                  var7.accept(this.Ym);
               }
            }
         }).runTaskTimer(MBedwars.instance, 0L, 20L);
         return new SetupToolComponentTeam.SpawnPreview(var4, var8);
      }

      @Generated
      public SpawnPreview(HologramEntity var1, BukkitTask var2) {
         this.Yk = var1;
         this.Yl = var2;
      }
   }
}
