package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.tools.Validate;
import java.util.Set;
import java.util.UUID;
import lombok.Generated;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class AsyncPlayerRejoinPullArenaEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final UUID playerUUID;
   private final Arena arena;
   private final String serverChannelName;
   private final Set<RejoinPlayerIssue> issues;

   public AsyncPlayerRejoinPullArenaEvent(UUID var1, Arena var2, String var3, Set<RejoinPlayerIssue> var4) {
      super(true);
      this.playerUUID = var1;
      this.arena = var2;
      this.serverChannelName = var3;
      this.issues = var4;
   }

   public UUID getPlayerUUID() {
      return this.playerUUID;
   }

   public String getServerChannelName() {
      return this.serverChannelName;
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
