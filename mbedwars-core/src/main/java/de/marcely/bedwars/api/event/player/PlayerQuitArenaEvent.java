package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.KickReason;
import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerQuitArenaEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final KickReason reason;
   private final Team team;
   private final QuitPlayerMemory memory;
   private boolean hasLeaveMessage;

   public PlayerQuitArenaEvent(Player var1, Arena var2, KickReason var3, @Nullable Team var4, @Nullable QuitPlayerMemory var5, boolean var6) {
      super(var1);
      this.arena = var2;
      this.reason = var3;
      this.team = var4;
      this.memory = var5;
      this.hasLeaveMessage = var6;
   }

   public boolean hasLeaveMessage() {
      return this.hasLeaveMessage;
   }

   public void setHasLeaveMessage(boolean var1) {
      this.hasLeaveMessage = var1;
   }

   public KickReason getReason() {
      return this.reason;
   }

   @Nullable
   public Team getTeam() {
      return this.team;
   }

   @Nullable
   public QuitPlayerMemory getMemory() {
      return this.memory;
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
