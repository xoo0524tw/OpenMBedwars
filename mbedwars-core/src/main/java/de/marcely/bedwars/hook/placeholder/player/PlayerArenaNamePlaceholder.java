package de.marcely.bedwars.hook.placeholder.player;

import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;

public final class PlayerArenaNamePlaceholder extends PlayerArenaPlaceholder {
   public PlayerArenaNamePlaceholder() {
      super("name");
   }

   @Override
   protected String replaceArena(Player var1, Arena var2) {
      return var2.getName();
   }
}
