package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.tools.Validate;
import java.util.List;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ArenaVotingPoolUpdateEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final int maxPoolSize;
   private final List<Arena> potentialPool;
   private List<Arena> pool;

   public ArenaVotingPoolUpdateEvent(Arena var1, int var2, List<Arena> var3, List<Arena> var4) {
      this.arena = var1;
      this.maxPoolSize = var2;
      this.potentialPool = var3;
      this.pool = var4;
   }

   public Arena getArena() {
      return this.arena;
   }

   public int getMaxPoolSize() {
      return this.maxPoolSize;
   }

   public List<Arena> getPotentialPool() {
      return this.potentialPool;
   }

   public List<Arena> getPool() {
      return this.pool;
   }

   public void setPool(List<Arena> var1) {
      Validate.notNull(var1, "pool");
      this.pool = var1;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
