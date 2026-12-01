package de.marcely.bedwars.api.impl.world;

import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.api.event.SpecialBlockAddEvent;
import de.marcely.bedwars.api.world.WorldStorage;
import de.marcely.bedwars.api.world.block.BlockType;
import de.marcely.bedwars.api.world.block.SpecialBlock;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.Validate;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.team.Damageable;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.packet.PacketHologram;
import de.marcely.bedwars.hologram.packet.PacketHologramFactory;
import de.marcely.bedwars.hologram.packet.PacketHologramListener;
import de.marcely.bedwars.hologram.packet.PacketHologramType;
import de.marcely.bedwars.storage.world.WorldStorageChunk;
import de.marcely.bedwars.storage.world.WorldStoragePersistanceFileHandler;
import de.marcely.bedwars.storage.world.WorldStoragePersistanceHandler;
import de.marcely.bedwars.storage.world.WorldStoragePersistanceNOPHandler;
import de.marcely.bedwars.util.CryptoUtil;

public final class ImplWorldStorage implements WorldStorage {
   private static final Object Hq = new Object();
   private World world;
   private final WorldStoragePersistanceHandler Hr;
   private final Map<BlockType, Collection<SpecialBlock>> Hs = new EnumMap<>(BlockType.class);
   private final AtomicInteger Ht = new AtomicInteger();
   private final AtomicInteger Hu = new AtomicInteger();
   private final Map<Long, WorldStorageChunk> Hv = new ConcurrentHashMap<>();
   private final Collection<PacketHologram> Hw = new CopyOnWriteArrayList<>();
   private volatile BukkitTask Hx;

   public ImplWorldStorage(World var1, @Nullable File var2, boolean var3) {
      this.world = var1;
      if (var3) {
         this.Hr = new WorldStoragePersistanceNOPHandler();
      } else {
         this.Hr = new WorldStoragePersistanceFileHandler(this, var2);
      }
   }

   public World asBukkit() {
      return this.world;
   }

   @Nullable
   @Override
   public SpecialBlock getBlock(int var1, int var2, int var3) {
      return this.getBlockImpl(var1, var2, var3);
   }

   @Nullable
   public ImplSpecialBlock getBlockImpl(int var1, int var2, int var3) {
      WorldStorageChunk var4 = this.getOrCreateChunk(var1 >> 4, var3 >> 4, false);
      return var4 != null ? var4.getBlock(var1, var2, var3) : null;
   }

   public Collection<SpecialBlock> getBlocks() {
      int var1 = this.getBlocksAmount();
      if (var1 == 0) {
         return Collections.emptyList();
      }

      ArrayList var2 = new ArrayList(var1);

      for (Collection var4 : this.Hs.values()) {
         var2.addAll(var4);
      }

      return var2;
   }

   public Collection<SpecialBlock> getBlocks(BlockType var1) {
      Collection var2 = this.Hs.get(var1);
      return var2 == null ? Collections.emptyList() : Collections.unmodifiableCollection(var2);
   }

   public int getBlocksAmount() {
      return this.Ht.get();
   }

   @Nullable
   @Override
   public SpecialBlock addBlock(BlockType var1, int var2, int var3, int var4) {
      return this.addBlockInternal(var1, var2, var3, var4);
   }

   @Nullable
   public ImplSpecialBlock addBlockInternal(BlockType var1, int var2, int var3, int var4) {
      return this.addBlockInternal(ImplSpecialBlock.createBlock(var1, this, var2, (short)var3, var4), true);
   }

   @Nullable
   public ImplSpecialBlock addBlockInternal(ImplSpecialBlock var1, boolean var2) {
      SpecialBlockAddEvent var3 = new SpecialBlockAddEvent(var1);
      if (var3.isCancelled()) {
         return null;
      }

      ImplSpecialBlock var4 = this.getOrCreateChunk(var1.getX() >> 4, var1.getZ() >> 4, true).addBlock(var1) ? var1 : null;
      if (var4 == null) {
         return null;
      }

      this.Hs.computeIfAbsent(var1.getType(), var0 -> new CopyOnWriteArrayList<>()).add(var1);
      this.Ht.incrementAndGet();
      if (var2) {
         this.scheduleSave();
      }

      return var4;
   }

