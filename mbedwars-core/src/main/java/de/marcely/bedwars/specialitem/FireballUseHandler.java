package de.marcely.bedwars.specialitem;

import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemFireballEvent;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.tools.PersistentBlockData;
import de.marcely.bedwars.tools.VarParticle;
import de.marcely.bedwars.tools.location.XYZ;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.nms.handler.VersionHandler21;
import de.marcely.bedwars.util.BlockUtil;
import de.marcely.bedwars.util.Util;

public final class FireballUseHandler extends DefaultSpecialItemUseSession {
   private Arena arena;
   private Fireball fireball;
   private BukkitTask tickTask;
   private int lastChunkX = Integer.MAX_VALUE;
   private int lastChunkZ;
   private int traversedChunks = -1;

   public FireballUseHandler(PlayerUseSpecialItemEvent var1) {
      super(var1);
   }

   @Override
   public void handleUse(PlayerUseSpecialItemEvent var1) {
      Player var2 = var1.getPlayer();
      Location var3 = var2.getEyeLocation();
      Vector var4 = var3.getDirection();
      PlayerUseSpecialItemFireballEvent var5 = new PlayerUseSpecialItemFireballEvent(
         var1,
         var2,
         var3.add(var4),
         var4,
         ConfigValue.fireball_yield,
         ConfigValue.fireball_fly_speed * 7.0,
         ConfigValue.fireball_fly_straight,
         this.canAutoIgnite(var2) ? ConfigValue.fireball_air_jump_ticks : null
      );
      Bukkit.getPluginManager().callEvent(var5);
      this.arena = var1.getArena() != null ? (Arena)var1.getArena().getNative() : null;
      Service.playerAchievementsStorage.getOrLoadSync(var2, var0 -> var0.earn(DefaultPlayerAchievement.USE_FIREBALL));
      Sounds.EXTRAITEM_FIREBALL_USE.play(var2);
      this.takeItem();
      this.fireball = (Fireball)var5.getShooter().launchProjectile(Fireball.class);
      this.fireball.setYield(var5.getYield());
      Util.setCompanionOwner(this.fireball, var2);
      this.fireball.teleport(var5.getSpawnLocation());
      this.tickTask = Bukkit.getScheduler().runTaskTimer(MBedwars.instance, () -> {
         if (this.fireball.isDead()) {
            this.stop();
         } else {
            Location var2x = this.fireball.getLocation();
            if (this.arena != null && !this.arena.isInside(var2x) && !this.isWithinArenaMargin(var2x)) {
               this.playOutOfBoundsEffect(var2x);
               this.stop();
            } else {
               int var3x = var2x.getBlockX() >> 4;
               int var4x = var2x.getBlockZ() >> 4;
               if (var3x != this.lastChunkX || var4x != this.lastChunkZ) {
                  this.lastChunkX = var3x;
                  this.lastChunkZ = var4x;
                  this.traversedChunks++;
                  if (this.traversedChunks >= Math.max(15, Bukkit.getViewDistance())) {
                     this.playOutOfBoundsEffect(var2x);
                     this.stop();
                     return;
                  }
               }

               if (ConfigValue.fireball_fly_speed_constant) {
                  Version.getHandler().setFireballDirection(this.fireball, this.fireball.getDirection(), var5.getFlightSpeed());
                  if (Version.getInfo().isAtLeast(Version.R1_21)) {
                     ((VersionHandler21)Version.getHandler()).setFireballAcceleration(this.fireball, 0.0);
                  }
               }
            }
         }
      }, 1L, 1L);
      if (var5.getFlightSpeed() != 1.0 || var5.isFlyingStraight()) {
         Vector var6 = var5.getDirection().clone();
         if (!var5.isFlyingStraight()) {
            this.applySpread(var6);
         }

         Version.getHandler().setFireballDirection(this.fireball, var6, var5.getFlightSpeed());
         if (var5.getAutoIgnitionTicks() != null) {
            Bukkit.getScheduler().runTaskLater(MBedwars.instance, this::triggerAutoIgnition, var5.getAutoIgnitionTicks().intValue());
         }
      }
   }

   @Override
   public void handleStop() {
      this.tickTask.cancel();
      this.fireball.remove();
   }

   private void applySpread(Vector var1) {
      var1.setX(var1.getX() + ThreadLocalRandom.current().nextGaussian() * 0.04);
      var1.setY(var1.getY() + ThreadLocalRandom.current().nextGaussian() * 0.04);
      var1.setZ(var1.getZ() + ThreadLocalRandom.current().nextGaussian() * 0.04);
   }

   private void playOutOfBoundsEffect(Location var1) {
      VarParticle.PARTICLE_EXPLOSION_HUGE.play(var1);
      Sounds.FIREBALL_OUT_OF_BOUNDS.play(var1);
   }

   private boolean isWithinArenaMargin(Location var1) {
      Vector var2 = this.fireball.getDirection();
      XYZ var3 = this.arena.getMinCorner();
      XYZ var4 = this.arena.getMaxCorner();
      double var5 = Math.max(0.0, Math.max(var3.getX() - var1.getX(), var1.getX() - var4.getX()));
      double var7 = Math.max(0.0, Math.max(var3.getY() - var1.getY(), var1.getY() - var4.getY()));
      double var9 = Math.max(0.0, Math.max(var3.getZ() - var1.getZ(), var1.getZ() - var4.getZ()));
      if (var5 != 0.0 && Math.signum(var2.getX()) < 0.0 ? !(var1.getX() < var3.getX()) : !(var1.getX() > var4.getX())) {
         if (var7 != 0.0 && Math.signum(var2.getY()) < 0.0 ? !(var1.getY() < var3.getY()) : !(var1.getY() > var4.getY())) {
            if (var9 != 0.0 && Math.signum(var2.getZ()) < 0.0 ? !(var1.getZ() < var3.getZ()) : !(var1.getZ() > var4.getZ())) {
               double var11 = Math.sqrt(var5 * var5 + var7 * var7 + var9 * var9);
               return var11 <= 100.0;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean canAutoIgnite(Player var1) {
      if (!ConfigValue.fireball_air_jump) {
         return false;
      }

      byte var2 = 5;
      Location var3 = var1.getLocation();
      if (var3.getPitch() < 45.0F) {
         return false;
      }

      int var4 = var3.getWorld().getHighestBlockYAt(var3);
      if (var3.getY() - var4 > 5.0) {
         return true;
      }

      for (int var5 = 0; var5 <= 5; var5++) {
         var3.getWorld().getBlockAt(var3.getBlockX(), var3.getBlockY() - var5, var3.getBlockZ());
         Block var6 = var3.getWorld().getBlockAt(var3.getBlockX(), var3.getBlockY() - var5, var3.getBlockZ());
         if (!BlockUtil.isTransparent(var6)) {
            return false;
         }
      }

      return true;
   }

   private void triggerAutoIgnition() {
      if (this.fireball.isValid()) {
         Location var1 = this.fireball.getLocation();
         Block var2 = var1.getWorld().getBlockAt(var1);
         PersistentBlockData var3 = PersistentBlockData.fromBlock(var2);
         var2.setType(Material.BARRIER, false);
         Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> var3.place(var2, false), 2L);
      }
   }
}
