package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class TeamEliminateEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final Team team;
   private final Player causingPlayer;
   private final Player lastPlayer;
   private final boolean causesEnd;

   public TeamEliminateEvent(Arena var1, Team var2, Player var3, Player var4, boolean var5) {
      this.arena = var1;
      this.team = var2;
      this.causingPlayer = var3;
      this.lastPlayer = var4;
      this.causesEnd = var5;
   }

   public Team getTeam() {
      return this.team;
   }

   @Nullable
   public Player getCausingPlayer() {
      return this.causingPlayer;
   }

   @Nullable
   public Player getLastPlayer() {
      return this.lastPlayer;
   }

   public boolean causesEnd() {
      return this.causesEnd;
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
