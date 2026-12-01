package de.marcely.bedwars.event.block;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.arena.BedDestructionInfo.Cause;
import de.marcely.bedwars.api.event.arena.ArenaExplosionEvent;
import de.marcely.bedwars.api.event.arena.ArenaExplosionEvent.BlockFilter;
import de.marcely.bedwars.tools.LazyReference;
import de.marcely.bedwars.tools.location.IntXYZ;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Difficulty;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Sheep;
import org.bukkit.util.BlockIterator;
import org.bukkit.util.Vector;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.handler.ArenaTeamsHandler;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.network.http.SimplePlayerDTO;

public final class Explode {
   private final Object source;
   private final Location centerLocation;
   private final float yield;
   private final UUID sourcePlayerUuid;
   private List<Block> affectedBlocks;
   public boolean cancel;
   private static final boolean DEBUG_PARTICLES = false;

   public void handle() {
      Arena var1 = Service.arenasContainer.getArenaAt(this.centerLocation);
      if (var1 != null) {
         if (this.sourcePlayerUuid != null && var1.getStatus() != ArenaStatus.RUNNING) {
            this.cancel = true;
         } else if (var1.getStatus() == ArenaStatus.RUNNING) {
            Supplier var2 = LazyReference.of(() -> this.sourcePlayerUuid != null ? SimplePlayerDTO.fromArena(var1, this.sourcePlayerUuid) : null);
            if (var1.getGameWorld().getDifficulty() == Difficulty.PEACEFUL && var2.get() != null && ((SimplePlayerDTO)var2.get()).isOnline()) {
               Instant var3 = Instant.now();
               Instant var4 = (Instant)Service.weakMetadataStore.get(var2, Key.SHORT_ANTI_SPAM_TIME);
               if (var4 == null || Duration.between(var4, var3).getSeconds() >= 10L) {
                  Service.weakMetadataStore.set(var2, Key.SHORT_ANTI_SPAM_TIME, var3);
                  ((SimplePlayerDTO)var2.get())
                     .asBukkit()
                     .sendMessage(
                        ChatColor.DARK_RED
                           + "Report this to an admin: "
                           + ChatColor.RED
                           + "World's difficulty is set to PEACEFUL. Explosions won't cause any knockback or damage."
                     );
               }
            }

            this.cancel = false;
            if (this.yield > 0.0) {
               for (Entity var11 : this.centerLocation.getWorld().getNearbyEntities(this.centerLocation, this.yield, this.yield, this.yield)) {
                  if (var11.getType() == EntityType.SHEEP) {
                     ((Sheep)var11).setHealth(0.0);
                  }
               }
            }

            List<BlockFilter> var10 = buildDefaultFilters();
            ArenaExplosionEvent var12 = new ArenaExplosionEvent(var1.getApiArena(), this.source, this.centerLocation, this.yield, this.sourcePlayerUuid, var10);
            Bukkit.getPluginManager().callEvent(var12);
            if (!var12.isCancelled()) {
               if (var12.hasKeepAllFilter()) {
                  this.handleBedDestruction(var1, var2);
                  this.affectedBlocks.clear();
               } else {
                  Iterator var5 = this.affectedBlocks.iterator();

                  while (var5.hasNext()) {
                     Block var6 = (Block)var5.next();

                     for (BlockFilter var8 : var10) {
                        if (var8.isUnaffected(var12, var6)) {
                           var5.remove();
                           break;
                        }
                     }
                  }

                  this.handleBedDestruction(var1, var2);
               }

               Iterator var13 = this.affectedBlocks.iterator();

               while (var13.hasNext()) {
                  Block var14 = (Block)var13.next();
                  if (ConfigValue.rescueplatform_material.matches(var14)) {
                     var13.remove();
                     var14.setType(Material.AIR);
                  }
               }
            }
         }
      }
   }

