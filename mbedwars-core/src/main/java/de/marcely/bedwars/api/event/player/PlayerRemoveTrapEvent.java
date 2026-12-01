package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.upgrade.QueuedTrap;
import de.marcely.bedwars.api.game.upgrade.UpgradeState;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerRemoveTrapEvent extends PlayerEvent implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final UpgradeState upgradeState;
   private final QueuedTrap trap;
   private boolean cancelled = false;

   public PlayerRemoveTrapEvent(Player var1, Arena var2, UpgradeState var3, QueuedTrap var4) {
      super(var1);
      this.arena = var2;
      this.upgradeState = var3;
      this.trap = var4;
   }

   public UpgradeState getUpgradeState() {
      return this.upgradeState;
   }

   public QueuedTrap getTrap() {
      return this.trap;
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
