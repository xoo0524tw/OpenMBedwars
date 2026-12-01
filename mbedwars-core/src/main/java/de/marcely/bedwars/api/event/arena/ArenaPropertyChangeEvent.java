package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ArenaPropertyChangeEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final ArenaPropertyChangeEvent.Property property;

   public ArenaPropertyChangeEvent(Arena var1, ArenaPropertyChangeEvent.Property var2) {
      this.arena = var1;
      this.property = var2;
   }

   public Arena getArena() {
      return this.arena;
   }

   public ArenaPropertyChangeEvent.Property getProperty() {
      return this.property;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   public enum Property {
      REGENERATION_TYPE,
      PLAYERS_PER_TEAM,
      MIN_PLAYERS,
      MAX_PLAYERS,
      ENABLED_TEAMS,
      AUTHORS,
      ICON,
      CUSTOM_NAME,
      CUSTOM_NAME_ACTIVATION_STATE,
      WEATHER_TYPE,
      TIME_TYPE,
      GAME_WORLD_NAME,
      CUSTOM_MODE,
      API_CUSTOM;
   }
}
