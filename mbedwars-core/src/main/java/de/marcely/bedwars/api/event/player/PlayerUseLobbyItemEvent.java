package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.game.lobby.LobbyItem;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;

public class PlayerUseLobbyItemEvent extends PlayerEvent implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final LobbyItem lobbyItem;
   private final Arena arena;
   private final ItemStack item;
   private boolean cancelled = false;

   public PlayerUseLobbyItemEvent(Player var1, LobbyItem var2, Arena var3, ItemStack var4) {
      super(var1);
      this.lobbyItem = var2;
      this.arena = var3;
      this.item = var4;
   }

   public LobbyItem getLobbyItem() {
      return this.lobbyItem;
   }

   public ItemStack getItem() {
      return this.item;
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
