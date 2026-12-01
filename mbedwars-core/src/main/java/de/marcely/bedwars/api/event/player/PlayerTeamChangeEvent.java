package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerTeamChangeEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final Team oldTeam;
   private final Team newTeam;

   public PlayerTeamChangeEvent(Player var1, Arena var2, Team var3, Team var4) {
      super(var1);
      this.arena = var2;
      this.oldTeam = var3;
      this.newTeam = var4;
   }

   @Nullable
   public Team getOldTeam() {
      return this.oldTeam;
   }

   @Nullable
   public Team getNewTeam() {
      return this.newTeam;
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