   public boolean removeBlock(ImplSpecialBlock var1) {
      WorldStorageChunk var2 = this.getOrCreateChunk(var1.getX() >> 4, var1.getZ() >> 4, false);
      if (var2 == null) {
         return false;
      }

      boolean var3 = var2.removeBlock(var1);
      if (!var3) {
         return false;
      }

      if (var2.isEmpty()) {
         this.Hv.remove(CryptoUtil.packInts(var1.getX() >> 4, var1.getZ() >> 4));
      }

      this.Hs.computeIfPresent(var1.getType(), (var1x, var2x) -> {
         var2x.remove(var1);
         return var2x.isEmpty() ? null : var2x;
      });
      this.Ht.decrementAndGet();
      this.scheduleSave();
      return true;
   }

   public Collection<HologramEntity> getHolograms() {
      int var1 = this.getHologramsAmount();
      if (var1 == 0) {
         return Collections.emptyList();
      }

      if (!this.Hw.isEmpty()) {
         return Collections.unmodifiableCollection(this.Hw);
      }

      ArrayList var2 = new ArrayList(var1);

      for (WorldStorageChunk var4 : this.Hv.values()) {
         var2.addAll(var4.getHolograms());
      }

      return var2;
   }

   public int getHologramsAmount() {
      return this.Hu.get();
   }

   public HologramEntity[] getHolograms(HologramSkinType var1) {
      Validate.notNull(var1, "skin");
      return this.getHolograms().stream().filter(var1x -> var1x.getSkinType() == var1).toArray(HologramEntity[]::new);
   }

   public HologramEntity[] getHolograms(HologramControllerType var1) {
      Validate.notNull(var1, "controllerType");
      return this.getHolograms().stream().filter(var1x -> var1x.getControllerType() == var1).toArray(HologramEntity[]::new);
   }

   public Collection<HologramEntity> getNearbyHolograms(Location var1, double var2) {
      Validate.notNull(var1, "location");
      int var4 = (int)Math.ceil(var2 / 16.0);
      ArrayList<HologramEntity> var5 = null;

      for (int var6 = -var4; var6 <= var4; var6++) {
         for (int var7 = -var4; var7 <= var4; var7++) {
            WorldStorageChunk var8 = this.getOrCreateChunk((var1.getBlockX() >> 4) + var6, (var1.getBlockZ() >> 4) + var7, false);
            if (var8 != null) {
               Collection<PacketHologram> var9 = var8.getHolograms();
               if (!var9.isEmpty()) {
                  if (var5 == null) {
                     var5 = new ArrayList<>();
                  }

                  ArrayList<HologramEntity> var10 = var5;
                  var9.stream().filter(var3 -> var3.getLocation().distanceSquared(var1) <= var2 * var2).forEach(var1x -> var10.add(var1x));
               }
            }
         }
      }

      return var5 != null ? Collections.unmodifiableList(var5) : Collections.emptyList();
   }

   public HologramEntity spawnHologram(HologramSkinType var1, Location var2) {
      Validate.notNull(var1, "skin");
      Validate.notNull(var2, "location");
      Validate.isTrue(var2.getWorld().getName().equals(this.world.getName()), "Trying to spawn it in a different world");
      Validate.isTrue(var1 != HologramSkinType.VILLAGER, "HologramSkinType#VILLAGER is deprecated. Use #LIVING instead");
      var2.setWorld(this.world);
      return PacketHologramFactory.spawn(PacketHologramType.fromSkinType(var1), var2);
   }

   public HologramEntity spawnHologram(HologramControllerType var1, Location var2) {
      Validate.notNull(var1, "controller");
      Validate.notNull(var2, "location");
      Validate.isTrue(var2.getWorld().getName().equals(this.world.getName()), "Trying to spawn it in a different world");
      var2.setWorld(this.world);
      return PacketHologramFactory.spawn(PacketHologramFactory.createController(var1), var2);
   }

   public void registerHologram(final PacketHologram var1, boolean var2, boolean var3) {
      this.Hu.incrementAndGet();
      if (!Service.pluginConfigsLoader.isLoaded()) {
         this.Hw.add(var1);
      } else {
         var1.getControllerImpl().applyProperties();
         this.getOrCreateChunk(var1.getLocation().getBlockX() >> 4, var1.getLocation().getBlockZ() >> 4, true).addHologram(var1);
         if (var2) {
            return;
         }
      }

      var1.setListener(new PacketHologramListener() {
         public void onInteract(Player var1x) {
            Service.synchronizer.runOnMainThread(() -> var1.getControllerImpl().handleInteract(var1x));
         }

         public void onAttack(Player var1x, float var2x) {
            if (!Service.arenasContainer.isPlaying(var1x) && !Service.spectatorsContainer.isSpectating(var1x) && Permissions.ADMIN.has(var1x)) {
               if (var1.getSkinImpl() instanceof Damageable) {
                  ((Damageable)var1.getSkinImpl()).attack(var2x);
               }
            } else {
               if (ConfigValue.dealer_left_click_openshop || Helper.get().isBedrockPlayer(var1x)) {
                  Service.synchronizer.runOnMainThread(() -> var1.getControllerImpl().handleInteract(var1x));
               }
            }
         }

         public void onWorldUnload() {
            var1.remove();
         }
      });
      if (var3) {
         this.scheduleSave();
      }
   }

