package de.marcely.bedwars.api.world;

import de.marcely.bedwars.api.world.block.BlockType;
import de.marcely.bedwars.api.world.block.SpecialBlock;
import de.marcely.bedwars.api.world.hologram.HologramControllerType;
import de.marcely.bedwars.api.world.hologram.HologramEntity;
import de.marcely.bedwars.api.world.hologram.HologramSkinType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.location.XYZ;
import java.util.Collection;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;

public interface WorldStorage {
   World asBukkit();

   @Nullable
   SpecialBlock getBlock(int var1, int var2, int var3);

   @Nullable
   default SpecialBlock getBlock(Location var1) {
      if (var1.getWorld() != null && var1.getWorld() == this.asBukkit()) {
         return this.getBlock(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ());
      } else {
         throw new IllegalArgumentException("World mismatch");
      }
   }

   @Nullable
   default SpecialBlock getBlock(XYZ var1) {
      return this.getBlock(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ());
   }

   @Nullable
   default SpecialBlock getBlock(Block var1) {
      return this.getBlock(var1.getX(), var1.getY(), var1.getZ());
   }

   Collection<SpecialBlock> getBlocks();

   Collection<SpecialBlock> getBlocks(BlockType var1);

   int getBlocksAmount();

   @Nullable
   SpecialBlock addBlock(BlockType var1, int var2, int var3, int var4);

   @Nullable
   default SpecialBlock addBlock(BlockType var1, Location var2) {
      if (var2.getWorld() != null && var2.getWorld() == this.asBukkit()) {
         return this.addBlock(var1, var2.getBlockX(), var2.getBlockY(), var2.getBlockZ());
      } else {
         throw new IllegalArgumentException("World mismatch");
      }
   }

   @Nullable
   default SpecialBlock addBlock(BlockType var1, XYZ var2) {
      return this.addBlock(var1, var2.getBlockX(), var2.getBlockY(), var2.getBlockZ());
   }

   @Nullable
   default SpecialBlock addBlock(BlockType var1, Block var2) {
      return this.addBlock(var1, var2.getX(), var2.getY(), var2.getZ());
   }

   Collection<HologramEntity> getHolograms();

   int getHologramsAmount();

   HologramEntity[] getHolograms(HologramSkinType var1);

   HologramEntity[] getHolograms(HologramControllerType var1);

   Collection<HologramEntity> getNearbyHolograms(Location var1, double var2);

   HologramEntity spawnHologram(HologramSkinType var1, Location var2);

   HologramEntity spawnHologram(HologramControllerType var1, Location var2);
}
