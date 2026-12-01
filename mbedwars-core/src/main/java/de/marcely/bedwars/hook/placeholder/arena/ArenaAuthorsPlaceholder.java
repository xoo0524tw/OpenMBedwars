package de.marcely.bedwars.hook.placeholder.arena;

import de.marcely.bedwars.api.remote.RemoteArena;
import org.bukkit.entity.Player;

public final class ArenaAuthorsPlaceholder extends ArenaPlaceholder {
   public ArenaAuthorsPlaceholder(RemoteArena var1) {
      super(var1, "authors");
   }

   @Override
   protected String resolve(Player var1, RemoteArena var2) {
      return this.resolveRelational(var1, var1, var2);
   }

   @Override
   protected String resolveRelational(Player var1, Player var2, RemoteArena var3) {
      return var3.getDisplayedAuthors(var1);
   }
}
