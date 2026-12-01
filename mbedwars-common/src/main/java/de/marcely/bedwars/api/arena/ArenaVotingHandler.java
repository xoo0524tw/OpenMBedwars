package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import org.bukkit.entity.Player;

public interface ArenaVotingHandler {
   Arena getArena();

   Collection<Arena> getActivePool();

   Collection<Arena> getTotalPool();

   @Nullable
   Collection<Player> getVoters(Arena var1);

   @Nullable
   Arena getChoice(Player var1);

   boolean setChoice(Player var1, @Nullable Arena var2);

   boolean unsetChoice(Player var1);

   void updateActivePool();
}
