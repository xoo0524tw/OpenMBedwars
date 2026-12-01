package de.marcely.bedwars.api.arena.picker;

import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.List;
import org.bukkit.plugin.Plugin;

public interface ArenaSelector {
   default ArenaSelectorType getType() {
      return ArenaSelectorType.PLUGIN;
   }

   Plugin getPlugin();

   String getName();

   @Nullable
   RemoteArena run(List<? extends RemoteArena> var1, @Nullable RemoteArena var2);
}
