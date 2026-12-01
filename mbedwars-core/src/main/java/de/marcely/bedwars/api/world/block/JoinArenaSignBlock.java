package de.marcely.bedwars.api.world.block;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.tools.Validate;

public interface JoinArenaSignBlock extends SpecialBlock {
   String getArenaName();

   void setArenaName(String var1);

   default void setArena(Arena var1) {
      Validate.notNull(var1, "arena");
      this.setArenaName(var1.getName());
   }
}
