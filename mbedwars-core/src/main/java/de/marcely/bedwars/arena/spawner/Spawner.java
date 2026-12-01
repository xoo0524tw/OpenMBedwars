package de.marcely.bedwars.arena.spawner;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.event.arena.SpawnerDropEvent;
import de.marcely.bedwars.api.game.spawner.SpawnerDurationModifier;
import de.marcely.bedwars.api.game.spawner.SpawnerDurationModifier.Operation;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.LazyReference;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.location.ImmutableXYZ;
import de.marcely.bedwars.tools.location.XYZ;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.arena.ImplSpawnerDurationModifier;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hologram.Hologram;
import de.marcely.bedwars.hologram.HologramParameters;
import de.marcely.bedwars.hologram.packet.PacketHologram;
import de.marcely.bedwars.hologram.packet.PacketHologramFactory;
import de.marcely.bedwars.hologram.packet.PacketHologramType;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.nbt.value.IntValue;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.arena.Arena;

public final class Spawner implements de.marcely.bedwars.api.game.spawner.Spawner {
   private static int nextDropMagicId;
   private final DropType dropType;
   private final Arena arena;
   private final XYZ location;
   private PacketHologram hologram;
   private boolean ok = false;
   private int internalClock = 0;
   private final List<SpawnerDurationModifier> durationModifiers = new ArrayList<>(4);
   private int on = 8400;
   private final List<Spawner.TrackedDropItem> trackedDroppedItems = new ArrayList<>();
   private String[] overridingHologramLines;
   private int dropAmount;
   private int maxNearbyItems;

   private Spawner(DropType var1, Arena var2, XYZ var3, int var4, int var5) {
      this.dropType = var1;
      this.arena = var2;
      this.location = var3;
      this.dropAmount = var4;
      this.maxNearbyItems = var5;
   }

   public static Spawner create(DropType var0, Arena var1, XYZ var2) {
      ImmutableXYZ var3;
      if (ConfigValue.itemspawner_auto_center) {
         var3 = new ImmutableXYZ(var2.getBlockX() + 0.5, var2.getBlockY(), var2.getBlockZ() + 0.5);
      } else {
         var3 = new ImmutableXYZ(var2.getX(), var2.getY(), var2.getZ());
      }

      return new Spawner(var0, var1, var3, (Integer)var0.getDropAmount().fetchValue(var1.getApiArena()), (Integer)var0.getMaxNearbyItems().fetchValue(var1.getApiArena()));
   }

   public de.marcely.bedwars.api.arena.Arena getArena() {
      return this.arena.getApiArena();
   }

   public XYZ getLocation() {
      return this.location;
   }

   public DropType getInternalDropType() {
      return this.dropType;
   }

   public boolean exists() {
      return this.arena.getSpawners().contains(this);
   }

   public boolean remove() {
      if (!this.arena.getSpawners().remove(this)) {
         return false;
      }

      this.update();
      this.arena.updateSpawnerVisibilityHolograms();
      this.arena.updatePermaLoadedChunks();
      return true;
   }

