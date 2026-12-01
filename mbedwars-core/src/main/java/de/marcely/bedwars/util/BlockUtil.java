package de.marcely.bedwars.util;

import de.marcely.bedwars.tools.Validate;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.WallSign;
import org.bukkit.material.Sign;
import de.marcely.bedwars.arena.regen.block.ChunkSectionPredicate;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.nms.handler.VersionHandler13;

public final class BlockUtil {
   public static void dyeBlock(Block var0, DyeColor var1) {
      MaterialDyeGroup var2 = MaterialDyeGroup.fromMaterial(var0.getType());
      if (var2 != null) {
         var2.applyToBlock(var1, var0);
      }
   }

   public static Block getAttachedBlock(Block var0) {
      BlockFace var1 = BlockFace.DOWN;
      if (Version.getInfo().getMajorVersion() >= 13) {
         BlockData var2 = ((VersionHandler13)Version.getHandler()).getBlockData(var0);
         if (var2 instanceof WallSign) {
            var1 = ((WallSign)var2).getFacing().getOppositeFace();
         }
      } else if (var0.getType() == Material.WALL_SIGN) {
         var1 = ((Sign)var0.getState().getData()).getAttachedFace();
      }

      return var0.getRelative(var1);
   }

   public static boolean isSign(Block var0) {
      return var0.getType().name().contains("SIGN");
   }

   public static boolean isPlayerHead(Block var0) {
      String var1 = var0.getType().name();
      return Version.getInfo().getMajorVersion() < 13 ? var1.contains("SKULL") : var1.equals("PLAYER_HEAD") || var1.equals("PLAYER_WALL_HEAD");
   }

   public static Iterator<Block> iterateBlocks(Location var0, int var1, int var2, int var3) {
      return iterateBlocks(var0, var1, var2, var3, ChunkSectionPredicate.alwaysTrue());
   }

   public static Iterator<Block> iterateNonEmptyBlocks(Location var0, int var1, int var2, int var3) {
      return iterateBlocks(var0, var1, var2, var3, (var0x, var1x, var2x, var3x) -> !Version.getHandler().isChunkSectionEmpty(var0x, var1x, var2x, var3x));
   }

   public static Iterator<Block> iterateBlocks(Location var0, final int var1, int var2, final int var3, final ChunkSectionPredicate var4) {
      Validate.isTrue(var1 >= 0, "sizeX less than 0");
      Validate.isTrue(var2 >= 0, "sizeY less than 0");
      Validate.isTrue(var3 >= 0, "sizeZ less than 0");
      int var5 = BukkitUtil.getMinHeight(var0.getWorld());
      int var6 = BukkitUtil.getMaxHeight(var0.getWorld());
      if (var0.getBlockY() < var5) {
         (var0 = var0.clone()).setY(var5);
      }

      if (var0.getBlockY() + var2 >= var6) {
         var2 = var6 - var0.getBlockY() - 1;
      }

      final Location var7 = var0;
      final int var6f = var2;
      return new Iterator<Block>() {
         private final int minChunkX = var7.getBlockX() >> 4;
         private final int minChunkY = var7.getBlockY() >> 4;
         private final int minChunkZ = var7.getBlockZ() >> 4;
         private final int maxChunkX = var7.getBlockX() + var1 >> 4;
         private final int maxChunkY = var7.getBlockY() + var6f >> 4;
         private final int maxChunkZ = var7.getBlockZ() + var3 >> 4;
         public final Iterator<int[]> chunkIterator = BlockUtil.iterateBoxCoords(new int[]{this.minChunkX, this.minChunkY, this.minChunkZ}, new int[]{this.maxChunkX, this.maxChunkY, this.maxChunkZ});
         public Iterator<int[]> blockIterator = null;
         public int[] currentChunkCoords = null;
         public int[] currentBlockCoords = null;
         public boolean computedNext = false;

         @Override
         public boolean hasNext() {
            return this.advance();
         }

         public Block nextBlock() {
            if (!this.advance()) {
               throw new NoSuchElementException();
            }

            this.computedNext = false;
            return var7.getWorld().getBlockAt(this.currentBlockCoords[0] + (this.currentChunkCoords[0] << 4), this.currentBlockCoords[1] + (this.currentChunkCoords[1] << 4), this.currentBlockCoords[2] + (this.currentChunkCoords[2] << 4));
         }

         @Override
         public Block next() {
            return this.nextBlock();
         }

         private boolean advance() {
            if (this.computedNext) {
               return this.currentBlockCoords != null;
            }

            this.computedNext = true;
            if (this.blockIterator != null && this.blockIterator.hasNext()) {
               this.currentBlockCoords = this.blockIterator.next();
               return true;
            }

            while (this.chunkIterator.hasNext()) {
               this.currentChunkCoords = this.chunkIterator.next();
               if (var4.test(var7.getWorld(), this.currentChunkCoords[0], this.currentChunkCoords[2], this.currentChunkCoords[1])) {
                  int var1x = 0;
                  int var2x = 0;
                  int var3x = 0;
                  int var4x = 15;
                  int var5x = 15;
                  int var6x = 15;
                  if (this.currentChunkCoords[0] == this.minChunkX) {
                     var1x = Math.floorMod(var7.getBlockX(), 16);
                  }

                  if (this.currentChunkCoords[1] == this.minChunkY) {
                     var2x = Math.floorMod(var7.getBlockY(), 16);
                  }

                  if (this.currentChunkCoords[2] == this.minChunkZ) {
                     var3x = Math.floorMod(var7.getBlockZ(), 16);
                  }

                  if (this.currentChunkCoords[0] == this.maxChunkX) {
                     var4x = Math.floorMod(var7.getBlockX() + var1, 16);
                  }

                  if (this.currentChunkCoords[1] == this.maxChunkY) {
                     var5x = Math.floorMod(var7.getBlockY() + var6, 16);
                  }

                  if (this.currentChunkCoords[2] == this.maxChunkZ) {
                     var6x = Math.floorMod(var7.getBlockZ() + var3, 16);
                  }

                  this.blockIterator = BlockUtil.iterateBoxCoords(new int[]{var1x, var2x, var3x}, new int[]{var4x, var5x, var6x});
                  this.currentBlockCoords = this.blockIterator.next();
                  return true;
               }
            }

            this.currentBlockCoords = null;
            return false;
         }
      };
   }

   public static boolean isTransparent(Block var0) {
      return isTransparent(var0.getType());
   }

   public static boolean isTransparent(Material var0) {
      return var0.isTransparent() || var0.name().equals("LIGHT");
   }

   private static Iterator<int[]> iterateBoxCoords(final int[] var0, final int[] var1) {
      return new Iterator<int[]>() {
         public final int[] currentCoords = (int[])var0.clone();
         public boolean hasMore = true;
         public boolean computedNext = true;

         @Override
         public boolean hasNext() {
            return this.advance();
         }

         public int[] nextCoords() {
            if (!this.advance()) {
               throw new NoSuchElementException();
            }

            this.computedNext = false;
            return (int[])this.currentCoords.clone();
         }

         @Override
         public int[] next() {
            return this.nextCoords();
         }

         private boolean advance() {
            if (this.computedNext) {
               return this.hasMore;
            }

            this.computedNext = true;

            for (int var1x = 0; var1x < this.currentCoords.length; var1x++) {
               if (++this.currentCoords[var1x] <= var1[var1x]) {
                  return this.hasMore = true;
               }

               this.currentCoords[var1x] = var0[var1x];
            }

            return this.hasMore = false;
         }
      };
   }
}
