package de.marcely.bedwars.gui.setup;

import de.marcely.bedwars.gui.setup.SetupToolSession.HotbarItem.a_;
import de.marcely.bedwars.api.event.player.PlayerInteractHologramEntityEvent;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import de.marcely.bedwars.api.world.hologram.skin.HolographicHologramSkin;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.VarParticle;
import de.marcely.bedwars.tools.gui.CenterFormat;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import de.marcely.bedwars.tools.location.XYZ;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.arena.spawner.Spawner;
import de.marcely.bedwars.config.SkullTexture;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class SetupToolComponentSpawner extends SetupToolComponent {
   private SetupToolComponentSpawner.BlockSelection Ye;

   public SetupToolComponentSpawner(SetupToolSession var1) {
      super(var1);
   }

   @Override
   public void onRegister() {
      this.setSlot(2, new a_().item(XMaterial.SPAWNER.parseItem()).name(Message.of(Messages.SetupTool_Spawner)).useListener(this::onInteract).holoListener(this::onInteractHologram));
   }

   @Override
   public void onUnregister() {
      if (this.Ye != null) {
         this.Ye.stop();
      }
   }

   private void onInteract(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
         Block var2 = var1.getClickedBlock().getRelative(var1.getBlockFace());
         if (var2.getType().isSolid() && !var2.getRelative(BlockFace.UP).getType().isSolid()) {
            var2 = var2.getRelative(BlockFace.UP);
         }

         this.selectBlock(var2);
      }
   }

   private void onInteractHologram(PlayerInteractHologramEntityEvent var1) {
      if (!var1.isPunch()) {
         HologramEntity var2 = var1.getEntity();
         if (var2.getSkinType() == HologramSkinType.ARMOR_STAND) {
            Arena var3 = this.Yd.getArena();
            Optional var4 = var3.getSpawnerVisibilityHolograms()
               .stream()
               .filter(var1x -> var1x.getKey() == var2)
               .map(var0 -> ((Spawner)((List)var0.getValue()).get(0)).getLocation())
               .findAny();
            if (var4.isPresent()) {
               this.selectBlock(((XYZ)var4.get()).toLocation(var3.getGameWorld()).getBlock());
            }
         }
      }
   }

   private void selectBlock(Block var1) {
      if (this.Ye != null) {
         this.Ye.stop();
         if (this.Ye.Yg.equals(var1)) {
            this.Ye = null;
            this.openSpawnerGUI(var1, true, 0);
            return;
         }
      }

      this.Ye = SetupToolComponentSpawner.BlockSelection.create(var1, this.Yd.getPlayer());
   }

   private void openSpawnerGUI(Block var1, boolean var2, int var3) {
      Player var4 = this.Yd.getPlayer();
      Arena var5 = this.Yd.getArena();
      byte var6 = 7;
      byte var7 = 14;
      List var8 = Registry.DROP_TYPE.getValues().stream().skip(var3 * 14).limit(15L).collect(Collectors.toList());
      boolean var9 = var8.size() > 14;
      if (var9) {
         var8.remove(var8.size() - 1);
      }

      if (var8.isEmpty()) {
         if (var3 <= 0) {
            var4.sendMessage(ChatColor.RED + "No drop types available.");
         } else {
            this.openSpawnerGUI(var1, false, var3 - 1);
         }
      } else {
         int var10 = (int)Math.ceil(var8.size() / 7.0) * 3;
         ChestGUI var11 = new ChestGUI(var10);
         Spawner[] var12 = var5.getSpawnersAt(var1.getLocation());

         for (int var13 = 0; var13 < var8.size(); var13++) {
            DropType var14 = (DropType)var8.get(var13);
            Spawner[] var15 = Arrays.stream(var12).filter(var1x -> var1x.getInternalDropType() == var14).toArray(Spawner[]::new);
            int var16 = var13 % 7 + 1;
            int var17 = var13 / 7 * 3 + 1;
            var11.setItem(this.buildDropTypeIcon(var14), var16, var17);
            boolean var18 = var15.length == 0;
            ItemStack var19;
            if (var18) {
               var19 = SkullTexture.GREEN_PLUS.createItemBuilder().name(ChatColor.GREEN + "+1").build();
            } else {
               var19 = new ItemStack(Material.AIR);
            }

            var11.setItem(var19, var16, var17 - 1, (var6x, var7x, var8x) -> {
               if (var18) {
                  var5.addSpawner(Spawner.create(var14, var5, new XYZ(var1.getLocation())));
                  var5.save();
                  this.openSpawnerGUI(var1, false, var3);
               }
            });
            final boolean var18f = var15.length > 0;
            if (var18f) {
               var19 = SkullTexture.RED_MINUS.createItemBuilder().name(ChatColor.RED + "-1").build();
            } else {
               var19 = new ItemStack(Material.AIR);
            }

            var11.setItem(var19, var16, var17 + 1, (var6x, var7x, var8x) -> {
               if (var18f) {
                  var15[0].remove();
                  var5.save();
                  this.openSpawnerGUI(var1, false, var3);
               }
            });
         }

         var11.formatAnyRow(CenterFormat.CENTRALIZED_EVEN, 1, 7);
         if (var3 >= 1) {
            var11.setItem(
               ItemBuilder.of(XMaterial.ARROW).name(ChatColor.WHITE + Message.of(Messages.SetupGUI_PrevPage).done(var4)).build(),
               0,
               var10 - 1,
               (var3x, var4x, var5x) -> this.openSpawnerGUI(var1, false, var3 - 1)
            );
         }

         if (var9) {
            var11.setItem(
               ItemBuilder.of(XMaterial.ARROW).name(ChatColor.WHITE + Message.of(Messages.SetupGUI_NextPage).done(var4)).build(),
               8,
               var10 - 1,
               (var3x, var4x, var5x) -> this.openSpawnerGUI(var1, false, var3 + 1)
            );
         }

         var11.open(var4);
         if (var2) {
            Sounds.SETUPGUI_CLICK_PRIMARY.play(var4);
         } else {
            Sounds.SETUPGUI_CLICK_SWITCH.play(var4);
         }
      }
   }

   private ItemStack buildDropTypeIcon(DropType var1) {
      Player var2 = this.Yd.getPlayer();
      ItemBuilder var3 = ItemBuilder.of(var1.getIcon());
      if (var3.isMetaless()) {
         var3 = ItemBuilder.of(Material.STONE);
      }

      return var3.name(ChatColor.WHITE + var1.getName(var2)).build();
   }

   public static final class BlockSelection {
      public static VarParticle Yf = VarParticle.newDyedParticle(Color.ORANGE);
      public final Block Yg;
      public BukkitTask particleTask;
      public HologramEntity Yh;

      public void stop() {
         this.particleTask.cancel();
         this.Yh.remove();
      }

      private void spawnParticles() {
         double var1 = 0.3333333333333333;

         for (double var3 = 0.0; var3 < 1.0; var3 += 0.3333333333333333) {
            for (int var5 = 0; var5 <= 1; var5++) {
               Yf.play(this.Yg.getLocation().add(var3, 0.0, var5));
               Yf.play(this.Yg.getLocation().add(var5, 0.0, var3));
               Yf.play(this.Yg.getLocation().add(var3, 1.0, var5));
               Yf.play(this.Yg.getLocation().add(var5, 1.0, var3));
               Yf.play(this.Yg.getLocation().add(var5, var3, 0.0));
               Yf.play(this.Yg.getLocation().add(var5, var3, 1.0));
            }
         }
      }

      public static SetupToolComponentSpawner.BlockSelection create(Block var0, Player var1) {
         SetupToolComponentSpawner.BlockSelection var2 = new SetupToolComponentSpawner.BlockSelection(var0);
         var2.particleTask = Bukkit.getScheduler().runTaskTimer(MBedwars.instance, var2::spawnParticles, 1L, 1L);
         Location var3 = var0.getLocation().add(0.5, 1.0, 0.5);
         ImplWorldStorage var4 = ImplWorldStorage.getOrLoad(var3.getWorld());
         HologramEntity var5 = var2.Yh = var4.spawnHologram(HologramSkinType.HOLOGRAM, var3);
         HolographicHologramSkin var6 = (HolographicHologramSkin)var5.getSkin();
         var6.setLines(new String[]{"" + ChatColor.YELLOW + ChatColor.ITALIC + Message.of(Messages.SetupTool_PlaceAgainConfirm).done(var1)});
         return var2;
      }

      @Generated
      public BlockSelection(Block var1) {
         this.Yg = var1;
      }
   }
}
