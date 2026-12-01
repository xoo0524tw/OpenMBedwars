package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.player.PlayerProperties;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PlayerPropertyChangeEvent extends Event implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final PlayerProperties playerProperties;
   private final boolean fromRemote;
   private final String key;
   private final String oldValue;
   private String newValue;
   private boolean cancelled = false;

   public PlayerPropertyChangeEvent(PlayerProperties var1, boolean var2, boolean var3, String var4, String var5, String var6) {
      super(var3);
      this.playerProperties = var1;
      this.fromRemote = var2;
      this.key = var4;
      this.oldValue = var5;
      this.newValue = var6;
   }

   public PlayerProperties getProperties() {
      return this.playerProperties;
   }

   public boolean isFromRemoteServer() {
      return this.fromRemote;
   }

   public String getKey() {
      return this.key;
   }

   @Nullable
   public String getOldValue() {
      return this.oldValue;
   }

   @Nullable
   public String getNewValue() {
      return this.newValue;
   }

   public void setNewValue(@Nullable String var1) {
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
