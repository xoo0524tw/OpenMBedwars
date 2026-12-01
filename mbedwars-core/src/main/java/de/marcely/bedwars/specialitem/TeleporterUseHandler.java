package de.marcely.bedwars.specialitem;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.game.specialitem.SpecialItem;
import de.marcely.bedwars.api.player.DefaultPlayerAchievement;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.VarParticle;
import java.awt.Color;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.ColorUtil;

public final class TeleporterUseHandler extends DefaultSpecialItemUseSession implements Listener {
   private Player player;
   private SpecialItem specialItem;
   private Arena arena;
   private int inventorySlot;
   private ItemStack initialItem;
   private BukkitTask countdownTask;
   private Instant endTime;
   private float previousExp;
   private int previousLevel;
   private TeleporterUseHandler.SpiralParticleEffect spiralEffect;
   private Instant lastSoundTime;
   private boolean cancelledByItemChange;

   public TeleporterUseHandler(PlayerUseSpecialItemEvent var1) {
      super(var1);
   }

   @Override
   public void handleUse(PlayerUseSpecialItemEvent var1) {
      Player var2 = var1.getPlayer();
      Arena var3 = (Arena)var1.getArena().getNative();
      ItemStack var4 = var1.getItem();
      Instant var5 = Instant.now();
      Instant var6 = (Instant)Service.weakMetadataStore.get(var2, Key.SPECIALITEM_TELEPORTER_COUNTDOWN_START_TIME);
      if (var6 != null && Duration.between(var6, var5).getSeconds() < ConfigValue.teleporter_countdown) {
         this.stop();
      } else {
         Service.playerAchievementsStorage.getOrLoadSync(var2, var0 -> var0.earn(DefaultPlayerAchievement.USE_TELEPORTER));
         Sounds.EXTRAITEM_TELEPORTER_USE.play(var2);
         if (!ConfigValue.teleporter_countdown_enabled) {
            this.takeItem();
            this.teleportToSpawn(var2, var3);
            this.stop();
         } else {
            Bukkit.getPluginManager().registerEvents(this, MBedwars.instance);
            Service.weakMetadataStore.set(var2, Key.SPECIALITEM_TELEPORTER_COUNTDOWN_START_TIME, var5);
            Message.of(Messages.Teleporter).send(var2);
            this.player = var1.getPlayer();
            this.specialItem = var1.getSpecialItem();
            this.arena = var3;
            this.endTime = Instant.now().plus(ConfigValue.teleporter_countdown, ChronoUnit.SECONDS);
            this.previousExp = var2.getExp();
            this.previousLevel = var2.getLevel();
            this.inventorySlot = var1.getInventorySlot();
            this.spiralEffect = new TeleporterUseHandler.SpiralParticleEffect();
            if (var1.getSpecialItem().getItemStack().getType() == XMaterial.GUNPOWDER.get()) {
               var4.setType(XMaterial.GLOWSTONE_DUST.get());
            }

            this.initialItem = var4.clone();
            this.countdownTask = Bukkit.getScheduler().runTaskTimer(MBedwars.instance, this::tick, 0L, 1L);
         }
      }
   }

   @Override
   public void handleStop() {
      if (this.countdownTask != null) {
         HandlerList.unregisterAll(this);
         Service.weakMetadataStore.remove(this.player, Key.SPECIALITEM_TELEPORTER_COUNTDOWN_START_TIME);
         this.countdownTask.cancel();
         this.spiralEffect.playFadeOutParticles(this);
         this.player.setExp(this.previousExp);
         this.player.setLevel(this.previousLevel);
         if (!this.cancelledByItemChange) {
            ItemStack var1 = this.player.getInventory().getItem(this.inventorySlot);
            if (var1 != null) {
               var1.setType(this.getEvent().getSpecialItem().getItemStack().getType());
            }
         }
      }
   }

   private void tick() {
      if (this.arena.getStatus() == ArenaStatus.RUNNING && this.arena.getPlayersHandler().contains(this.player) && !Service.spectatorsContainer.isSpectating(this.player)) {
         ItemStack var1 = this.player.getInventory().getItem(this.inventorySlot);
         if (var1 != null && var1.isSimilar(this.initialItem)) {
            Instant var5 = Instant.now();
            double var2 = Duration.between(var5, this.endTime).toMillis() / 1000.0;
            float var4 = (float)(var2 / ConfigValue.teleporter_countdown);
            if (var4 >= 0.0F && var4 <= 1.0F) {
               this.player.setExp((float)(var2 / ConfigValue.teleporter_countdown));
               this.player.setLevel((int)var2 + 1);
               Service.asyncSpontaneousProcessor.execute(() -> {
                  this.spiralEffect.tickSpiral(this);
                  short var3 = 600;
                  byte var4x = 20;
                  byte var5x = 40;
                  int var6 = Math.max(40, (int)(580.0F * var4) + 20);
                  Duration var7 = Duration.ofMillis(var6);
                  if (this.lastSoundTime == null || var5.isAfter(this.lastSoundTime.plus(var7))) {
                     this.lastSoundTime = var5;
                     Sounds.TELEPORTER_COUNTING.play(this.player.getLocation());
                  }
               });
            }

            if (var2 <= 0.0) {
               this.completeTeleport();
            }
         } else {
            Message.of(Messages.Teleporter_Failed).send(this.player);
            this.cancelledByItemChange = true;
            this.stop();
         }
      } else {
         this.stop();
      }
   }

