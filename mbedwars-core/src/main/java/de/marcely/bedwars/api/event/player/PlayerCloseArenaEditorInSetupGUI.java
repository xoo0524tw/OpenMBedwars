package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerCloseArenaEditorInSetupGUI extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final RemoteArena arena;

   public PlayerCloseArenaEditorInSetupGUI(Player var1, RemoteArena var2) {
      super(var1);
      this.arena = var2;
   }

   @Nullable
   public Arena getArena() {
      return this.arena.getLocal();
   }

   public RemoteArena getRemoteArena() {
      return this.arena;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }
}
