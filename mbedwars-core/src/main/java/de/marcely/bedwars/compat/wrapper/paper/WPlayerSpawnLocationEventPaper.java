package de.marcely.bedwars.compat.wrapper.paper;

import de.marcely.bedwars.tools.PlayerSpawnLocationEventWrapper;
import io.papermc.paper.event.player.AsyncPlayerSpawnLocationEvent;
import java.util.UUID;
import java.util.function.Consumer;
import lombok.Generated;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Location;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.compat.wrapper.WAbstractEventListener;

public final class WPlayerSpawnLocationEventPaper extends WAbstractEventListener<PlayerSpawnLocationEventWrapper> {
   public WPlayerSpawnLocationEventPaper(Consumer<PlayerSpawnLocationEventWrapper> var1, Plugin var2, EventPriority var3) {
      super(var1, var2, var3);
   }

   @Override
   protected boolean isTargetEvent(Event var1) {
      return var1 instanceof AsyncPlayerSpawnLocationEvent;
   }

   protected PlayerSpawnLocationEventWrapper wrapSpawnLocationEvent(Event var1) {
      return new WPlayerSpawnLocationEventPaper.WrappedEvent((AsyncPlayerSpawnLocationEvent)var1);
   }

   @Override
   protected PlayerSpawnLocationEventWrapper wrapEvent(Event var1) {
      return this.wrapSpawnLocationEvent(var1);
   }

   @Override
   protected HandlerList getHandlerList() {
      return AsyncPlayerSpawnLocationEvent.getHandlerList();
   }

   public static class WrappedEvent implements PlayerSpawnLocationEventWrapper {
      private final AsyncPlayerSpawnLocationEvent event;

      public boolean isAsync() {
         return true;
      }

      public UUID getPlayerUUID() {
         return this.event.getConnection().getProfile().getId();
      }

      public String getPlayerName() {
         return this.event.getConnection().getProfile().getName();
      }

      public Location getSpawnLocation() {
         return this.event.getSpawnLocation();
      }

      public void setSpawnLocation(Location var1) {
         this.event.setSpawnLocation(var1);
      }

      public void sendMessage(String var1) {
         TextComponent var2 = LegacyComponentSerializer.legacyAmpersand().deserialize(var1);
         this.event.getConnection().getAudience().sendMessage(var2);
      }

      @Generated
      public WrappedEvent(AsyncPlayerSpawnLocationEvent var1) {
         this.event = var1;
      }
   }
}
