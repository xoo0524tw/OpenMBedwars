package de.marcely.bedwars.event.entity;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Marker;
import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.PlayerDamageInfo;
import de.marcely.bedwars.api.event.player.PlayerCustomKnockbackEvent;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.tools.Either;
import java.time.Duration;
import java.time.Instant;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Explosive;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.stats.PlayerRecord;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.network.http.SimplePlayerDTO;
import de.marcely.bedwars.shop.upgrade.handler.MagnetShoesHandler;

public final class EntityDamageByEntity implements Listener {
   @EventHandler
   public void onEntityDamageByEntity(EntityDamageByEntityEvent var1) {
      if (!var1.isCancelled() || !ConfigValue.respect_event_cancellations) {
         Entity var2 = var1.getEntity();
         Entity var3 = var1.getDamager();
         Either var4 = BukkitUtil.resolvePlayerOwner(var3);
         Player var5 = var4 != null ? (Player)var4.left() : null;
         boolean var6 = var3 instanceof Explosive;
         if (var5 != null && Service.spectatorsContainer.isSpectating(var5)) {
            var1.setCancelled(true);
         } else if (var4 != null) {
            SimplePlayerDTO var7 = SimplePlayerDTO.fromEither(var4);
            if (var7 != null) {
               boolean var8 = this.shouldCancelNonPlayerDamage(var7, var2, var6);
               if (var8) {
                  var1.setCancelled(true);
               } else if (var2.getType() == EntityType.PLAYER) {
                  Player var10 = (Player)var2;
                  boolean var9 = this.handlePlayerDamage(var7, var10, var6, var1);
                  if (var9) {
                     var1.setCancelled(true);
                  } else {
                     if (var6) {
                        this.applyExplosiveKnockback(var7, var10, var1);
                     }
                  }
               }
            }
         }
      }
   }

   private boolean shouldCancelNonPlayerDamage(SimplePlayerDTO var1, Entity var2, boolean var3) {
      Arena var4 = var1.getArena();
      if (var4.getStatus().isLobby()) {
         return true;
      } else if (var3 && !ConfigValue.explosion_destroys_items && var2.getType() == EntityType.DROPPED_ITEM) {
         return true;
      } else {
         return var2.getType() == EntityType.VILLAGER ? true : !ConfigValue.hanging_interactable && var2 instanceof Hanging;
      }
   }

   private boolean handlePlayerDamage(SimplePlayerDTO var1, Player var2, boolean var3, EntityDamageByEntityEvent var4) {
      Arena var5 = var1.getArena();
      Entity var6 = var4.getDamager();
      PlayerRecord var7 = var5.getPlayersHandler().getRecord(var2);
      if (var7 == null || var5.getStatus() != ArenaStatus.RUNNING) {
         var4.setCancelled(true);
         return true;
      }

      if (var1.getTeam() == var7.getTeam()) {
         return !var3;
      }

      if (var6.getType() == EntityType.ARROW && var1.isOnline()) {
         double var8 = var4.getFinalDamage();
         double var10 = Math.max(Math.round((var2.getHealth() - var8) * 10.0) / 10.0, 0.0);
         Message.of(Messages.Arrow_Damage)
            .withPlaceholder("target", BukkitUtil.getPlayerDisplayName(var2))
            .withPlaceholder("targetcolor", var7.getTeam().getBungeeChatColor())
            .withPlaceholder("health", var10)
            .send(var1.asBukkit());
      }

      if (ConfigValue.respawn_protection > 0) {
         Service.weakMetadataStore.remove(var2, Key.LAST_RESPAWN_TIME);
         Instant var12 = (Instant)Service.weakMetadataStore.get(var2, Key.LAST_RESPAWN_TIME);
         if (var12 != null && Duration.between(var12, Instant.now()).getSeconds() < ConfigValue.respawn_protection) {
            return true;
         }
      }

      if (Version.getInfo().getMajorVersion() >= 12 && var4.getDamage() == 0.0) {
         var4.setDamage(0.1);
      }

      if (var1.isOnline()) {
         Service.weakMetadataStore.set(var2, Key.LAST_DAMAGE, new PlayerDamageInfo(var1.asBukkit(), var4, Instant.now()));
      }

      if (var2.getHealth() - var4.getFinalDamage() > 0.0 && MagnetShoesHandler.isWearingMagnetShoes(var2)) {
         Service.playerAchievementsStorage.getOrLoadSync(var2, var0 -> var0.earn(DefaultPlayerAchievement.USE_MAGNET_SHOES));
         Vector var13 = var2.getVelocity();
         Bukkit.getScheduler().runTask(MBedwars.instance, () -> {
            if (!var4.isCancelled()) {
               var2.setVelocity(var13);
            }
         });
      }

      return false;
   }

