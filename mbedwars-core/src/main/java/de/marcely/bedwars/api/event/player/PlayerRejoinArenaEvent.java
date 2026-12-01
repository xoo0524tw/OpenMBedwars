package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.QuitPlayerMemory;
import de.marcely.bedwars.api.arena.RejoinPlayerCause;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.Set;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerRejoinArenaEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final RejoinPlayerCause cause;
   private final Set<RejoinPlayerIssue> issues;
   private final QuitPlayerMemory memory;

   public PlayerRejoinArenaEvent(Player var1, Arena var2, RejoinPlayerCause var3, @Nullable QuitPlayerMemory var4, Set<RejoinPlayerIssue> var5) {
      super(var1);
      this.arena = var2;
      this.cause = var3;
      this.memory = var4;
      this.issues = var5;
   }

   public RejoinPlayerCause getCause() {
      return this.cause;
   }

   @Nullable
   public QuitPlayerMemory getMemory() {
      return this.memory;
   }

   public boolean hasIssues() {
      return !this.issues.isEmpty();
   }

   public Set<RejoinPlayerIssue> getIssues() {
      return this.issues;
   }

   public boolean addIssue(RejoinPlayerIssue var1) {
      Validate.notNull(var1, "issue");
      return this.issues.add(var1);
   }

   public boolean removeIssue(RejoinPlayerIssue var1) {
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
