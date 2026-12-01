package de.marcely.bedwars.specialitem;

import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.game.shop.ShopOpenCause;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import de.marcely.bedwars.tools.VarParticle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import org.apache.commons.lang.mutable.MutableBoolean;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPoseChangeEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.world.ImplWorldStorage;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.Hologram;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.shop.Shop;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;

public final class MiniShopUseHandler extends DefaultSpecialItemUseSession implements Listener {
   private Arena arena;
   private Player player;
   private BukkitTask tickTask;
   private LivingEntity entity;
   private HologramEntity hologram;
   private int tickCount = 0;
   private int remainingSeconds = ConfigValue.minishop_existence_time;
   private final Map<Player, MutableBoolean> openViewers = new HashMap<>();
   private final MiniShopUseHandler.ParticleAnimator particleAnimator = new MiniShopUseHandler.ParticleAnimator();
   private Collection<Listener> extraListeners;

   public MiniShopUseHandler(PlayerUseSpecialItemEvent var1) {
      super(var1);
   }

   @Override
   public void handleUse(PlayerUseSpecialItemEvent var1) {
      Player var2 = this.player = var1.getPlayer();
      Block var3 = var1.getClickedBlock();
      BlockFace var4 = var1.getClickedBlockFace();
      if (var3 == null) {
         this.stop();
      } else {
         this.arena = (Arena)var1.getArena().getNative();
         Service.playerAchievementsStorage.getOrLoadSync(var2, var0 -> var0.earn(DefaultPlayerAchievement.USE_MINISHOP));
         Sounds.EXTRAITEM_MINISHOP_USE.play(var2);
         Location var5 = var3.getLocation();
         Location var6 = new Location(var5.getWorld(), var5.getX() + var4.getModX() + 0.5, var5.getY() + var4.getModY(), var5.getZ() + var4.getModZ() + 0.5);
         this.takeItem();
         this.spawnMiniShop(var6, var2);
         Bukkit.getPluginManager().registerEvents(this, MBedwars.instance);
         this.extraListeners = new ArrayList<>(2);
         if (Version.getInfo().getMajorVersion() >= 11) {
            this.extraListeners.add(new MiniShopUseHandler.EntityBreedListener());
         }

         if (Version.getInfo().getMajorVersion() >= 15 && this.entity.getType() == EntityType.VILLAGER) {
            this.extraListeners.add(new MiniShopUseHandler.VillagerPoseListener());
         }

         for (Listener var8 : this.extraListeners) {
            Bukkit.getPluginManager().registerEvents(var8, MBedwars.instance);
         }
      }
   }

   @Override
   public void handleStop() {
      HandlerList.unregisterAll(this);
      if (this.extraListeners != null) {
         for (Listener var2 : this.extraListeners) {
            HandlerList.unregisterAll(var2);
         }
      }

      if (this.entity != null) {
         Service.asyncSpontaneousProcessor.execute(() -> {
            this.playDespawnParticles(this.entity.getLocation());
            Sounds.ENTITY_VILLAGER_DEATH.play(this.entity.getLocation());
         });
         this.entity.remove();
         this.hologram.remove();
         this.tickTask.cancel();

         for (Entry var4 : this.openViewers.entrySet()) {
            if (((MutableBoolean)var4.getValue()).booleanValue()) {
               ((Player)var4.getKey()).closeInventory();
            }
         }

         this.openViewers.clear();
      }
   }

