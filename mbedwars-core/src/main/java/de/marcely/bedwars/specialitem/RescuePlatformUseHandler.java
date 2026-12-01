package de.marcely.bedwars.specialitem;

import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.tools.PersistentBlockData;
import de.marcely.bedwars.tools.VarParticle;
import de.marcely.bedwars.tools.location.IntXYZ;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;

public final class RescuePlatformUseHandler extends DefaultSpecialItemUseSession {
   private BukkitTask task;

   public RescuePlatformUseHandler(PlayerUseSpecialItemEvent var1) {
      super(var1);
   }

   @Override
   public boolean isStoppedWithPlayerQuit() {
      return false;
   }

   @Override
   public void handleUse(PlayerUseSpecialItemEvent var1) {
      Player var2 = var1.getPlayer();
      final Arena var3 = (Arena)var1.getArena().getNative();
      Location var4 = var2.getLocation().clone();
      World var5 = var4.getWorld();
      if (!(var4.getY() < BukkitUtil.getMinHeight(var5)) && !(var4.getY() >= var5.getMaxHeight())) {
         final List var6 = placePlatform(
            var2, var3, var4.add(0.0, ConfigValue.rescueplatform_y_difference, 0.0), ConfigValue.rescueplatform_material, ConfigValue.rescueplatform_width
         );
         if (var6.isEmpty()) {
            this.stop();
         } else {
            Service.playerAchievementsStorage.getOrLoadSync(var2, var0 -> var0.earn(DefaultPlayerAchievement.USE_RESCUE_PLATFORM));
            Sounds.EXTRAITEM_RESCUEPLATFORM_USE.play(var2);
            this.takeItem();
            if (ConfigValue.rescueplatform_autobreak_enabled) {
               this.task = (new BukkitRunnable() {
                  public void run() {
                     RescuePlatformUseHandler.this.scheduleAutoBreak(var3, var6);
                  }
               }).runTaskLater(MBedwars.instance, ConfigValue.rescueplatform_autobreak_time * 20);
            } else {
               this.stop();
            }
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

   private void scheduleAutoBreak(final Arena var1, final List<Block> var2) {
      this.task = (new BukkitRunnable() {
         public void run() {
            if (var2.isEmpty()) {
               RescuePlatformUseHandler.this.stop();
            } else {
               Block var1x = (Block)var2.remove(ThreadLocalRandom.current().nextInt(var2.size()));
               if (ConfigValue.rescueplatform_material.matches(var1x)) {
                  var1x.setType(Material.AIR);
                  var1.unmarkPlayerPlacedBlock(new IntXYZ(var1x));
                  Service.asyncSpontaneousProcessor.execute(() -> {
                     VarParticle.newDyedParticle(Color.GREEN).play(var1x.getLocation().add(0.5, 0.5, 0.5));
                     Sounds.EXTRAITEM_RESCUEPLATFORM_AUTOBREAK.play(var1x.getLocation());
                  });
               }
            }
         }
      }).runTaskTimer(MBedwars.instance, 5L, 5L);
   }

   private static List<Block> placePlatform(Player var0, Arena var1, Location var2, PersistentBlockData var3, int var4) {
      ArrayList var5 = new ArrayList();
      int var6 = var2.getBlockX();
      int var7 = var2.getBlockY();
      int var8 = var2.getBlockZ();
      int var9 = var4 * var4;

      for (int var10 = var6 - var4; var10 <= var6 + var4; var10++) {
         for (int var11 = var8 - var4; var11 <= var8 + var4; var11++) {
            if ((var6 - var10) * (var6 - var10) + (var8 - var11) * (var8 - var11) <= var9) {
               IntXYZ var12 = new IntXYZ(var10, var7, var11);
               Block var13 = var12.getBlock(var2.getWorld());
               if (canPlacePlatformBlock(var0, var13, var1)) {
                  var3.place(var13, true);
                  var1.markPlayerPlacedBlock(var12);
                  var5.add(var13);
               }
            }
         }
      }

      return var5;
   }

   private static boolean canPlacePlatformBlock(Player var0, Block var1, Arena var2) {
      return var1.getType().isSolid() ? false : var2.canModifyBlock(var0, var1, null, false, false, true);
   }
}