   public void drop(boolean var1, @Nullable ItemStack[] var2) {
      World var3 = this.arena.getGameWorld();
      boolean var4 = !this.dropType.isMerging() || this.maxNearbyItems >= 1;
      Location var5 = this.location.toLocation(var3);
      Supplier var6 = LazyReference.of(this::getNearbyItemsCount);
      Supplier var7 = LazyReference.of(() -> this.dropType.isMerging() || (Integer)var6.get() > 20);
      double var8 = var5.getX();
      double var10 = var5.getY();
      double var12 = var5.getZ();
      boolean var14 = false;
      int var15 = Math.max(1, this.dropAmount);
      if (!var1 && var4 && this.maxNearbyItems >= 1) {
         var14 = (Integer)var6.get() >= this.maxNearbyItems;
      }

      SpawnerDropEvent var16 = new SpawnerDropEvent(this, var2 != null ? var2 : this.dropType.getDroppingMaterials());
      var16.setCancelled(var14);
      Bukkit.getPluginManager().callEvent(var16);
      if (!var16.isCancelled()) {
         ItemStack[] var17 = var16.getDroppingMaterials();
         if (var5.getBlock().getType().isSolid()) {
            var10 += 0.7;
            var5.add(0.0, 0.7, 0.0);
         }

         boolean var18 = ConfigValue.itemspawner_effect && this.dropType.getSpawnEffect() != null;
         boolean var19 = ConfigValue.itemspawner_sound && this.dropType.getSpawnSound() != null;
         double var20 = var10;
         if (var18 || var19) {
            Service.asyncSpontaneousProcessor
               .execute(
                  () -> {
                     if (var18) {
                        for (int var11 = 0; var11 < 3; var11++) {
                           Location var12x = new Location(
                              var3,
                              var8 + ThreadLocalRandom.current().nextDouble(),
                              var20 + ThreadLocalRandom.current().nextDouble(),
                              var12 + ThreadLocalRandom.current().nextDouble()
                           );
                           this.dropType.getSpawnEffect().play(var12x);
                        }
                     }

                     if (var19) {
                        this.dropType.getSpawnSound().play(var5);
                     }
                  }
               );
         }

         if (this.dropType.getCustomHandlerId() != null) {
            if (this.dropType.getCustomHandler() != null) {
               this.dropType.getCustomHandler().handleDrop(this, var5, var15);
            } else {
               Console.warnArena("Failed to drop item with custom handler \"" + this.dropType.getCustomHandlerId() + "\" because it doesn't exist", this.arena);
            }
         } else {
            if (var17.length >= 1) {
               Location var22 = var5.clone();
               if (this.dropType.getSpawnRadius() > 0) {
                  var22.add(
                     ThreadLocalRandom.current().nextDouble(this.dropType.getSpawnRadius() + 1) * 2.0 - this.dropType.getSpawnRadius(),
                     0.0,
                     ThreadLocalRandom.current().nextDouble(this.dropType.getSpawnRadius() + 1) * 2.0 - this.dropType.getSpawnRadius()
                  );
               }

               if (!var1 && this.maxNearbyItems >= 1 && var15 >= 2) {
                  var15 = Math.min(var15, this.maxNearbyItems - (Integer)var6.get());
               }

               for (ItemStack var26 : var17) {
                  var26 = var26.clone();
                  var26.setAmount(var15 * var26.getAmount());
                  ItemMeta var27 = var26.getItemMeta();
                  applyDropMagicTag(var27, (Boolean)var7.get());
                  var26.setItemMeta(var27);
                  Item var29 = var3.dropItem(var22, var26);
                  if (this.dropType.isTranquil()) {
                     BukkitUtil.setClampedVelocity(var29, new Vector(0.0, 0.3, 0.0));
                  }

                  if (var4) {
                     this.trackedDroppedItems.add(Spawner.TrackedDropItem.of(var29));
                  }
               }
            }
         }
      }
   }

   public int getNearbyItemsCount() {
      return this.countNearbyItems(this.maxNearbyItems >= 1);
   }

   public Collection<Item> getDroppedItems() {
      if (this.dropType.isMerging() && this.maxNearbyItems < 1) {
         throw new IllegalStateException("This spawner doesn't store items due to server's configurations");
      } else {
         return this.trackedDroppedItems.stream().map(var0 -> var0.itemEntity).collect(Collectors.toList());
      }
   }

   private int countNearbyItems(boolean var1) {
      Iterator var2 = this.trackedDroppedItems.iterator();
      int var3 = this.trackedDroppedItems.size();
      int var4 = 0;

      while (var2.hasNext()) {
         Spawner.TrackedDropItem var5 = (Spawner.TrackedDropItem)var2.next();
         if (!var5.itemEntity.isValid()) {
            var2.remove();
         } else {
            var4 += ((ItemStack)var5.cachedItemStack.get()).getAmount();
         }
      }

      if (var1 && var3 != this.trackedDroppedItems.size()) {
         this.trackedDroppedItems.forEach(var0 -> var0.cachedItemStack.clear());
      }

      return var4;
   }

   public SpawnerDurationModifier addDropDurationModifier(String var1, Plugin var2, Operation var3, double var4) {
      Validate.notNull(var1, "id");
      Validate.notNull(var2, "plugin");
      Validate.notNull(var3, "operation");
      ImplSpawnerDurationModifier var6 = new ImplSpawnerDurationModifier(var1, var2, this, var3, var4);
      this.durationModifiers.add(var6);
      this.recalculateDropDuration();
      return var6;
   }

   public List<SpawnerDurationModifier> getDropDurationModifiers() {
      return Collections.unmodifiableList(this.durationModifiers);
   }

   public boolean removeDropDurationModifier(SpawnerDurationModifier var1) {
      Validate.notNull(var1, "modifier");
      boolean var2 = this.durationModifiers.remove(var1);
      if (var2) {
         this.recalculateDropDuration();
      }

      return var2;
   }

   @Nullable
   public SpawnerDurationModifier getDropDurationModifier(String var1) {
      Validate.notNull(var1, "id");

      for (SpawnerDurationModifier var3 : this.durationModifiers) {
         if (var3.getId().equals(var1)) {
            return var3;
         }
      }

      return null;
   }

   public int getRemainingNextDropTime() {
      return Math.max(this.on - this.internalClock % this.on - 1, 0);
   }

   @Nullable
   public String[] getOverridingHologramLines() {
      return this.overridingHologramLines;
   }

   public void setOverridingHologramLines(@Nullable String[] var1) {
      this.overridingHologramLines = var1;
   }

   public double getCurrentDropDuration() {
      return this.on / 20.0;
   }

