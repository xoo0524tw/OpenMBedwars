package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.tools.gui.type.ChestGUI;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerOpenUIEvent extends PlayerEvent implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final ChestGUI gui;
   private final PlayerOpenUIEvent.UIType type;
   private boolean cancelled = false;

   public PlayerOpenUIEvent(Player var1, ChestGUI var2, PlayerOpenUIEvent.UIType var3) {
      super(var1);
      this.gui = var2;
      this.type = var3;
   }

   public ChestGUI getGUI() {
      return this.gui;
   }

   public PlayerOpenUIEvent.UIType getType() {
      return this.type;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   @Generated
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Generated
   public void setCancelled(boolean var1) {
      this.cancelled = var1;
   }

   public enum UIType {
      ACHIEVEMENTS,
      LOBBY_SELECT_TEAM,
      LOBBY_VOTE_ARENA,
      SPECTATOR_VIEW_PLAYERS;
   }
}
