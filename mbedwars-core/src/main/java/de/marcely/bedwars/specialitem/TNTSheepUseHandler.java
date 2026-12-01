package de.marcely.bedwars.specialitem;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Marker;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.entity.EntityDeath;
import de.marcely.bedwars.util.Util;

public final class TNTSheepUseHandler extends DefaultSpecialItemUseSession {
   private Arena arena;
   private Team team;
   private Sheep sheep;
   private BukkitTask tickTask;

   public TNTSheepUseHandler(PlayerUseSpecialItemEvent var1) {
      super(var1);
   }

   @Override
   public boolean isStoppedWithPlayerQuit() {
      return false;
   }

   @Override
   public void handleUse(PlayerUseSpecialItemEvent var1) {
      Player var2 = var1.getPlayer();
      Block var3 = var1.getClickedBlock();
      BlockFace var4 = var1.getClickedBlockFace();
      if (var3 == null) {
         this.stop();
      } else {
         this.arena = (Arena)var1.getArena().getNative();
         this.team = this.arena.getPlayersHandler().getTeam(var2);
         Service.playerAchievementsStorage.getOrLoadSync(var2, var0 -> var0.earn(DefaultPlayerAchievement.USE_TNT_SHEEP));
         this.takeItem();
         Location var5 = var3.getLocation();
         Location var6 = new Location(var5.getWorld(), var5.getX() + var4.getModX(), var5.getY() + var4.getModY(), var5.getZ() + var4.getModZ());
         this.spawnTntSheep(var6, var2);
      }
   }

   @Override
   public void handleStop() {
      if (this.sheep != null) {
         this.sheep.remove();
         this.tickTask.cancel();
      }
   }

   private void spawnTntSheep(Location var1, Player var2) {
      Sheep var3 = this.sheep = (Sheep)var1.getWorld().spawnEntity(var1, EntityType.SHEEP);
      var3.setMaxHealth(5.0);
      var3.setHealth(5.0);
      var3.setColor(this.team.getDyeColor());
      Version.getHandler().setMovementSpeed(var3, ConfigValue.tntsheep_speed);
      Version.getHandler().setFollowRange(var3, 50.0);
      EntityDeath.markRemoveDeathDrops(var3);
      Util.setCompanionOwner(var3, var2);
      TNTPrimed var4 = (TNTPrimed)var1.getWorld().spawnEntity(var1, BukkitUtil.TNT_ENTITY_TYPE);
      Service.weakMetadataStore.addMarker(var4, Marker.SPECIALITEM_TNTSHEEP);
      var4.setFuseTicks((int)(ConfigValue.tntsheep_fuse_time * 20.0F));
      var4.setYield(5.0F);
      Util.setCompanionOwner(var4, var2);
      this.sheep.setPassenger(var4);
      Sounds.EXTRAITEM_TNTSHEEP_FUSE.play(var1);
      this.tickTask = (new BukkitRunnable() {
         public void run() {
            TNTSheepUseHandler.this.tick();
         }
      }).runTaskTimer(MBedwars.instance, 0L, 10L);
   }

   private void tick() {
      if (!this.sheep.isValid()) {
         this.stop();
      } else {
         Location var1 = this.sheep.getLocation();
         Player var2 = this.arena.findNearestEnemy(var1, this.team);
         if (var2 != null) {
            Version.getHandler().navigateTo(this.sheep, var2.getLocation());
         }
      }
   }
}