   public boolean removeHologram(PacketHologram var1) {
      if (this.Hw.remove(var1)) {
         this.Hu.decrementAndGet();
         return true;
      }

      int var2 = var1.getLocation().getBlockX() >> 4;
      int var3 = var1.getLocation().getBlockZ() >> 4;
      WorldStorageChunk var4 = this.getOrCreateChunk(var2, var3, false);
      if (var4 != null && var4.removeHologram(var1)) {
         if (var4.isEmpty()) {
            this.Hv.remove(CryptoUtil.packInts(var2, var3));
         }

         this.Hu.decrementAndGet();
         this.scheduleSave();
         return true;
      } else {
         return false;
      }
   }

   public void moveHologramChunk(PacketHologram var1, int var2, int var3, int var4, int var5) {
      WorldStorageChunk var6 = this.getOrCreateChunk(var2, var3, false);
      WorldStorageChunk var7 = this.getOrCreateChunk(var4, var5, true);
      if (!var6.removeHologram(var1)) {
         throw new SecurityException("Hologram somehow left chunk...");
      }

      var7.addHologram(var1);
      this.scheduleSave();
      if (var6.isEmpty()) {
         this.Hv.remove(CryptoUtil.packInts(var2, var3));
      }
   }

   @Nullable
   private WorldStorageChunk getOrCreateChunk(int var1, int var2, boolean var3) {
      long var4 = CryptoUtil.packInts(var1, var2);
      WorldStorageChunk var6 = this.Hv.get(var4);
      if (var6 == null && var3) {
         this.Hv.put(var4, var6 = new WorldStorageChunk());
      }

      return var6;
   }

   public void flushPendingHolograms() {
      if (!Service.pluginConfigsLoader.isLoaded()) {
         throw new IllegalStateException("Configs load state is false");
      }

      int var1 = 0;

      for (PacketHologram var3 : this.Hw) {
         var1++;
         this.registerHologram(var3, true, false);
      }

      this.Hu.addAndGet(-var1);
      this.Hw.clear();
   }

   private void scheduleSave() {
      if (!this.Hr.isAsync() && this.Hx == null && MBedwars.getState().isTaskable()) {
         this.Hx = Bukkit.getScheduler().runTaskLaterAsynchronously(MBedwars.instance, () -> {
            this.getPersistenceHandler().saveAsync();
            this.Hx = null;
         }, 100L);
      }
   }

   @Nullable
   public static ImplWorldStorage getOrLoad(World var0) {
      return getOrLoad(var0, false);
   }

   @Nullable
   public static ImplWorldStorage getOrLoad(World var0, boolean var1) {
      String var2 = var0.getName();
      ImplWorldStorage var3 = (ImplWorldStorage)Registry.WORLD_STORAGE.get(var2).orElse(null);
      if (var3 != null) {
         return var3;
      }

      synchronized (Hq) {
         if (!var1) {
            var0 = Bukkit.getWorld(var2);
            if (var0 == null) {
               return null;
            }
         }

         boolean var5 = Service.arenaCloningManager.isCloneWorldName(var2);
         var3 = new ImplWorldStorage(var0, new File(Files.worldsDir, var2), var5);
         var3.getPersistenceHandler().load();
         Registry.WORLD_STORAGE.put(var2, var3);
         return var3;
      }
   }

   public static void unloadWorld(World var0) {
      synchronized (Hq) {
         ImplWorldStorage var2 = (ImplWorldStorage)Registry.WORLD_STORAGE.get(var0.getName()).orElse(null);
         if (var2 != null) {
            var2.getPersistenceHandler().saveAsync();
            World var3 = Bukkit.getWorld(var0.getName());
            if (var3 != null && var3 != var0) {
               var2.setWorld(var3);
            } else {
               var2.getHolograms().forEach(var0x -> ((PacketHologram)var0x).setRemoved(true));
               Registry.WORLD_STORAGE.remove(var0.getName());
            }
         }
      }
   }

   @Generated
   public void setWorld(World var1) {
      this.world = var1;
   }

   @Generated
   public WorldStoragePersistanceHandler getPersistenceHandler() {
      return this.Hr;
   }
}
