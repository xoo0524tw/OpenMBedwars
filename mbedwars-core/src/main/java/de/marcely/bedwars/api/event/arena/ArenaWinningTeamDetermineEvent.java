package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ArenaWinningTeamDetermineEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private Team winningTeam;

   public ArenaWinningTeamDetermineEvent(Arena var1, @Nullable Team var2) {
      this.arena = var1;
      this.winningTeam = var2;
   }

   public boolean isTie() {
      return this.winningTeam == null;
   }

   public void setTie() {
      this.winningTeam = null;
   }

   public void setWinningTeam(Team var1) {
      Validate.notNull(var1, "team");
      this.winningTeam = var1;
   }

   @Nullable
   public Team getWinningTeam() {
      return this.winningTeam;
   }

   public Arena getArena() {
      return this.arena;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
