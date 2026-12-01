package de.marcely.bedwars.hook.placeholder.arena;

import de.marcely.bedwars.api.remote.RemoteArena;
import org.bukkit.entity.Player;

public final class ArenaStatusPlaceholder extends ArenaPlaceholder {
   public ArenaStatusPlaceholder(RemoteArena var1) {
      super(var1, "status");
   }

   @Override
   protected String resolve(Player var1, RemoteArena var2) {
      return this.resolveRelational(var1, var1, var2);
   }

   @Override
   protected String resolveRelational(Player var1, Player var2, RemoteArena var3) {
      return var3.getStatus().getSignName(var1);
   }
}
