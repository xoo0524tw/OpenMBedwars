package de.marcely.bedwars.hook.placeholder.player;

import org.bukkit.entity.Player;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.placeholder.Placeholder;

public final class PlayerActivityPlaceholder extends Placeholder {
   public PlayerActivityPlaceholder() {
      super("activity");
   }

   @Override
   public boolean requiresPlayer() {
      return true;
   }

   @Override
   public String resolve(Player var1) {
      if (Service.arenasContainer.getArenaByPlayer(var1) != null) {
         return "PLAY";
      } else {
         return Service.spectatorsContainer.isSpectating(var1) ? "SPECTATE" : "NONE";
      }
   }
}