   private void spawnMiniShop(Location var1, Player var2) {
      this.entity = (LivingEntity)var1.getWorld().spawnEntity(var1, EntityType.VILLAGER);
      Service.weakMetadataStore.set(this.entity, de.marcely.bedwars.util.collection.WeakMetadataStore.Key.SPECIALITEM_MINISHOP, (Consumer<Player>)this::open);
      Util.setCompanionOwner(this.entity, var2);
      this.entity.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, BukkitUtil.INFINITE_POTION_DURATION, 1));
      Version.getHandler().setMovementSpeed(this.entity, ConfigValue.minishop_speed);
      Version.getHandler().setEntitySilent(this.entity, true);
      this.hologram = ImplWorldStorage.getOrLoad(var1.getWorld()).spawnHologram(HologramSkinType.HOLOGRAM, var1);
      ((Hologram)this.hologram.getSkin())
         .setPlayerSpecificLinesSupplier(
            (var1x, var2x) -> var2x.accept(
               Arrays.asList(StringUtil.splitNewlines(Message.of(Messages.MiniShop_Title).withPlaceholder("title", ConfigValue.dealer_title).withPlaceholder("time", "" + this.remainingSeconds).done(this.player)))
            )
         );
      this.tickTask = (new BukkitRunnable() {
         public void run() {
            MiniShopUseHandler.this.tick();
            MiniShopUseHandler.this.tickCount++;
         }
      }).runTaskTimer(MBedwars.instance, 1L, 1L);
   }

   private void open(Player var1) {
      this.openViewers.put(var1, new MutableBoolean(false));
      Shop.open(var1, this.arena, ShopOpenCause.MINI_SHOP);
   }

   private void tick() {
      if (this.entity.isValid() && this.player.isOnline()) {
         this.hologram.teleport(this.entity.getLocation().add(0.0, 1.7, 0.0));
         if (this.player != null) {
            Location var1 = this.entity.getLocation();
            Location var2 = this.player.getLocation();
            if (var1.distanceSquared(var2) >= 9.0) {
               if (this.tickCount % 15 == 0) {
                  Version.getHandler().navigateTo(this.entity, this.player.getLocation());
               }
            } else {
               Version.getHandler().navigateTo(this.entity, (Location)null);
            }
         }

         if (this.tickCount % 20 == 0) {
            this.remainingSeconds--;
            if (this.remainingSeconds >= 0) {
               ((Hologram)this.hologram.getSkin()).updatePlayerSpecificLines();
            } else {
               this.stop();
            }
         }

         Service.asyncSpontaneousProcessor.execute(() -> this.particleAnimator.tickParticles(this.entity.getLocation()));
         Iterator var5 = this.openViewers.entrySet().iterator();

         while (var5.hasNext()) {
            Entry var6 = (Entry)var5.next();
            boolean var3 = BukkitUtil.hasOpenCustomInventory((Player)var6.getKey());
            boolean var4 = ((MutableBoolean)var6.getValue()).booleanValue();
            if (var3 && !var4) {
               ((MutableBoolean)var6.getValue()).setValue(true);
            } else if (!var3 && var4) {
               var5.remove();
            }
         }
      } else {
         this.stop();
      }
   }

   @EventHandler(priority = EventPriority.HIGH)
   public void onEntityDamage(EntityDamageEvent var1) {
      Entity var2 = var1.getEntity();
      if (var2 == this.entity) {
         var1.setCancelled(false);
      }
   }

   private void playDespawnParticles(Location var1) {
      for (int var2 = 0; var2 < 6; var2++) {
         VarParticle.PARTICLE_SMOKE
            .play(
               var1.clone()
                  .add(ThreadLocalRandom.current().nextDouble(0.6), ThreadLocalRandom.current().nextDouble(1.6), ThreadLocalRandom.current().nextDouble(0.6))
            );
      }

      VarParticle.PARTICLE_CLOUD.play(var1.clone().add(0.4, 1.4, 0.4));
      VarParticle.PARTICLE_CLOUD.play(var1.clone().add(0.4, 0.6, 0.4));
      VarParticle.PARTICLE_CLOUD.play(var1.clone().add(0.4, 0.1, 0.4));
   }

   public final class EntityBreedListener implements Listener {
      private EntityBreedListener() {
      }

      @EventHandler(ignoreCancelled = true)
      public void onEntityBreed(EntityBreedEvent var1) {
         if (var1.getMother() == MiniShopUseHandler.this.entity) {
            var1.getEntity().remove();
         }
      }
   }

   public final class VillagerPoseListener implements Listener {
      private VillagerPoseListener() {
      }

      @EventHandler(ignoreCancelled = true)
      public void onEntityPoseChange(EntityPoseChangeEvent var1) {
         if (var1.getEntity() == MiniShopUseHandler.this.entity) {
            Pose var2 = var1.getPose();
            if (var2 == Pose.SLEEPING) {
               Bukkit.getScheduler().runTask(MBedwars.instance, () -> {
                  try {
                     ReflectionUtil.getDeclaredMethod(Villager.class, "wakeup", new Class[0]).invoke(var1.getEntity());
                  } catch (IllegalStateException var2x) {
                  } catch (Exception var3) {
                     var3.printStackTrace();
                  }
               });
            }
         }
      }
   }

   public static final class ParticleAnimator {
      public float negOffsetX = 1.0F;
      public float negOffsetY = 1.0F;
      public float negOffsetZ = 1.0F;
      public float posOffsetX = 0.0F;
      public float posOffsetY = 0.0F;
      public float posOffsetZ = 0.0F;

      private ParticleAnimator() {
      }

      public void tickParticles(Location var1) {
         this.negOffsetX = (float)(this.negOffsetX - 0.025);
         if (this.negOffsetX <= -1.0F) {
            this.negOffsetX = 1.0F;
         }

         this.negOffsetY = (float)(this.negOffsetY - 0.035);
         if (this.negOffsetY <= -1.0F) {
            this.negOffsetY = 1.0F;
         }

         this.negOffsetZ = (float)(this.negOffsetZ - 0.0125);
         if (this.negOffsetZ <= -1.0F) {
            this.negOffsetZ = 1.0F;
         }

         this.spawnParticle(
            var1.clone().add(Math.cos(-this.negOffsetX) * 2.0 - 1.5, Math.cos(this.negOffsetY) * 4.0 - 2.0, Math.cos(-this.negOffsetZ) * 2.0 - 1.5),
            Math.abs(this.negOffsetX + this.negOffsetY + this.negOffsetZ) / 3.0F
         );
         this.posOffsetX = (float)(this.posOffsetX + 0.025);
         if (this.posOffsetX >= 1.0F) {
            this.posOffsetX = -1.0F;
         }

         this.posOffsetY = (float)(this.posOffsetY + 0.035);
         if (this.posOffsetY >= 1.0F) {
            this.posOffsetY = -1.0F;
         }

         this.posOffsetZ = (float)(this.posOffsetZ + 0.0125);
         if (this.posOffsetZ >= 1.0F) {
            this.posOffsetZ = -1.0F;
         }

         this.spawnParticle(
            var1.clone().add(Math.cos(-this.posOffsetX) * 2.0 - 1.5, Math.cos(this.posOffsetY) * 4.0 - 2.0, Math.cos(-this.posOffsetZ) * 2.0 - 1.5),
            Math.abs(this.posOffsetX + this.posOffsetY + this.posOffsetZ) / 3.0F
         );
      }

      private void spawnParticle(Location var1, float var2) {
         VarParticle.newDyedParticle(Color.fromRGB((int)(var2 * 255.0F), (int)(var2 * 255.0F), (int)(var2 * 255.0F))).play(var1);
      }
   }
}
