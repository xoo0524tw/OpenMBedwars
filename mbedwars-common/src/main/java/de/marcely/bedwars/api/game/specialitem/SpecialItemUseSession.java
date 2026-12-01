package de.marcely.bedwars.api.game.specialitem;

import de.marcely.bedwars.api.event.player.PlayerStopSpecialItemEvent;
import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.Bukkit;

public abstract class SpecialItemUseSession {
   private PlayerUseSpecialItemEvent event;

   public SpecialItemUseSession(PlayerUseSpecialItemEvent var1) {
      this.event = var1;
   }

   protected abstract void handleStop();

   public boolean isStoppedWithPlayerQuit() {
      return true;
   }

   public final boolean isActive() {
      return this.event != null;
   }

   @Nullable
   public final PlayerUseSpecialItemEvent getEvent() {
      return this.event;
   }

   public final boolean stop() {
      if (!this.isActive()) {
         return false;
      }

      try {
         this.handleStop();
      } catch (Throwable var2) {
         var2.printStackTrace();
      }

      BedwarsAPILayer.INSTANCE.removeSpecialItemUseSession(this);
      Bukkit.getPluginManager().callEvent(new PlayerStopSpecialItemEvent(this.event, this));
      this.event = null;
      return true;
   }

   public final boolean takeItem() {
      if (!this.isActive()) {
         throw new IllegalStateException("The session isn't active anymore");
      } else {
         return BedwarsAPILayer.INSTANCE.takeItemSpecialItemUseSession(this);
      }
   }
}
