package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.tools.location.ImmutableLocation;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerAddBedEvent extends PlayerEvent implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final Team team;
   private final ImmutableLocation location;
   private boolean cancelled = false;

   public PlayerAddBedEvent(Player var1, Arena var2, Team var3, Location var4) {
      super(var1);
      this.arena = var2;
      this.team = var3;
      this.location = new ImmutableLocation(var4);
   }

   public Team getTeam() {
      return this.team;
   }

   public ImmutableLocation getLocation() {
      return this.location;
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
}