   public void recalculateDropDuration() {
      int var1 = this.on;
      double var2 = 1.0;

      for (SpawnerDurationModifier var5 : this.durationModifiers) {
         switch (var5.getOperation()) {
            case SET:
               var2 = var5.getValue();
               break;
            case ADD:
               var2 += var5.getValue();
               break;
            case MULTIPLY:
               var2 *= var5.getValue();
         }
      }

      this.on = Math.max(1, (int)Math.round(var2 * 20.0));
      if (this.ok) {
         double var6 = (double)this.on / var1;
         this.internalClock = (int)(this.internalClock * var6);
      }
   }

   public void update() {
      if (!this.ok) {
         if (this.arena.getStatus() == ArenaStatus.RUNNING && this.exists()) {
            this.ok = true;
            this.internalClock = 0;
            this.trackedDroppedItems.clear();
            this.dropAmount = (Integer)this.dropType.getDropAmount().fetchValue(this.getArena());
            this.maxNearbyItems = (Integer)this.dropType.getMaxNearbyItems().fetchValue(this.getArena());
            this.durationModifiers.clear();
            this.addDropDurationModifier("bedwars:base", MBedwars.instance, Operation.SET, (Double)this.dropType.getDropDuration().fetchValue(this.getArena()));
            if (this.dropType.getHologramMaterial() != null && (!ConfigValue.spawnerhologram_hide_playerbase || this.arena.getTeamAtBase(this.location) == null)) {
               Location var1 = this.getLocation().toLocation(this.arena.getGameWorld());
               double var2 = 0.8 + (var1.clone().add(0.0, 1.0, 0.0).getBlock().getType() != Material.AIR ? -1.0F : ConfigValue.spawnerhologram_height);
               var1.add(0.0, var2, 0.0);
               String[] var4 = StringUtil.splitNewlines(Message.of(Messages.ItemSpawner_Hologram_Title).done());
               Arrays.fill(var4, " ");
               PacketHologram var5 = PacketHologramFactory.spawn(
                  PacketHologramType.HOLOGRAM, new HologramParameters().small(false).lineSpacing(ConfigValue.hologram_title_vertical_spacings_spawner).lines(var4), var1
               );
               Hologram var6 = (Hologram)var5.getSkinImpl();
               var6.setDisplayedItem(this.dropType.getHologramMaterial());
               this.hologram = var5;
            }

            int var7 = (Integer)this.dropType.getSpawnAtStart().fetchValue(this.getArena());

            for (int var8 = 0; var8 < var7; var8++) {
               this.drop(true);
            }
         }
      } else if (this.arena.getStatus() != ArenaStatus.RUNNING || !this.exists()) {
         this.ok = false;
         this.trackedDroppedItems.clear();
         if (this.hologram != null) {
            this.hologram.remove();
            this.hologram = null;
         }
      }
   }

   public void tick() {
      this.internalClock++;
      if (this.getRemainingNextDropTime() == 0) {
         this.drop();
      }
   }

   private static void applyDropMagicTag(ItemMeta var0, boolean var1) {
      int var2 = var1 ? 0 : ++nextDropMagicId;
      setDropMagicTag(var0, var2);
   }

   public static void setDropMagicTag(ItemMeta var0, int var1) {
      Version.getHandler().setCustomTag(var0, "drop-magic", new IntValue(var1));
   }

   @Nullable
   public static Integer getDropMagicTag(ItemMeta var0) {
      ValueBase var1 = Version.getHandler().getCustomTag(var0, "drop-magic");
      return var1 != null ? var1.asInt() : null;
   }

   public static void clearDropMagicTag(ItemMeta var0) {
      Version.getHandler().setCustomTag(var0, "drop-magic", null);
   }

   @Generated
   public Arena getInternalArena() {
      return this.arena;
   }

   @Override
   public de.marcely.bedwars.api.game.spawner.DropType getDropType() {
      return this.getInternalDropType();
   }

   @Override
   public de.marcely.bedwars.api.world.hologram.HologramEntity getHologram() {
      return this.getInternalHologram();
   }

   @Generated
   public PacketHologram getInternalHologram() {
      return this.hologram;
   }

   @Generated
   public int getInternalClock() {
      return this.internalClock;
   }

   @Generated
   public int getDropAmount() {
      return this.dropAmount;
   }

   @Generated
   public void setDropAmount(int var1) {
      this.dropAmount = var1;
   }

   @Generated
   public int getMaxNearbyItems() {
      return this.maxNearbyItems;
   }

   @Generated
   public void setMaxNearbyItems(int var1) {
      this.maxNearbyItems = var1;
   }

   public static final class TrackedDropItem {
      private final Item itemEntity;
      private final LazyReference<ItemStack> cachedItemStack;

      public static Spawner.TrackedDropItem of(Item var0) {
         return new Spawner.TrackedDropItem(var0, new LazyReference(var0::getItemStack));
      }

      @Generated
      public TrackedDropItem(Item var1, LazyReference<ItemStack> var2) {
         this.itemEntity = var1;
         this.cachedItemStack = var2;
      }
   }
}
