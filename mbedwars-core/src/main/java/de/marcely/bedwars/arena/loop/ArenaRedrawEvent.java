package de.marcely.bedwars.arena.loop;

import de.marcely.bedwars.event.ArenaUpdateListener.UpdateType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.EnumMap;
import java.util.Map;

public enum ArenaRedrawEvent {
   ADD,
   REMOVE,
   RENAME,
   UPDATE;

   private static final Map<UpdateType, ArenaRedrawEvent> BY_UPDATE_TYPE = new EnumMap<UpdateType, ArenaRedrawEvent>(UpdateType.class) {
      {
         this.put(UpdateType.ADD, ArenaRedrawEvent.ADD);
         this.put(UpdateType.REMOVE, ArenaRedrawEvent.REMOVE);
         this.put(UpdateType.RENAME, ArenaRedrawEvent.RENAME);
         this.put(UpdateType.PLAYER_ADD, ArenaRedrawEvent.UPDATE);
         this.put(UpdateType.PLAYER_REMOVE, ArenaRedrawEvent.UPDATE);
         this.put(UpdateType.ICON, ArenaRedrawEvent.UPDATE);
         this.put(UpdateType.TEAMS_CHANGE, ArenaRedrawEvent.UPDATE);
         this.put(UpdateType.STATUS, ArenaRedrawEvent.UPDATE);
         this.put(UpdateType.API_CUSTOM, ArenaRedrawEvent.UPDATE);
      }
   };

   @Nullable
   public static ArenaRedrawEvent fromUpdateType(UpdateType var0) {
      return BY_UPDATE_TYPE.get(var0);
   }
}
