package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.spawner.DropType;
import lombok.Generated;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerPickupDropEvent extends PlayerEvent implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final DropType dropType;
   private final Item item;
   private final boolean fromSpawner;
   private boolean cancelled = false;

   public PlayerPickupDropEvent(Player var1, Arena var2, DropType var3, Item var4, boolean var5) {
      super(var1);
      this.arena = var2;
      this.dropType = var3;
      this.item = var4;
      this.fromSpawner = var5;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public DropType getDropType() {
      return this.dropType;
   }

   public Item getItem() {
      return this.item;
   }

   public boolean isFromSpawner() {
      return this.fromSpawner;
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
