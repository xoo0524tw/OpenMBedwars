package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaVotingHandler;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerArenaVoteEvent extends PlayerEvent implements ArenaEvent, Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final Arena oldChoice;
   private final Arena newChoice;
   private boolean cancelled;

   public PlayerArenaVoteEvent(Player var1, Arena var2, @Nullable Arena var3, @Nullable Arena var4) {
      super(var1);
      this.arena = var2;
      this.oldChoice = var3;
      this.newChoice = var4;
   }

   public ArenaVotingHandler getVoting() {
      return this.arena.getVoting();
   }

   @Nullable
   public Arena getOldChoice() {
      return this.oldChoice;
   }

   @Nullable
   public Arena getNewChoice() {
      return this.newChoice;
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
