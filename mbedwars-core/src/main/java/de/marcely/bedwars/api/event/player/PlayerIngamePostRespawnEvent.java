package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerIngamePostRespawnEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;

   public PlayerIngamePostRespawnEvent(Player var1, Arena var2) {
      super(var1);
      this.arena = var2;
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
