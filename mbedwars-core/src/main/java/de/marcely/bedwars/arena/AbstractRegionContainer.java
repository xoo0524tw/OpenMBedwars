package de.marcely.bedwars.arena;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Timer;
import java.util.TimerTask;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.scheduler.BukkitRunnable;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.regen.block.RBlock;
import de.marcely.bedwars.arena.regen.block.RBlockFetcher;
import de.marcely.bedwars.arena.regen.block.RBlockSession;
import de.marcely.bedwars.arena.regen.block.REntity;
import de.marcely.bedwars.arena.regen.region.RegionContainerReadData;
import de.marcely.bedwars.arena.regen.region.RegionContainerReadResult;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.util.BlockUtil;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;

public abstract class AbstractRegionContainer {
   private static final short MAX_TICK_DURATION_MS = 250;
   public static final byte FORMAT_VERSION = 4;
   private final byte formatVersion;
   private final Version minecraftVersion;
   private final Instant creationTime;
   private final int sizeX;
   private final int sizeY;
   private final int sizeZ;

   public void writeRegion(final ExpandedDataOutputStream var1, Location var2, final Runnable var3, final Consumer<Long> var4) {
      try {
         var1.writeByte(4);
         var1.writeString(this.minecraftVersion.name());
         var1.writeLong(this.creationTime.toEpochMilli());
         var1.writeInt(this.sizeX);
         var1.writeInt(this.sizeY);
         var1.writeInt(this.sizeZ);
         ArrayList<Entity> var5 = new ArrayList<>();
         int var6 = var2.getBlockX() >> 4;
         int var7 = var2.getBlockX() + this.sizeX >> 4;
         int var8 = var2.getBlockZ() >> 4;
         int var9 = var2.getBlockZ() + this.sizeZ >> 4;

         for (int var10 = var6; var10 <= var7; var10++) {
            for (int var11 = var8; var11 <= var9; var11++) {
               Chunk var12 = var2.getWorld().getChunkAt(var10, var11);

               for (Entity var16 : var12.getEntities()) {
                  EntityType var17 = var16.getType();
                  if (var17 != EntityType.PLAYER && var17 != EntityType.DROPPED_ITEM) {
                     Location var18 = var16.getLocation();
                     if (!(var18.getX() < var2.getX())
                        && !(var18.getX() > var2.getX() + this.sizeX)
                        && !(var18.getY() < var2.getY())
                        && !(var18.getY() > var2.getY() + this.sizeY)
                        && !(var18.getZ() < var2.getZ())
                        && !(var18.getZ() > var2.getZ() + this.sizeZ)) {
                        var5.add(var16);
                     }
                  }
               }
            }
         }

         var1.writeInt(var5.size());

         for (Entity var22 : var5) {
            REntity.write(var22, var1);
         }

         final Iterator var19 = BlockUtil.iterateBlocks(var2, this.sizeX, this.sizeY, this.sizeZ);
         final RBlockSession var20 = RBlockSession.forCurrentVersion();
         (new BukkitRunnable() {
            public final long totalBlocks = (long)AbstractRegionContainer.this.sizeX * AbstractRegionContainer.this.sizeY * AbstractRegionContainer.this.sizeZ;
            public long remainingBlocks = this.totalBlocks;
            public Timer etaTimer;

            public void run() {
               Runnable var1x = () -> {
                  this.cancel();
                  this.etaTimer.cancel();
                  var3.run();
               };

               try {
                  if (this.etaTimer == null) {
                     this.etaTimer = new Timer();
                     this.etaTimer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                           if (remainingBlocks > 50L) {
                              var4.accept(totalBlocks / (totalBlocks - remainingBlocks) * 500L);
                           }
                        }
                     }, 500L);
                  }

                  for (long var2x = System.currentTimeMillis(); System.currentTimeMillis() - var2x <= 250L; this.remainingBlocks--) {
                     if (!var19.hasNext()) {
                        var1.writeInt(Integer.MIN_VALUE);
                        var1x.run();
                        return;
                     }

                     Block var4x = (Block)var19.next();
                     RBlock.write(var4x, var1, var20);
                  }
               } catch (Throwable var5x) {
                  var5x.printStackTrace();
                  this.cancel();
               }
            }
         }).runTaskTimer(MBedwars.instance, 1L, 1L);
      } catch (Throwable var23) {
         throw sneakyThrow(var23);
      }
   }

   public static RegionContainerReadData readContainer(ExpandedDataInputStream var0, int var1, int var2) {
      try {
         byte var3 = var0.readByte();
         if (var3 < 0) {
            return RegionContainerReadData.ofError(RegionContainerReadResult.ERROR_VERSION_TOO_OLD);
         }

         if (var3 > 4) {
            return RegionContainerReadData.ofError(RegionContainerReadResult.ERROR_VERSION_TOO_NEW);
         }

         String var4 = var0.readString();
         Version var5 = Version.parse(var4);
         if (var5 != null && (var5.getVersion() < 13 || Version.getInfo().getMajorVersion() >= 13)) {
            long var6 = var0.readLong();
            int var8 = var0.readInt();
            int var9 = var0.readInt();
            int var10 = var0.readInt();
            int var11 = var0.readInt();
            if (var6 > 0L && var8 >= 0 && var9 >= 0 && var10 >= 0 && var11 >= 0) {
               ArrayList var12 = new ArrayList(var11);

               for (int var13 = 0; var13 < var11; var13++) {
                  try {
                     var12.add(REntity.read(var0, var5, var1, var2));
                  } catch (Exception var15) {
                     var15.printStackTrace();
                  }
               }

               AbstractRegionContainer.BlockStreamFetcher var16 = new AbstractRegionContainer.BlockStreamFetcher(var0, var5, var1, var2, var3);
               return RegionContainerReadData.ofSuccess(var4, var3, var12, var16, () -> {
                  try {
                     var0.close();
                  } catch (Exception var2x) {
                     var2x.printStackTrace();
                  }
               });
            } else {
               return RegionContainerReadData.ofError(RegionContainerReadResult.ERROR_CORRUPTED);
            }
         } else {
            return RegionContainerReadData.ofUnsupportedVersion(var4);
         }
      } catch (Throwable var17) {
         throw sneakyThrow(var17);
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneakyThrow(Throwable var0) throws E {
      throw (E)var0;
   }

   @Generated
   public AbstractRegionContainer(byte var1, Version var2, Instant var3, int var4, int var5, int var6) {
      this.formatVersion = var1;
      this.minecraftVersion = var2;
      this.creationTime = var3;
      this.sizeX = var4;
      this.sizeY = var5;
      this.sizeZ = var6;
   }

   @Generated
   public byte getFormatVersion() {
      return this.formatVersion;
   }

   @Generated
   public Version getMinecraftVersion() {
      return this.minecraftVersion;
   }

   @Generated
   public Instant getCreationTime() {
      return this.creationTime;
   }

   @Generated
   public int getSizeX() {
      return this.sizeX;
   }

   @Generated
   public int getSizeY() {
      return this.sizeY;
   }

   @Generated
   public int getSizeZ() {
      return this.sizeZ;
   }

   public static final class BlockStreamFetcher implements RBlockFetcher {
      private final ExpandedDataInputStream inputStream;
      private final RBlockSession session;

      public BlockStreamFetcher(ExpandedDataInputStream var1, Version var2, int var3, int var4, byte var5) {
         this.inputStream = var1;
         this.session = RBlockSession.of(var2, var3, var4, var5);
      }

      public boolean hasNextReady() {
         return false;
      }

      public RBlock fetchNextBlock() {
         try {
            RBlock var1 = RBlock.read(this.inputStream, this.session);
            if (var1 == null) {
               this.inputStream.close();
            }

            return var1;
         } catch (Exception var4) {
            try {
               this.inputStream.close();
            } catch (IOException var3) {
               var3.printStackTrace();
            }

            throw AbstractRegionContainer.sneakyThrow(var4);
         }
      }
   }
}
