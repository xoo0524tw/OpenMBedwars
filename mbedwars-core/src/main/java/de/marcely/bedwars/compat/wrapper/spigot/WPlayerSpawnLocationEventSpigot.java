package de.marcely.bedwars.compat.wrapper.spigot;

import de.marcely.bedwars.tools.PlayerSpawnLocationEventWrapper;
import java.util.UUID;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;
import de.marcely.bedwars.compat.wrapper.WAbstractEventListener;

public final class WPlayerSpawnLocationEventSpigot extends WAbstractEventListener<PlayerSpawnLocationEventWrapper> {
   public WPlayerSpawnLocationEventSpigot(Consumer<PlayerSpawnLocationEventWrapper> var1, Plugin var2, EventPriority var3) {
      super(var1, var2, var3);
   }

   @Override
   protected boolean isTargetEvent(Event var1) {
      return var1 instanceof PlayerSpawnLocationEvent;
   }

   protected PlayerSpawnLocationEventWrapper wrapSpawnLocationEvent(Event var1) {
      return new WPlayerSpawnLocationEventSpigot.WrappedEvent((PlayerSpawnLocationEvent)var1);
   }

   @Override
   protected PlayerSpawnLocationEventWrapper wrapEvent(Event var1) {
      return this.wrapSpawnLocationEvent(var1);
   }

   @Override
   protected HandlerList getHandlerList() {
      return PlayerSpawnLocationEvent.getHandlerList();
   }

   public static class WrappedEvent implements PlayerSpawnLocationEventWrapper {
      private final PlayerSpawnLocationEvent event;

      public boolean isAsync() {
         return false;
      }

      public UUID getPlayerUUID() {
         return this.event.getPlayer().getUniqueId();
      }

      public String getPlayerName() {
         return this.event.getPlayer().getName();
      }

      public Location getSpawnLocation() {
         return this.event.getSpawnLocation();
      }

      public void setSpawnLocation(Location var1) {
         this.event.setSpawnLocation(var1);
      }

      public void sendMessage(String var1) {
         this.event.getPlayer().sendMessage(var1);
      }

      @Generated
      public WrappedEvent(PlayerSpawnLocationEvent var1) {
         this.event = var1;
      }
   }
}
