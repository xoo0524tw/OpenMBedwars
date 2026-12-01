package de.marcely.bedwars.api.event.remote;

import de.marcely.bedwars.api.remote.RemoteArena;
import java.util.Set;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RemoteArenaPropertiesChangeEvent extends Event {
   private static final HandlerList HANDLERS = new HandlerList();
   private final RemoteArena arena;
   private final Set<RemoteArenaPropertiesChangeEvent.Property> properties;

   public RemoteArenaPropertiesChangeEvent(RemoteArena var1, Set<RemoteArenaPropertiesChangeEvent.Property> var2) {
      super(true);
      this.arena = var1;
      this.properties = var2;
   }

   public RemoteArena getArena() {
      return this.arena;
   }

   public Set<RemoteArenaPropertiesChangeEvent.Property> getProperties() {
      return this.properties;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   public enum Property {
      NAME,
      STATUS,
      PLAYERS_PER_TEAM,
      MIN_PLAYERS,
      MAX_PLAYERS,
      ENABLED_TEAMS,
      AUTHORS,
      ICON,
      REGENERATION_TYPE,
      ISSUES,
      GAME_WORLD_NAME,
      CUSTOM_MODE,
      API_CUSTOM;
   }
}