   private void handleBedDestruction(Arena var1, Supplier<SimplePlayerDTO> var2) {
      if (ConfigValue.bed_destroyableby_tnt) {
         ArrayList var3 = new ArrayList();
         Iterator var4 = this.affectedBlocks.iterator();

         while (var4.hasNext()) {
            Block var5 = (Block)var4.next();
            ArenaTeamsHandler var6 = var1.getTeamsHandler();
            Team var7 = var6.getTeamByBedBlock(var5);
            if (var7 != null && !var6.isBedDestroyed(var7)) {
               var4.remove();
               if (!var3.contains(var7)) {
                  var3.add(var7);
                  if (var2.get() == null || ConfigValue.ownbed_destroyable || ((SimplePlayerDTO)var2.get()).getTeam() != var7) {
                     var1.breakBed(
                        var2.get() != null ? ((SimplePlayerDTO)var2.get()).asBukkit() : null,
                        Message.of(Messages.TNT_DestroyBed_Name).done(),
                        var5.getLocation(),
                        var7,
                        Cause.EXPLOSIVE
                     );
                  } else if (((SimplePlayerDTO)var2.get()).isOnline()) {
                     Message.of(Messages.NotAllowed_BedDestroy).send(((SimplePlayerDTO)var2.get()).asBukkit());
                  }
               }
            }
         }
      }
   }

   private static List<BlockFilter> buildDefaultFilters() {
      ArrayList var0 = new ArrayList();
      if (!ConfigValue.explosion_canbreakblocks) {
         var0.add(BlockFilter.ALL);
         return var0;
      }

      if (!ConfigValue.bed_destroyableby_tnt) {
         var0.add(BlockFilter.BEDS);
      }

      if (!ConfigValue.explosion_blocks_blacklist.isEmpty()) {
         var0.add(BlockFilter.BLACKLIST_MATERIAL);
      }

      if (ConfigValue.explosion_canbreakblocks_breakby_player) {
         var0.add(BlockFilter.NON_PLAYER_PLACED);
      }

      if (ConfigValue.traps_resistant_to_explosions) {
         var0.add(BlockFilter.TRAPS);
      }

      if (ConfigValue.explosion_raycheck) {
         var0.add(BlockFilter.BLOCKED_RAY);
      }

      return var0;
   }

   public static BlockFilter constructBlockFilter(String var0) {
      switch (var0) {
         case "ALL":
            return (var0x, var1) -> true;
         case "BEDS":
            return (var0x, var1) -> {
               Team var2 = var0x.getArena().getTeamByBedBlock(var1);
               return var2 != null && !var0x.getArena().isBedDestroyed(var2);
            };
         case "BLACKLIST_MATERIAL":
            return (var0x, var1) -> ConfigValue.explosion_blocks_blacklist.contains(var1.getType());
         case "NON_PLAYER_PLACED":
            return (var0x, var1) -> !var0x.getArena().isBlockPlayerPlaced(var1);
         case "TRAPS":
            return (var0x, var1) -> {
               if (MaterialUtil.toItemMaterial(var1.getType()) == ConfigValue.trap_item.getType()) {
                  Arena var2 = (Arena)var0x.getArena().getNative();
                  return var2.getPlacedBeds().containsKey(new IntXYZ(var1));
               } else {
                  return false;
               }
            };
         case "BLOCKED_RAY":
            return Explode::isRayBlocked;
         default:
            throw new IllegalArgumentException("Invalid block filter name: " + var0);
      }
   }

   private static void spawnDebugParticle(Color var0, Block var1) {
   }

   private static boolean isRayBlocked(ArenaExplosionEvent var0, Block var1) {
      Vector var2 = var0.getCenterLocation().toVector();
      Vector var3 = new Vector(var1.getX() + 0.5, var1.getY() + 0.5, var1.getZ() + 0.5);
      Vector var4 = var3.clone().subtract(var2);
      if (Math.abs(var4.getX()) + Math.abs(var4.getY()) + Math.abs(var4.getZ()) == 0.0) {
         spawnDebugParticle(Color.RED, var1);
         return false;
      }

      int var5 = (int)Math.round(var3.distance(var2));
      if (var5 <= 0) {
         return false;
      }

      BlockIterator var6 = new BlockIterator(var1.getWorld(), var2, var4, 0.0, var5);

      while (var6.hasNext()) {
         Block var7 = var6.next();
         if (ConfigValue.explosion_blocks_blacklist.contains(var7.getType())) {
            spawnDebugParticle(Color.GREEN, var7);
            return true;
         }

         spawnDebugParticle(Color.WHITE, var7);
      }

      spawnDebugParticle(Color.BLUE, var1);
      return false;
   }

   @Generated
   public Explode(Object var1, Location var2, float var3, UUID var4, List<Block> var5, boolean var6) {
      this.source = var1;
      this.centerLocation = var2;
      this.yield = var3;
      this.sourcePlayerUuid = var4;
      this.affectedBlocks = var5;
      this.cancel = var6;
   }
}
