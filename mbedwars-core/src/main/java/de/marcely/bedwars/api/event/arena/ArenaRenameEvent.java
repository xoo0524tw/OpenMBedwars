package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import lombok.Generated;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ArenaRenameEvent extends Event implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final String oldName;
   private final String newName;
   private boolean cancelled = false;

   public ArenaRenameEvent(Arena var1, String var2, String var3) {
      this.arena = var1;
      this.oldName = var2;
      this.newName = var3;
   }

   public Arena getArena() {
      return this.arena;
   }

   public String getOldName() {
      return this.oldName;
   }

   public String getNewName() {
      return this.newName;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   @Generated
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Generated
   public void setCancelled(boolean var1) {
      this.cancelled = var1;
   }
}
