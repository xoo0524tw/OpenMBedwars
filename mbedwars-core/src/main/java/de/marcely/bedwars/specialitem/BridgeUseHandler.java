package de.marcely.bedwars.specialitem;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.tools.PersistentBlockData;
import de.marcely.bedwars.tools.VarParticle;
import de.marcely.bedwars.tools.location.IntXYZ;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class BridgeUseHandler extends DefaultSpecialItemUseSession {
   private BukkitTask task;

   public BridgeUseHandler(PlayerUseSpecialItemEvent var1) {
      super(var1);
   }

   @Override
   public void handleUse(PlayerUseSpecialItemEvent var1) {
      Player var2 = var1.getPlayer();
      Arena var3 = (Arena)var1.getArena().getNative();
      Team var4 = var3.getPlayersHandler().getTeam(var2);
      Location var5 = var2.getLocation().add(0.0, -1.0, 0.0);
      World var6 = var5.getWorld();
      PersistentBlockData var7 = null;
      int var8 = -1;
      if (!(var5.getY() < BukkitUtil.getMinHeight(var6)) && !(var5.getY() >= var6.getMaxHeight())) {
         if (ConfigValue.dye_block) {
            var7 = ConfigValue.bridge_material.getDyedData(var4.getDyeColor());
         } else {
            var7 = ConfigValue.bridge_material;
         }

         if (ConfigValue.bridge_needsmaterials) {
            var8 = BukkitUtil.countItems(var2, var7.getMaterial());
            if (var8 == 0) {
               Message.of(Messages.Bridge_NotEnoughMaterials).withPlaceholder("material", MaterialUtil.formatName(var7.getMaterial(), true)).send(var2);
               this.stop();
               return;
            }
         } else {
            var8 = ConfigValue.bridge_maxlength;
         }

         Vector var9 = var5.toVector();
         int var10 = var8 > ConfigValue.bridge_maxlength ? ConfigValue.bridge_maxlength : var8;
         var5.setPitch(0.0F);
         if (var10 > 0) {
            Service.playerAchievementsStorage.getOrLoadSync(var2, var0 -> var0.earn(DefaultPlayerAchievement.USE_BRIDGE));
            this.takeItem();
            this.placeBridgeStep(var3, var2, var5, var9, var10, var7);
         }
      } else {
         this.stop();
      }
   }

   @Override
   public void handleStop() {
      if (this.task != null) {
         this.task.cancel();
      }
   }

   private void placeBridgeStep(Arena var1, Player var2, Location var3, Vector var4, int var5, PersistentBlockData var6) {
      Location var7 = var4.toLocation(var1.getGameWorld());
      Block var8 = var7.getBlock();
      boolean var9 = !ConfigValue.bridge_needsmaterials || BukkitUtil.countItems(var2, var6.getMaterial()) >= 1;
      if (var9 && canPlaceBridgeBlock(var2, var8, var7, var1)) {
         Service.asyncSpontaneousProcessor.execute(() -> {
            Sounds.BRIDGE_BUILD.play(var7);

            for (int var1x = 0; var1x < 3; var1x++) {
               VarParticle.PARTICLE_CLOUD.play(var7);
            }
         });
         var6.place(var8, true);
         if (ConfigValue.bridge_needsmaterials) {
            BukkitUtil.takeItems(var2, var6.getMaterial(), 1);
         }

         var1.markPlayerPlacedBlock(new IntXYZ(var8));
      }

      if (var5 > 0) {
         this.task = Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
            Vector var7x = var4.add(var3.getDirection());
            this.placeBridgeStep(var1, var2, var3, var7x, var5 - 1, var6);
         }, 2L);
      } else {
         this.stop();
      }
   }

   private static boolean canPlaceBridgeBlock(Player var0, Block var1, Location var2, Arena var3) {
      if (var1.getType().isSolid()) {
         return false;
      }

      if (!var3.canModifyBlock(var0, var1, null, false, false, true)) {
         return false;
      }

      for (Entity var5 : var2.getWorld().getNearbyEntities(var2.add(0.5, 0.5, 0.5), 0.5, 0.5, 0.5)) {
         if (var5 instanceof LivingEntity && (var5.getType() != EntityType.PLAYER || !Service.spectatorsContainer.isSpectating((Player)var5))) {
            return false;
         }
      }

      return true;
   }
}