   private void completeTeleport() {
      try {
         PlayerInventory var1 = this.player.getInventory();
         ItemStack var2 = this.player.getInventory().getItem(this.inventorySlot);
         var2.setAmount(var2.getAmount() - 1);
         if (var2.getAmount() <= 0) {
            var1.setItem(this.inventorySlot, new ItemStack(Material.AIR));
         } else {
            var2.setType(this.specialItem.getItemStack().getType());
            this.player.getInventory().setItem(this.inventorySlot, var2);
         }

         if (this.arena != null) {
            this.teleportToSpawn(this.player, this.arena);
         }
      } finally {
         this.stop();
      }
   }

   private void teleportToSpawn(Player var1, Arena var2) {
      Location var3 = var2.getTeamsHandler().getSpawnLocation(var2.getPlayersHandler().getTeam(var1)).toLocation(var2.getGameWorld());
      Location var4 = BukkitUtil.findSafeLocation(var3);
      var2.teleport(var1, var4);
   }

   @EventHandler
   protected void onInventoryClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() == this.player
         && (var1.getSlot() == this.inventorySlot || var1.getAction() == InventoryAction.HOTBAR_SWAP && var1.getHotbarButton() == this.inventorySlot)) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   protected void onPlayerDropItem(PlayerDropItemEvent var1) {
      if (var1.getPlayer() == this.player && var1.getPlayer().getInventory().getHeldItemSlot() == this.inventorySlot) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   protected void onPlayerMove(PlayerMoveEvent var1) {
      if (var1.getPlayer() == this.player && var1.getFrom().distanceSquared(var1.getTo()) >= 0.04000000000000001) {
         Message.of(Messages.Teleporter_Failed).send(this.player);
         this.stop();
      }
   }

   public static final class SpiralParticleEffect {
      public final float MAX_HEIGHT = 1.75F;
      public final float heightStep = 1.75F / (ConfigValue.teleporter_countdown * 20.0F);
      public int angleDegrees = 0;
      public float currentHeight = 0.0F;

      private SpiralParticleEffect() {
      }

      public void tickSpiral(TeleporterUseHandler var1) {
         if (this.currentHeight < 1.75F) {
            if (this.angleDegrees < 360) {
               this.angleDegrees += 5;
               this.spawnSpiralParticles(this.currentHeight, this.angleDegrees, var1.player.getLocation().add(0.0, this.currentHeight, 0.0).clone(), 1.75F);
            } else {
               this.angleDegrees = 0;
            }

            this.currentHeight = this.currentHeight + this.heightStep;
         }
      }

      private void spawnSpiralParticles(float var1, float var2, Location var3, float var4) {
         float var5 = var1 / var4;
         double var6 = Math.toRadians(var2);
         double var8 = Math.toRadians(var2 + 120.0F);
         double var10 = Math.toRadians(var2 + 240.0F);
         var3.add(Math.cos(var6) * 1.0, 0.0, Math.sin(var6) * 2.0);
         this.spawnColoredParticle(var3, var5);
         var3.subtract(Math.cos(var6) * 1.0, 0.0, Math.sin(var6) * 1.0);
         var3.add(Math.cos(var8) * 1.0, 0.0, Math.sin(var8) * 1.0);
         this.spawnColoredParticle(var3, var5);
         var3.subtract(Math.cos(var8) * 1.0, 0.0, Math.sin(var8) * 1.0);
         var3.add(Math.cos(var10) * 1.0, 0.0, Math.sin(var10) * 1.0);
         this.spawnColoredParticle(var3, var5);
         var3.subtract(Math.cos(var10) * 1.0, 0.0, Math.sin(var10) * 1.0);
      }

      private void spawnColoredParticle(Location var1, float var2) {
         VarParticle.newDyedParticle(ColorUtil.toBukkitColor(Color.getHSBColor(var2, 1.0F, 1.0F))).play(var1);
      }

      public void playFadeOutParticles(final TeleporterUseHandler var1) {
         (new BukkitRunnable() {
            public final Location origin = var1.player.getLocation().clone();
            public final float startHeight = SpiralParticleEffect.this.currentHeight;
            public float fadeOffset = 0.0F;

            public void run() {
               float var1x = this.startHeight - this.fadeOffset;

               while ((var1x -= 0.3F) > 0.0F) {
                  SpiralParticleEffect.this.spawnSpiralParticles(var1x, SpiralParticleEffect.this.angleDegrees, this.origin.clone().add(0.0, var1x, 0.0), this.startHeight);
               }

               this.fadeOffset += 0.05F;
               if (this.fadeOffset >= this.startHeight) {
                  this.cancel();
               }
            }
         }).runTaskTimer(MBedwars.instance, 1L, 1L);
      }
   }
}
