package de.marcely.bedwars.specialitem;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.tools.Either;
import de.marcely.bedwars.tools.location.XYZYP;
import java.util.ArrayList;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Ocelot;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sittable;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityTargetEvent.TargetReason;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.event.entity.EntityDeath;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.network.http.SimplePlayerDTO;
import de.marcely.bedwars.util.Util;

public final class GuardDogUseHandler extends DefaultSpecialItemUseSession implements Listener {
   private Arena arena;
   private Team team;
   private Creature entity;
   private Listener breedListener;
   private int secondsLived = 0;
   private BukkitTask tickTask;

   public GuardDogUseHandler(PlayerUseSpecialItemEvent var1) {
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
         Service.playerAchievementsStorage.getOrLoadSync(var2, var0 -> var0.earn(DefaultPlayerAchievement.USE_GUARD_DOG));
         Location var5 = var3.getLocation();
         Location var6 = new Location(var5.getWorld(), var5.getX() + var4.getModX(), var5.getY() + var4.getModY(), var5.getZ() + var4.getModZ());
         this.takeItem();
         this.spawnGuardDog(var6, var2);
         Bukkit.getPluginManager().registerEvents(this, MBedwars.instance);
         if (Version.getInfo().getMajorVersion() >= 11) {
            Bukkit.getPluginManager().registerEvents(this.breedListener = new GuardDogUseHandler.EntityBreedListener(), MBedwars.instance);
         }
      }
   }

   @Override
   public void handleStop() {
      HandlerList.unregisterAll(this);
      if (this.breedListener != null) {
         HandlerList.unregisterAll(this.breedListener);
      }

      if (this.entity != null) {
         this.entity.remove();
      }

      if (this.tickTask != null) {
         this.tickTask.cancel();
      }
   }

   private void spawnGuardDog(Location var1, Player var2) {
      Entity var3 = var1.getWorld().spawnEntity(var1, ConfigValue.guarddog_type);
      EntityDeath.markRemoveDeathDrops(var3);
      Util.setCompanionOwner(var3, var2);
      if (var3 instanceof Creature) {
         Creature var4 = (Creature)var3;
         var4.setMaxHealth(ConfigValue.guarddog_health);
         var4.setHealth(ConfigValue.guarddog_health);
         var4.setRemoveWhenFarAway(false);
         this.entity = var4;
         if (BukkitUtil.isSittable(var3)) {
            Version.getHandler().disableSitting(var3);
         }

         if (var3 instanceof Tameable) {
            Tameable var5 = (Tameable)var3;
            var5.setTamed(true);
            var5.setOwner(new AnimalTamer() {
               public String getName() {
                  return "_I HAVE NO OWNER RIP 2k18_";
               }

               public UUID getUniqueId() {
                  return UUID.randomUUID();
               }
            });
         }

         if (var3 instanceof Ageable) {
            ((Ageable)var3).setAdult();
         }

         if (var3.getType() == EntityType.WOLF) {
            ((Wolf)var3).setCollarColor(this.team.getDyeColor());
         }

         if (Version.getInfo().getMajorVersion() >= 12) {
            if (var3 instanceof Sittable) {
               ((Sittable)var3).setSitting(false);
            }
         } else if (var3.getType() == EntityType.WOLF) {
            ((Wolf)var3).setSitting(false);
         } else if (var3.getType() == EntityType.OCELOT) {
            ((Ocelot)var3).setSitting(false);
         }

         this.tick();
         this.tickTask = Bukkit.getScheduler().runTaskTimer(MBedwars.instance, () -> {
            this.secondsLived++;
            this.tick();
         }, 20L, 20L);
      } else {
         Console.warnConfig("guarddog-type: " + ConfigValue.guarddog_type + " isn't a creature! Guarddogs don't spawn because of that.", "Main");
         this.stop();
      }
   }

   private void tick() {
      if (this.entity.isValid() && this.entity.getWorld() == this.arena.getGameWorld()) {
         if (ConfigValue.guarddog_alive_duration > 0 && this.secondsLived > ConfigValue.guarddog_alive_duration) {
            this.entity.remove();
            this.stop();
         } else {
            if (!ConfigValue.guarddog_display_name.trim().isEmpty()) {
               this.entity
                  .setCustomName(
                     Message.ofString(ConfigValue.guarddog_display_name)
                        .withPlaceholder("team", this.team.getDisplayName())
                        .withPlaceholder("team-color", this.team.getBungeeChatColor())
                        .withPlaceholder("seconds-lived", this.secondsLived)
                        .withPlaceholder("seconds-left", ConfigValue.guarddog_alive_duration > 0 ? ConfigValue.guarddog_alive_duration - this.secondsLived : "Infinite")
                        .done(true)
                  );
            }

            ArrayList<Player> var1 = new ArrayList<>(this.arena.getPlayersCount());

            for (PlayerRecord var3 : this.arena.getPlayersHandler().getRecords()) {
               Player var4 = var3.getPlayer();
               Team var5 = var3.getTeam();
               if (this.team != var5
                  && var4.getWorld() == this.entity.getWorld()
                  && var4.getLocation().distanceSquared(this.entity.getLocation()) <= 144.0
                  && !Service.spectatorsContainer.isSpectating(var4)) {
                  var1.add(var4);
               }
            }

            if (!var1.isEmpty()) {
               if (var1.size() >= 2) {
                  var1.sort(
                     (var1x, var2) -> Double.compare(
                        var1x.getLocation().distanceSquared(this.entity.getLocation()), var2.getLocation().distanceSquared(this.entity.getLocation())
                     )
                  );
               }

               this.entity.setTarget((LivingEntity)var1.get(0));
            } else {
               this.entity.setTarget(null);
               if (ConfigValue.guarddog_stay_at_base) {
                  Location var6 = ((XYZYP)this.arena.getTeamsHandler().getSpawnLocations().get(this.team)).toLocation(this.arena.getGameWorld());
                  if (var6 != null) {
                     if (this.entity.getLocation().distanceSquared(var6) >= 1024.0) {
                        this.entity.teleport(BukkitUtil.findSafeLocation(var6.clone().add(0.0, 1.0, 0.0)));
                        return;
                     }

                     if (this.entity.getLocation().distanceSquared(var6) >= 36.0) {
                        Version.getHandler().navigateTo(this.entity, var6);
                        return;
                     }
                  }
               }

               Version.getHandler().navigateTo(this.entity, (Location)null);
            }
         }
      } else {
         this.stop();
      }
   }

   @EventHandler(ignoreCancelled = true)
   public void onPlayerInteractEntity(PlayerInteractEntityEvent var1) {
      if (var1.getRightClicked() == this.entity) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onEntityDamageByEntity(EntityDamageByEntityEvent var1) {
      if (var1.getEntity() == this.entity) {
         if (ConfigValue.guarddog_prevent_team_damage) {
            Either var2 = BukkitUtil.resolvePlayerOwner(var1.getDamager());
            if (var2 == null) {
               var1.setCancelled(true);
               return;
            }

            SimplePlayerDTO var3 = SimplePlayerDTO.fromArena(this.arena, var2);
            if (var3 == null || var3.getTeam() == this.team) {
               var1.setCancelled(true);
               return;
            }
         }
      } else if (var1.getDamager() == this.entity) {
         var1.setDamage(var1.getDamage() * ConfigValue.guarddog_damage_multiplier);
      }
   }

   @EventHandler(ignoreCancelled = true)
   public void onEntityDamage(EntityDamageEvent var1) {
      if (var1.getEntity() == this.entity) {
         DamageCause var2 = var1.getCause();
         if (var2 == DamageCause.VOID || var2 == DamageCause.FALL) {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler(ignoreCancelled = true)
   public void onEntityTarget(EntityTargetEvent var1) {
      if (var1.getEntity() == this.entity) {
         if (var1.getTarget() instanceof Player) {
            Player var2 = (Player)var1.getTarget();
            Team var3 = this.arena.getPlayersHandler().getTeam(var2);
            if (var3 != null && var3 == this.team || Service.spectatorsContainer.isSpectating(var2)) {
               var1.setCancelled(true);
            }
         } else if (var1.getReason() != TargetReason.TARGET_ATTACKED_ENTITY) {
            var1.setCancelled(true);
         }
      }
   }

   public final class EntityBreedListener implements Listener {
      private EntityBreedListener() {
      }

      @EventHandler
      public void onEntityBreed(EntityBreedEvent var1) {
         if (!var1.isCancelled() && var1.getMother() == GuardDogUseHandler.this.entity) {
            var1.getEntity().remove();
         }
      }
   }
}
