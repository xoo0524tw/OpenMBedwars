package de.marcely.bedwars.api.event.remote;

import de.marcely.bedwars.api.arena.AddPlayerIssue;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RemotePlayerPreJoinLocalArenaEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final RemotePlayer player;
   private final Arena arena;
   private AddPlayerIssue issue;

   public RemotePlayerPreJoinLocalArenaEvent(RemotePlayer var1, Arena var2) {
      super(true);
      this.player = var1;
      this.arena = var2;
   }

   public RemotePlayer getPlayer() {
      return this.player;
   }

   public Arena getArena() {
      return this.arena;
   }

   public void setIssue(@Nullable AddPlayerIssue var1) {
      this.issue = var1;
   }

   @Nullable
   public AddPlayerIssue getIssue() {
      return this.issue;
   }

   public boolean hasIssue() {
      return this.issue != null;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
