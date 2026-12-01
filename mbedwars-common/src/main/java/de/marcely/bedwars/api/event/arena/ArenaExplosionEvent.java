package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.List;
import java.util.UUID;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ArenaExplosionEvent extends Event implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final Object explosive;
   private final Location locCenter;
   private final float yield;
   private final UUID creatorUUID;
   private final List<ArenaExplosionEvent.BlockFilter> filters;
   private boolean cancelled = false;

   public ArenaExplosionEvent(Arena var1, Object var2, Location var3, float var4, @Nullable UUID var5, List<ArenaExplosionEvent.BlockFilter> var6) {
      this.arena = var1;
      this.explosive = var2;
      this.locCenter = var3;
      this.yield = var4;
      this.filters = var6;
      this.creatorUUID = var5;
   }

   public Object getExplosive() {
      return this.explosive;
   }

   public boolean isExplosiveFireball() {
      return this.explosive instanceof Fireball;
   }

   public boolean isExplosiveTNT() {
      if (this.explosive instanceof TNTPrimed) {
         return true;
      } else if (this.explosive instanceof Block) {
         Block var1 = (Block)this.explosive;
         return var1.getType() == Material.TNT;
      } else {
         return false;
      }
   }

   public Location getCenterLocation() {
      return this.locCenter;
   }

   public float getYield() {
      return this.yield;
   }

   @Nullable
   public UUID getCreatorUUID() {
      return this.creatorUUID;
   }

   public List<ArenaExplosionEvent.BlockFilter> getFilters() {
      return this.filters;
   }

   public void addFilterAsLast(ArenaExplosionEvent.BlockFilter var1) {
      Validate.notNull(var1, "filter");
      Validate.isTrue(var1 != ArenaExplosionEvent.BlockFilter.ALL, "Use #addFilterAsFirst for ALL filter");
      this.filters.add(var1);
   }

   public void addFilterAsFirst(ArenaExplosionEvent.BlockFilter var1) {
      Validate.notNull(var1, "filter");
      if (this.hasKeepAllFilter()) {
         if (var1 != ArenaExplosionEvent.BlockFilter.ALL) {
            this.filters.add(1, var1);
         }
      } else {
         this.filters.add(0, var1);
      }
   }

   public boolean hasKeepAllFilter() {
      return !this.filters.isEmpty() && this.filters.get(0) == ArenaExplosionEvent.BlockFilter.ALL;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   @Generated
   public Arena getArena() {
      return this.arena;
   }

   @Generated
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Generated
   public void setCancelled(boolean var1) {
      this.cancelled = var1;
   }

   public interface BlockFilter {
      ArenaExplosionEvent.BlockFilter ALL = BedwarsAPILayer.INSTANCE.constructBlockFilter("ALL");
      ArenaExplosionEvent.BlockFilter BEDS = BedwarsAPILayer.INSTANCE.constructBlockFilter("BEDS");
      ArenaExplosionEvent.BlockFilter BLACKLIST_MATERIAL = BedwarsAPILayer.INSTANCE.constructBlockFilter("BLACKLIST_MATERIAL");
      ArenaExplosionEvent.BlockFilter NON_PLAYER_PLACED = BedwarsAPILayer.INSTANCE.constructBlockFilter("NON_PLAYER_PLACED");
      ArenaExplosionEvent.BlockFilter TRAPS = BedwarsAPILayer.INSTANCE.constructBlockFilter("TRAPS");
      ArenaExplosionEvent.BlockFilter BLOCKED_RAY = BedwarsAPILayer.INSTANCE.constructBlockFilter("BLOCKED_RAY");

      boolean isUnaffected(ArenaExplosionEvent var1, Block var2);
   }
}
