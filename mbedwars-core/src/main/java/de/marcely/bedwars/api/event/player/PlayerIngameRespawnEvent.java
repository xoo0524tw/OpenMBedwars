package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerIngameRespawnEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private boolean givingItems;
   private boolean givingEffects;
   private Location spawnLocation;

   public PlayerIngameRespawnEvent(Player var1, Arena var2, boolean var3, boolean var4, Location var5) {
      super(var1);
      this.givingItems = var3;
      this.givingEffects = var4;
      this.arena = var2;
      this.spawnLocation = var5;
   }

   public boolean isGivingItems() {
      return this.givingItems;
   }

   public boolean isGivingEffects() {
      return this.givingEffects;
   }

   public void setGivingItems(boolean var1) {
      this.givingItems = var1;
   }

   public void setGivingEffects(boolean var1) {
      this.givingEffects = var1;
   }

   public Location getSpawnLocation() {
      return this.spawnLocation;
   }

   public void setSpawnLocation(Location var1) {
      Validate.notNull(var1, "spawnLocation");
      this.spawnLocation = var1;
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
