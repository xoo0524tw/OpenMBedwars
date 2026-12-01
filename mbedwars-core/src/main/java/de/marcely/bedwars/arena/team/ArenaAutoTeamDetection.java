package de.marcely.bedwars.arena.team;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.material.MaterialDye;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.util.BlockUtil;
import de.marcely.bedwars.util.FastUtil;

public final class ArenaAutoTeamDetection {
   private static final byte MAX_TICK_TIME_MS = 10;
   private static final short SCAN_RADIUS_HORIZONTAL = 400;
   private static final byte SCAN_HEIGHT = 112;
   private final Location originLocation;
   private final Consumer<Set<Team>> callback;
   private long startTimeMs;
   private BukkitTask scanTask;
   private Iterator<Block> blockIterator;
   private Map<DyeColor, ArenaAutoTeamDetection.TeamProgress> teamProgressMap = new EnumMap<>(DyeColor.class);

   public ArenaAutoTeamDetection(Location var1, Consumer<Set<Team>> var2) {
      this.originLocation = var1.clone();
      this.callback = var2;
   }

   public void run() {
      if (this.scanTask == null) {
         World var1 = this.originLocation.getWorld();
         this.originLocation.setX(this.originLocation.getBlockX() - 200);
         this.originLocation.setY(this.originLocation.getY() - 56.0);
         this.originLocation.setZ(this.originLocation.getBlockZ() - 200);
         this.blockIterator = BlockUtil.iterateNonEmptyBlocks(this.originLocation, 400, 112, 400);
         this.startTimeMs = System.currentTimeMillis();
         this.scanTask = Bukkit.getScheduler().runTaskTimer(MBedwars.instance, () -> {
            try {
               this.tickScan();
            } catch (Exception var2) {
               var2.printStackTrace();
               this.cancel();
            }
         }, 1L, 1L);
      }
   }

   public void cancel() {
      if (this.scanTask != null) {
         this.scanTask.cancel();
         this.scanTask = null;
         this.blockIterator = null;
         this.teamProgressMap.clear();
      }
   }

   public boolean hasStarted() {
      return this.startTimeMs > 0L;
   }

   private void tickScan() {
      if (!BukkitUtil.isWorldLoaded(this.originLocation.getWorld())) {
         this.cancel();
      } else {
         long var1 = System.currentTimeMillis();
         if (var1 - this.startTimeMs >= 15000L) {
            this.cancel();
         } else {
            int var3 = Version.getInfo().getMajorVersion();

            while (this.blockIterator.hasNext()) {
               Block var4 = this.blockIterator.next();
               MaterialDye var5 = MaterialDye.fromBlock(var4);
               if (var5 != null && var5.getColor() != null) {
                  ArenaAutoTeamDetection.TeamProgress var6 = this.teamProgressMap.computeIfAbsent(var5.getColor(), var1x -> {
                     Team var2 = findTeamByDyeColor(var5.getColor());
                     return var2 == null ? null : new ArenaAutoTeamDetection.TeamProgress(var2);
                  });
                  if (var6 != null) {
                     if (var3 >= 13 && MaterialUtil.isBed(var4.getType(), true)) {
                        var6.Xa++;
                     } else {
                        var6.regularBlocksCount++;
                     }

                     if (System.currentTimeMillis() - var1 >= 10L) {
                        return;
                     }
                  }
               }
            }

            this.finishScan();
            this.cancel();
         }
      }
   }

   private void finishScan() {
      Set var1 = this.teamProgressMap.values().stream().filter(var0 -> var0.Xa >= 1).map(var0 -> var0.team).collect(FastUtil.toSetCollector());
      if (var1.size() >= 2) {
         this.callback.accept(var1);
      } else {
         Set var2 = this.teamProgressMap.values().stream().filter(var0 -> var0.regularBlocksCount >= 15).map(var0 -> var0.team).collect(FastUtil.toSetCollector());
         if (var2.size() >= 2 && var2.size() <= 8) {
            this.callback.accept(var2);
         }
      }
   }

   @Nullable
   private static Team findTeamByDyeColor(DyeColor var0) {
      for (Team var4 : Team.VALUES) {
         if (var4.getDyeColor() == var0) {
            return var4;
         }
      }

      return null;
   }

   public static final class TeamProgress {
      public final Team team;
      public int regularBlocksCount;
      public int Xa;

      @Generated
      public TeamProgress(Team var1) {
         this.team = var1;
      }

      @Generated
      @Override
      public String toString() {
         return "ArenaAutoTeamDetection.TeamProgress(team=" + this.team + ", regularBlocksCount=" + this.regularBlocksCount + ", bedBlocksCount=" + this.Xa + ")";
      }
   }
}
