package de.marcely.bedwars.hook.placeholder.player;

import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.placeholder.Placeholder;

public abstract class PlayerArenaPlaceholder extends Placeholder {
   public PlayerArenaPlaceholder(String var1) {
      super("playerarena-" + var1);
   }

   @Override
   public boolean requiresPlayer() {
      return true;
   }

   @Override
   public String resolve(Player var1) {
      Arena var2 = Service.arenasContainer.getArenaByPlayer(var1, true);
      return var2 != null ? this.replaceArena(var1, var2) : ConfigValue.placeholderapi_not_inside_arena;
   }

   @Override
   public String resolveRelational(Player var1, Player var2) {
      Arena var3 = Service.arenasContainer.getArenaByPlayer(var2, true);
      return var3 != null ? this.replaceRelationalArena(var1, var2, var3) : ConfigValue.placeholderapi_not_inside_arena;
   }

   protected abstract String replaceArena(Player var1, Arena var2);

   protected String replaceRelationalArena(Player var1, Player var2, Arena var3) {
      return this.replaceArena(var2, var3);
   }
}
