package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ArenaStatusChangeEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final ArenaStatus before;
   private ArenaStatus newStatus;

   public ArenaStatusChangeEvent(Arena var1, ArenaStatus var2, ArenaStatus var3) {
      this.arena = var1;
      this.before = var2;
      this.newStatus = var3;
   }

   public ArenaStatus getOldStatus() {
      return this.before;
   }

   public ArenaStatus getNewStatus() {
      return this.newStatus;
   }

   public void setNewStatus(ArenaStatus var1) {
      Validate.notNull(var1, "status");
      this.newStatus = var1;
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
}
