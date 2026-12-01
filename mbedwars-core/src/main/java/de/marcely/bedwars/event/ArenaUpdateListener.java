package de.marcely.bedwars.event;

import de.marcely.bedwars.api.event.remote.RemoteArenaPropertiesChangeEvent.Property;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.arena.Arena;

public interface ArenaUpdateListener {
   void onUpdate(Arena var1, ArenaUpdateListener.UpdateType var2);

   default void onRemoteUpdate(RemoteArena var1, ArenaUpdateListener.UpdateType var2) {
   }

   enum UpdateType {
      ADD,
      REMOVE,
      PLAYER_ADD,
      PLAYER_REMOVE,
      STATUS,
      ICON,
      RENAME,
      TEAMS_CHANGE,
      TEAM_SPAWN_SET,
      TOGGLE_SPAWNERS_VISIBILITY,
      GAME_AREA,
      LOBBY,
      ISSUES,
      API_CUSTOM;

      @Nullable
      public static ArenaUpdateListener.UpdateType fromRemoteProperty(Property var0) {
         switch (var0) {
            case STATUS:
               return STATUS;
            case ICON:
               return ICON;
            case NAME:
               return RENAME;
            case ENABLED_TEAMS:
               return TEAMS_CHANGE;
            case GAME_WORLD_NAME:
               return GAME_AREA;
            case ISSUES:
               return ISSUES;
            case API_CUSTOM:
               return API_CUSTOM;
            default:
               return null;
         }
      }
   }
}
