package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.player.PlayerStats;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PlayerStatChangeEvent extends Event implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final PlayerStats playerStats;
   private final boolean fromRemote;
   private final String key;
   private final Number oldValue;
   private Number newValue;
   private boolean cancelled = false;

   public PlayerStatChangeEvent(PlayerStats var1, boolean var2, boolean var3, String var4, Number var5, Number var6) {
      super(var3);
      this.playerStats = var1;
      this.fromRemote = var2;
      this.key = var4;
      this.oldValue = var5;
      this.newValue = var6;
   }

   public PlayerStats getStats() {
      return this.playerStats;
   }

   public boolean isFromRemoteServer() {
      return this.fromRemote;
   }

   public String getKey() {
      return this.key;
   }

   public Number getOldValue() {
      return this.oldValue;
   }

   public Number getNewValue() {
      return this.newValue;
   }

   public void setNewValue(Number var1) {
      Validate.notNull(var1, "number");
      this.newValue = var1;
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
}
