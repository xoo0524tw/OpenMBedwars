package de.marcely.bedwars.hook.placeholder.arena;

import de.marcely.bedwars.api.remote.RemoteArena;
import org.bukkit.entity.Player;

public final class ArenaDisplayNamePlaceholder extends ArenaPlaceholder {
   public ArenaDisplayNamePlaceholder(RemoteArena var1) {
      super(var1, "displayname");
   }

   @Override
   protected String resolve(Player var1, RemoteArena var2) {
      return var2.getDisplayName();
   }
}
