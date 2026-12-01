package de.marcely.bedwars.arena.regen.processor;

import java.util.Iterator;
import java.util.List;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.UnexpectedException;
import de.marcely.bedwars.util.BlockUtil;
import de.marcely.bedwars.arena.regen.block.RBlock;
import de.marcely.bedwars.arena.regen.block.RBlockFetcher;
import de.marcely.bedwars.arena.regen.block.REntity;
import de.marcely.bedwars.arena.regen.region.RegionContainerReadData;

public final class ClearSafelyRegenerationProcessor extends RegionRegenerationProcessor {
   private final boolean skipClear;
   private byte phase;
   private int index;
   private Iterator<Block> blockIterator;

   public ClearSafelyRegenerationProcessor(Arena var1, RegionContainerReadData var2, RegionRegenerationProcessor.CompletionCallback var3, boolean var4) {
      super(var1, var2, var3);
      this.skipClear = var4;
   }

   @Override
   public boolean run() {
      if (!super.run()) {
         return false;
      }

      this.phase = (byte)(this.skipClear ? 2 : 0);
      this.index = 0;
      return true;
   }

   @Override
   protected void tick() {
      long var1 = System.currentTimeMillis();
      if (this.phase != 0) {
         if (this.phase == 1) {
            while (true) {
               if (!this.blockIterator.hasNext()) {
                  this.phase++;
                  break;
               }

               Block var12 = this.blockIterator.next();
               if (var12.getType() != Material.AIR) {
                  var12.setType(Material.AIR, false);
                  if (System.currentTimeMillis() - var1 >= this.maxTickTimeMs) {
                     break;
                  }
               }
            }
         } else if (this.phase == 2) {
            RBlockFetcher var10 = this.readData.getFetcher();

            try {
               while (var10.hasNextReady()) {
                  RBlock var13 = var10.fetchNextBlock();
                  if (var13 == null) {
                     this.phase++;
                     break;
                  }

                  var13.place(this.arena.getGameWorld());
                  if (System.currentTimeMillis() - var1 >= this.maxTickTimeMs) {
                     break;
                  }
               }
            } catch (Throwable var9) {
               var9.printStackTrace();
               this.finish(false, "A big error occurred while loading the file");
               return;
            }
         } else if (this.phase == 3) {
            List var11 = this.readData.getEntities();

            while (System.currentTimeMillis() - var1 < this.maxTickTimeMs) {
               int var14 = this.index++;
               if (var14 >= var11.size()) {
                  this.phase++;
                  break;
               }

               REntity var15 = (REntity)var11.get(var14);

               try {
                  if (var15.spawn(this.arena.getGameWorld()) == null) {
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
         } else if (this.phase == 4) {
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
         this.blockIterator = BlockUtil.iterateNonEmptyBlocks(
            this.arena.getMinCorner().toLocation(this.arena.getGameWorld()),
            this.arena.getMaxCorner().getBlockX() - this.arena.getMinCorner().getBlockX(),
            this.arena.getMaxCorner().getBlockY() - this.arena.getMinCorner().getBlockY(),
            this.arena.getMaxCorner().getBlockZ() - this.arena.getMinCorner().getBlockZ()
         );
      }
   }
}
