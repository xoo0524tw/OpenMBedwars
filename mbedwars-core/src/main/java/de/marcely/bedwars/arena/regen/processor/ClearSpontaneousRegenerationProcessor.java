package de.marcely.bedwars.arena.regen.processor;

import java.util.Iterator;
import java.util.List;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.loot.Lootable;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.material.MaterialTag;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.UnexpectedException;
import de.marcely.bedwars.util.BlockUtil;
import de.marcely.bedwars.arena.regen.block.RBlock;
import de.marcely.bedwars.arena.regen.block.RBlockFetchedMemory;
import de.marcely.bedwars.arena.regen.block.REntity;
import de.marcely.bedwars.arena.regen.region.RegionContainerReadData;

public final class ClearSpontaneousRegenerationProcessor extends RegionRegenerationProcessor {
   private RBlockFetchedMemory fetchedMemory;
   private List<REntity> entities;
   private byte phase;
   private int index;
   private Iterator<Block> blockIterator;
   private de.marcely.bedwars.arena.regen.block.RBlockFetchedMemory.ChunkSection currentSection;
   private int currentSectionX;
   private int currentSectionZ;
   private int currentSectionY = Integer.MIN_VALUE;

   public ClearSpontaneousRegenerationProcessor(Arena var1, RegionContainerReadData var2, RegionRegenerationProcessor.CompletionCallback var3) {
      super(var1, var2, var3);
      var2.initFetchedMemory();
   }

   @Override
   public boolean run() {
      if (!super.run()) {
         return false;
      }

      this.fetchedMemory = this.readData.getFetchedMemory();
      this.entities = this.readData.getEntities();
      this.phase = 0;
      this.index = 0;
      return true;
   }

   @Override
   protected void tick() {
      long var1 = System.currentTimeMillis();
      if (this.phase != 0) {
         if (this.phase == 1) {
            do {
               if (!this.fetchedMemory.isBufferReady()) {
                  return;
               }

               if (!this.blockIterator.hasNext()) {
                  if (this.fetchedMemory.getBufferedSectionCount() >= 1) {
                     this.finish(
                        false,
                        "Your match blocks require manual fixing. Please do the following: \n1. Open config.yml and set \"regeneration-region-efficient\" to false\n2. Run /bw reload\n3. Run /bw arena regen "
                           + this.arena.getName()
                           + "\n4. Run /bw arena saveblocks "
                           + this.arena.getName()
                           + "\n5. Open config.yml and set \"regeneration-region-efficient\" to true\n6. Run /bw reload"
                     );
                     return;
                  }

                  this.phase++;
                  break;
               }

               Block var11 = this.blockIterator.next();
               int var13 = var11.getX() >> 4;
               int var15 = var11.getZ() >> 4;
               int var17 = var11.getY() >> 4;
               if (this.currentSectionX != var13 || this.currentSectionZ != var15 || this.currentSectionY != var17) {
                  this.currentSectionX = var13;
                  this.currentSectionZ = var15;
                  this.currentSectionY = var17;
                  this.currentSection = this.fetchedMemory.pollSection(var13, var15, var17);
               }

               if (!var11.getWorld().isChunkLoaded(var11.getX() >> 4, var11.getZ() >> 4)) {
                  System.out.println("Chunk no logner loader?! Wtf");
               }

               RBlock var14 = this.currentSection != null ? this.currentSection.getBlock(var11.getX(), var11.getY(), var11.getZ()) : null;
               if (var14 == null && var11.getType() != Material.AIR) {
                  if (MaterialTag.CONTAINERS.contains(var11.getType())) {
                     BlockState var16 = var11.getState();
                     if (Version.getInfo().getMajorVersion() < 12) {
                        ((InventoryHolder)var16).getInventory().clear();
                     } else {
                        Container var18 = (Container)var16;
                        if (var18 instanceof Lootable) {
                           ((Lootable)var18).setLootTable(null);
                        }

                        try {
                           ((Container)var16).getInventory().clear();
                        } catch (NullPointerException var9) {
                        }
                     }
                  }

                  var11.setType(Material.AIR, false);
               } else if (var14 != null) {
                  var14.place(this.arena.getGameWorld());
               }
            } while (System.currentTimeMillis() - var1 < this.maxTickTimeMs);
         } else if (this.phase == 2) {
            while (System.currentTimeMillis() - var1 < this.maxTickTimeMs) {
               int var10 = this.index++;
               if (var10 >= this.entities.size()) {
                  this.phase++;
                  break;
               }

               REntity var12 = this.entities.get(var10);

               try {
                  if (var12.spawn(this.arena.getGameWorld()) == null) {
                     throw new UnexpectedException("Unknown hologram type");
                  }
               } catch (Throwable var8) {
                  Console.warn(
                     "[Regeneration] Skipped entity in arena "
                        + this.arena.getName()
                        + "(Error: "
                        + var8.getClass().getSimpleName()
                        + ", Message: "
                        + var8.getMessage()
                        + ")"
                  );
               }
            }
         } else if (this.phase == 3) {
            this.phase++;
            this.finishSuccess(true);
         }
      } else {
         while (this.index++ < this.preloadedChunks.length - 1) {
            Chunk var3 = this.preloadedChunks[this.index - 1];
            if (!var3.isLoaded()) {
               var3.load();
            }

            for (Entity var7 : var3.getEntities()) {
               if (var7.getType() != EntityType.PLAYER && this.arena.isInside(var7.getLocation())) {
                  var7.remove();
               }
            }

            if (System.currentTimeMillis() - var1 >= this.maxTickTimeMs) {
               return;
            }
         }

         this.phase++;
         this.index = 0;
         this.blockIterator = BlockUtil.iterateBlocks(
            this.arena.getMinCorner().toLocation(this.arena.getGameWorld()),
            this.arena.getMaxCorner().getBlockX() - this.arena.getMinCorner().getBlockX(),
            this.arena.getMaxCorner().getBlockY() - this.arena.getMinCorner().getBlockY(),
            this.arena.getMaxCorner().getBlockZ() - this.arena.getMinCorner().getBlockZ(),
            (var1x, var2, var3x, var4) -> {
               if (!this.fetchedMemory.isBufferReady()) {
                  throw new IllegalStateException("May not fetch from blocks memory yet");
               } else {
                  return !Version.getHandler().isChunkSectionEmpty(var1x, var2, var3x, var4) ? true : this.fetchedMemory.hasSection(var2, var3x, var4);
               }
            }
         );
      }
   }

   public static boolean supports(int var0, int var1) {
      return var0 % 16 == 0 && var1 % 16 == 0;
   }
}
