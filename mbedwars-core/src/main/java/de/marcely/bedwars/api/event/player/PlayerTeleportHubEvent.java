package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerTeleportHubEvent extends PlayerEvent implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final boolean declineServerMovement;
   private Consumer<Runnable> customImplementationCallback;
   private boolean cancelled = false;

   public PlayerTeleportHubEvent(Player var1, boolean var2) {
      super(var1);
      this.declineServerMovement = var2;
   }

   public boolean isDecliningServerMovement() {
      return this.declineServerMovement;
   }

   public void setCustomImplementationCallback(@Nullable Consumer<Runnable> var1) {
      this.customImplementationCallback = var1;
   }

   @Nullable
   public Consumer<Runnable> getCustomImplementationCallback() {
      return this.customImplementationCallback;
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
