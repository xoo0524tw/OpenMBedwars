package de.marcely.bedwars.nms.handler;

import de.marcely.bedwars.annotation.DontObfuscate.b;
import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.ChunkGenerator.BiomeGrid;
import org.bukkit.generator.ChunkGenerator.ChunkData;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.BoundingBox;
import de.marcely.bedwars.util.RectBox;

public abstract class VersionHandler13 extends VersionHandler12 {
   public VersionHandler13(int var1) {
      super(var1);
   }

   public void copyGameRules(World var1, World var2) {
      for (GameRule var6 : GameRule.values()) {
         this.copyGameRule(var6, var1, var2);
      }
   }

   protected <T> void copyGameRule(GameRule<T> var1, World var2, World var3) {
      try {
         T var4 = var2.getGameRuleValue(var1);
         if (var4 != null) {
            var3.setGameRule(var1, var4);
         }
      } catch (IllegalArgumentException var5) {
      }
   }

   public BlockData getBlockData(Block var1) {
      return var1.getBlockData();
   }

   public void setBlockData(Block var1, BlockData var2, boolean var3) {
      var1.setBlockData(var2, var3);
   }

   public BlockData createBlockData(String var1) {
      try {
         return Bukkit.getServer().createBlockData(var1);
      } catch (IllegalArgumentException var3) {
         return null;
      }
   }

   public BlockData createBlockData(Material var1) {
      return Bukkit.getServer().createBlockData(var1);
   }

   public BlockData createBlockData(Material var1, String var2) {
      return Bukkit.getServer().createBlockData(var1, var2);
   }

   public abstract void setBedBlock(Block var1, BlockFace var2, boolean var3);

   public abstract Material fromLegacyMaterial(Material var1, byte var2);

   public abstract String getBlockKey(BlockData var1);

   public abstract void resetSpectatorTarget(Player var1);

   @Override
   public ChunkGenerator createVoidChunkGenerator() {
      return new VersionHandler13.VoidChunkGenerator();
   }

   @Override
   public ItemStack setSpawnEggType(ItemStack var1, EntityType var2) {
      try {
         var1.setType(Material.valueOf(var2.name() + "_SPAWN_EGG"));
      } catch (IllegalArgumentException var4) {
         var1.setType(Material.SHEEP_SPAWN_EGG);
      }

      return var1;
   }

   @Override
   public EntityType getSpawnEggType(ItemStack var1) {
      return Helper.get().getEntityTypeByName(var1.getType().name().replace("_SPAWN_EGG", ""));
   }

   @Override
   public void hidePlayer(Player var1, Player var2) {
      JavaPlugin var3 = BedwarsAPI.getPlugin();
      if (var3.isEnabled()) {
         var1.hidePlayer(var3, var2);
      }
   }

   @Override
   public void showPlayer(Player var1, Player var2) {
      JavaPlugin var3 = BedwarsAPI.getPlugin();
      if (var3.isEnabled()) {
         var1.showPlayer(var3, var2);
      }
   }

   @Nullable
   @Override
   public RectBox getBlockBoundingBox(Block var1) {
      BoundingBox var2 = var1.getBoundingBox();
      return var2.getWidthX() == 0.0 && var2.getHeight() == 0.0 && var2.getWidthZ() == 0.0
         ? null
         : new RectBox(var2.getMinX(), var2.getMinY(), var2.getMinZ(), var2.getMaxX(), var2.getMaxY(), var2.getMaxZ());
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

      public ChunkData generateChunkData(World var1, Random var2, int var3, int var4, BiomeGrid var5) {
         return this.createChunkData(var1);
      }
   }
}
