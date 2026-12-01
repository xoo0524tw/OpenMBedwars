package de.marcely.bedwars.nms.handler;

import de.marcely.bedwars.nms.Attribute.AttributeModifier.a_;
import de.marcely.bedwars.nms.Attribute.AttributeModifier.UuidModifier;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.function.BiConsumer;
import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.attribute.Attributable;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Bed;
import org.bukkit.block.data.type.Bed.Part;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.ChunkGenerator.BiomeGrid;
import org.bukkit.generator.ChunkGenerator.ChunkData;
import org.bukkit.plugin.Plugin;

public abstract class VersionHandler14 extends VersionHandler13 {
   public VersionHandler14(int var1) {
      super(var1);
   }

   public abstract boolean addChunkTicket(World var1, int var2, int var3, Plugin var4);

   public abstract boolean removeChunkTicket(World var1, int var2, int var3, Plugin var4);

   public NamespacedKey getKey(Object var1) {
      return ((Keyed)var1).getKey();
   }

   protected NamespacedKey getKey(Keyed var1) {
      return var1.getKey();
   }

   protected String getKeyAsLegacyName(Keyed var1) {
      return var1.getKey().getKey().replace('.', '_').toUpperCase();
   }

   @Override
   public boolean isWorldLoaded(Location var1) {
      try {
         World var2 = var1.getWorld();
         return var2 == null ? false : var2.equals(Bukkit.getWorld(var2.getUID()));
      } catch (Exception var3) {
         return false;
      }
   }

   @Override
   public ChunkGenerator createVoidChunkGenerator() {
      return new VersionHandler14.VoidChunkGenerator();
   }

   @Override
   public void setBedBlock(Block var1, BlockFace var2, boolean var3) {
      Bed var4 = (Bed)var1.getBlockData();
      var4.setFacing(var2);
      var4.setPart(var3 ? Part.HEAD : Part.FOOT);
      var1.setBlockData(var4, false);
   }

   @Override
   public void setFollowRange(Entity var1, double var2) {
      AttributeInstance var4 = ((Attributable)var1).getAttribute(this.getAttributeByName("GENERIC_FOLLOW_RANGE"));
      if (var4 != null) {
         var4.setBaseValue(var2);
      }
   }

   @Override
   public void setMovementSpeed(Entity var1, double var2) {
      AttributeInstance var4 = ((Attributable)var1).getAttribute(this.getAttributeByName("GENERIC_MOVEMENT_SPEED"));
      if (var4 != null) {
         var4.setBaseValue(var2);
      }
   }

   @Nullable
   protected Attribute getBukkitAttribute(NamespacedKey var1) {
      for (Attribute var5 : Attribute.values()) {
         if (this.getKey(var5).equals(var1)) {
            return var5;
         }
      }

      return null;
   }

   protected <T extends a_> void applyAttributes(Player var1, List<de.marcely.bedwars.nms.Attribute> var2, Class<T> var3, BiConsumer<T, AttributeInstance> var4) {
      if (!var2.isEmpty()) {
         for (de.marcely.bedwars.nms.Attribute var6 : var2) {
            NamespacedKey var7 = NamespacedKey.minecraft(var6.getName().replace("attribute.name.", ""));
            Attribute var8 = this.getBukkitAttribute(var7);
            if (var8 != null) {
               AttributeInstance var9 = var1.getAttribute(var8);
               if (var9 != null) {
                  var9.setBaseValue(var6.getBaseValue());
                  var9.getModifiers().forEach(var9::removeModifier);
                  var6.getModifiers(var3).forEachRemaining(var2x -> var4.accept(var2x, var9));
               }
            }
         }
      }
   }

   @Override
   public void setAttributes(Player var1, List<de.marcely.bedwars.nms.Attribute> var2) {
      this.applyAttributes(
         var1,
         var2,
         UuidModifier.class,
         (var0, var1x) -> {
            try {
               var1x.addModifier(
                  AttributeModifier.class
                     .getConstructor(UUID.class, String.class, double.class, Operation.class)
                     .newInstance(var0.getId(), var0.getName(), var0.getAmount(), Operation.valueOf(var0.getOperation().name()))
               );
            } catch (Exception var3) {
               throw new RuntimeException(var3);
            }
         }
      );
   }

   private Attribute getAttributeByName(String var1) {
      try {
         return (Attribute)Attribute.class.getMethod("valueOf", String.class).invoke(null, var1);
      } catch (Exception var3) {
         throw new RuntimeException(var3);
      }
   }

   @de.marcely.bedwars.annotation.DontObfuscate.b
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

      public boolean isParallelCapable() {
         return true;
      }
   }
}
