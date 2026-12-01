package de.marcely.bedwars.gui.arenas.element;

import de.marcely.bedwars.api.arena.picker.condition.ArenaCondition;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.arena.loop.ArenaRedrawEvent;

public interface DynamicElement extends Element {
   void setCondition(@Nullable ArenaCondition var1);

   DynamicElement cloneElement();

   default boolean needsRedrawUpdates() {
      return false;
   }

   default void onArenaRedraw(RemoteArena var1, ArenaRedrawEvent var2) {
   }

   default void onRedrawComplete() {
   }
}
