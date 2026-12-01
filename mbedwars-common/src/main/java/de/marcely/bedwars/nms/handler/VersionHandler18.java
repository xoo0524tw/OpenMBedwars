package de.marcely.bedwars.nms.handler;

import de.marcely.bedwars.annotation.DontObfuscate.b;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;

public abstract class VersionHandler18 extends VersionHandler17 {
   public VersionHandler18(int var1) {
      super(var1);
   }

   public abstract Class<? extends BlockState> getBlockStateType(Material var1);

   @Override
   public ChunkGenerator createVoidChunkGenerator() {
      return new VersionHandler18.VoidChunkGenerator();
   }

   @b
   public static class VoidChunkGenerator extends ChunkGenerator {
      private VoidChunkGenerator() {
      }

      public List<BlockPopulator> getDefaultPopulators(World var1) {
         return Collections.emptyList();
      }

      public boolean canSpawn(World var1, int var2, int var3) {
         return true;
      }

      public Location getFixedSpawnLocation(World var1, Random var2) {
         return new Location(var1, 0.0, 100.0, 0.0);
      }
   }
}