   private void applyExplosiveKnockback(SimplePlayerDTO var1, Player var2, EntityDamageByEntityEvent var3) {
      Arena var4 = var1.getArena();
      Entity var5 = var3.getDamager();
      boolean var6 = var5 instanceof Fireball;
      boolean var7 = var6 && var2 == var1.asBukkit();
      boolean var8 = !var6 && Service.weakMetadataStore.hasMarker(var5, Marker.SPECIALITEM_TNTSHEEP);
      boolean var15 = false;
      float var9;
      float var10;
      float var11;
      float var12;
      float var13;
      float var14;
      if (var6) {
         var9 = var7 ? ConfigValue.fireball_multiplier_damage : ConfigValue.fireball_multiplier_damage_enemies;
         if (!var7 && !(ConfigValue.fireball_multiplier_knockback_enemy <= 0.0F)) {
            var10 = 0.0F;
            var14 = 10.0F;
            var13 = 10.0F;
            var12 = ConfigValue.fireball_multiplier_knockback_enemy;
            var11 = ConfigValue.fireball_multiplier_knockback_enemy;
         } else {
            var10 = ConfigValue.fireball_add_knockback_y;
            var11 = ConfigValue.fireball_multiplier_knockback_y;
            var12 = ConfigValue.fireball_multiplier_knockback_xz;
            var13 = ConfigValue.fireball_max_knockback_y;
            var14 = ConfigValue.fireball_max_knokback_xz;
         }
      } else {
         var9 = var8 ? ConfigValue.tntsheep_damage_multiplier : ConfigValue.explosive_multiplier_damage;
         var10 = ConfigValue.explosive_add_knockback_y;
         var11 = ConfigValue.explosive_multiplier_knockback_y;
         var12 = ConfigValue.explosive_multiplier_knockback_xz;
         var13 = ConfigValue.explosive_max_knockback_y;
         var14 = ConfigValue.explosive_max_knockback_xz;
      }

      if (BukkitUtil.hasRegisteredListeners(PlayerCustomKnockbackEvent.getHandlerList())) {
         PlayerCustomKnockbackEvent var16 = new PlayerCustomKnockbackEvent(var2, var3, var4.getApiArena(), var5, var7, var9, var10, var11, var12, var13, var14);
         Bukkit.getPluginManager().callEvent(var16);
         var9 = var16.getDamageMultiplier();
         var10 = var16.getAddKnockbackY();
         var11 = var16.getMultiplierKnockbackY();
         var12 = var16.getMultiplierKnockbackXZ();
         var13 = var16.getMaxVelocityY();
         var14 = var16.getMaxVelocityXZ();
      }

      if (var9 != 1.0F) {
         if (var9 == 0.0F) {
            var3.setCancelled(true);
            var15 = true;
         } else {
            var3.setDamage(var9 * var3.getDamage());
         }
      }

      boolean var25 = var10 != 0.0F || var11 != 1.0F || var12 != 1.0F;
      if (var25) {
         Location var17 = var2.getLocation().add(0.0, 0.8, 0.0);
         Location var18 = var5.getLocation();
         float var19 = Math.max(var10 - 0.8F, 0.0F);
         float var20 = var11 * 1.77F;
         float var21 = var12 * 1.77F;
         float var22 = var13;
         float var23 = var14;
         boolean var24 = var15;
         Bukkit.getScheduler().runTask(MBedwars.instance, () -> {
            if (var24 || !var3.isCancelled()) {
               Vector var10x = var17.add(0.0, 0.5, 0.0).toVector().subtract(var18.toVector());
               var10x.normalize();
               var10x.setX(var10x.getX() * var21);
               var10x.setY(var19 + var10x.getY() * var20);
               var10x.setZ(var10x.getZ() * var21);
               var10x.setX(Math.min(var23, var10x.getX()));
               var10x.setY(Math.min(var22, var10x.getY()));
               var10x.setZ(Math.min(var23, var10x.getZ()));
               BukkitUtil.setClampedVelocity(var2, var10x);
            }
         });
      }
   }
}
