package de.marcely.bedwars.arena;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.World;

public final class ArenasContainerRegionized {
   private final Map<String, ArenasContainerRegionized.WorldRegionEntry> worlds = new HashMap<>();

   @Nullable
   public Arena getArenaAt(Location var1) {
      return this.getArenaAt(var1.getWorld(), var1.getX(), var1.getY(), var1.getZ());
   }

   @Nullable
   public Arena getArenaAt(World var1, double var2, double var4, double var6) {
      ArenasContainerRegionized.WorldRegionEntry var8 = this.worlds.get(var1.getName());
      return var8 != null ? var8.findFirstAt(var2, var4, var6) : null;
   }

   public List<Arena> getArenasAt(Location var1) {
      return this.getArenasAt(var1.getWorld(), var1.getX(), var1.getY(), var1.getZ());
   }

   public List<Arena> getArenasAt(World var1, double var2, double var4, double var6) {
      ArenasContainerRegionized.WorldRegionEntry var8 = this.worlds.get(var1.getName());
      return var8 != null ? var8.findAllAt(var2, var4, var6) : Collections.emptyList();
   }

   public void addArena(Arena var1) {
      if (var1.getRegenerationType().isNormal()) {
         if (!var1.getGameWorldName().equals("%notdefined")) {
            this.addArenaToWorld(var1.getGameWorldName(), var1);
         }
      }
   }

   public void removeArena(Arena var1) {
      if (var1.getRegenerationType().isNormal()) {
         if (!var1.getGameWorldName().equals("%notdefined")) {
            this.removeArenaFromWorld(var1.getGameWorldName(), var1);
         }
      }
   }

   private void addArenaToWorld(String var1, Arena var2) {
      this.worlds.compute(var1, (var1x, var2x) -> var2x == null ? ArenasContainerRegionized.WorldRegionEntry.ofSingle(var2) : var2x.add(var2));
   }

   private void removeArenaFromWorld(String var1, Arena var2) {
      this.worlds.computeIfPresent(var1, (var1x, var2x) -> var2x.remove(var2));
   }

   @Generated
   public ArenasContainerRegionized() {
   }

   public static final class MultiArenaRegion implements ArenasContainerRegionized.WorldRegionEntry {
      public final List<Arena> arenas = new CopyOnWriteArrayList<>();

      public MultiArenaRegion(Arena... var1) {
         this.arenas.addAll(Arrays.asList(var1));
      }

      @Nullable
      @Override
      public Arena findFirstAt(double var1, double var3, double var5) {
         for (Arena var8 : this.arenas) {
            if (var8.isInside(var1, var3, var5)) {
               return var8;
            }
         }

         return null;
      }

      @Override
      public List<Arena> findAllAt(double var1, double var3, double var5) {
         return this.arenas.stream().filter(var6 -> var6.isInside(var1, var3, var5)).collect(Collectors.toList());
      }

      @Override
      public ArenasContainerRegionized.WorldRegionEntry add(Arena var1) {
         this.arenas.add(var1);
         return this;
      }

      @Override
      public ArenasContainerRegionized.WorldRegionEntry remove(Arena var1) {
         if (!this.arenas.remove(var1)) {
            return this;
         } else {
            return this.arenas.size() == 1 ? ArenasContainerRegionized.WorldRegionEntry.ofSingle(this.arenas.get(0)) : this;
         }
      }

      @Generated
      public MultiArenaRegion() {
      }
   }

   public static final class SingleBoundedArena implements ArenasContainerRegionized.WorldRegionEntry {
      public final Arena arena;

      @Nullable
      @Override
      public Arena findFirstAt(double var1, double var3, double var5) {
         return this.arena.isInside(var1, var3, var5) ? this.arena : null;
      }

      @Override
      public List<Arena> findAllAt(double var1, double var3, double var5) {
         return this.arena.isInside(var1, var3, var5) ? Collections.singletonList(this.arena) : Collections.emptyList();
      }

      @Override
      public ArenasContainerRegionized.WorldRegionEntry add(Arena var1) {
         return new ArenasContainerRegionized.MultiArenaRegion(this.arena, var1);
      }

      @Nullable
      @Override
      public ArenasContainerRegionized.WorldRegionEntry remove(Arena var1) {
         return this.arena == var1 ? null : this;
      }

      @Generated
      public SingleBoundedArena(Arena var1) {
         this.arena = var1;
      }
   }

   public static final class SingleWorldArena implements ArenasContainerRegionized.WorldRegionEntry {
      public final Arena arena;

      @Nullable
      @Override
      public Arena findFirstAt(double var1, double var3, double var5) {
         return this.arena;
      }

      @Override
      public List<Arena> findAllAt(double var1, double var3, double var5) {
         return Collections.singletonList(this.arena);
      }

      @Override
      public ArenasContainerRegionized.WorldRegionEntry add(Arena var1) {
         return new ArenasContainerRegionized.MultiArenaRegion(this.arena, var1);
      }

      @Nullable
      @Override
      public ArenasContainerRegionized.WorldRegionEntry remove(Arena var1) {
         return this.arena == var1 ? null : this;
      }

      @Generated
      public SingleWorldArena(Arena var1) {
         this.arena = var1;
      }
   }

   public interface WorldRegionEntry {
      @Nullable
      Arena findFirstAt(double var1, double var3, double var5);

      List<Arena> findAllAt(double var1, double var3, double var5);

      ArenasContainerRegionized.WorldRegionEntry add(Arena var1);

      @Nullable
      ArenasContainerRegionized.WorldRegionEntry remove(Arena var1);

      static ArenasContainerRegionized.WorldRegionEntry ofSingle(Arena var0) {
         switch (var0.getRegenerationType()) {
            case WORLD:
               return new ArenasContainerRegionized.SingleWorldArena(var0);
            case REGION:
               return new ArenasContainerRegionized.SingleBoundedArena(var0);
            default:
               throw new IllegalStateException();
         }
      }
   }
}
