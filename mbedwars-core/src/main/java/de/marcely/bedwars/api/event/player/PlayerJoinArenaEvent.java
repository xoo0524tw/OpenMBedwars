package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.AddPlayerCause;
import de.marcely.bedwars.api.arena.AddPlayerIssue;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.Set;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerJoinArenaEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final AddPlayerCause cause;
   private Team team;
   private Set<AddPlayerIssue> issues;

   public PlayerJoinArenaEvent(Player var1, Arena var2, AddPlayerCause var3, Team var4, Set<AddPlayerIssue> var5) {
      super(var1);
      this.arena = var2;
      this.cause = var3;
      this.team = var4;
      this.issues = var5;
   }

   public AddPlayerCause getCause() {
      return this.cause;
   }

   @Nullable
   public Team getTeam() {
      return this.team;
   }

   public void setTeam(@Nullable Team var1) {
      this.team = var1;
   }

   public boolean hasIssues() {
      return !this.issues.isEmpty();
   }

   public Set<AddPlayerIssue> getIssues() {
      return this.issues;
   }

   public boolean addIssue(AddPlayerIssue var1) {
      Validate.notNull(var1, "issue");
      return this.issues.add(var1);
   }

   public boolean removeIssue(AddPlayerIssue var1) {
      Validate.notNull(var1, "issue");
      return this.issues.remove(var1);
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
