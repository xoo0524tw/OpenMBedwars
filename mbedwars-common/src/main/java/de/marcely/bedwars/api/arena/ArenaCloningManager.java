package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.World;

public interface ArenaCloningManager {
   boolean isActive();

   Collection<Arena> getClonedArenas();

   Collection<World> getClonePurposeWorlds();

   Collection<Arena> getQueue();

   Collection<QueuedCloningArena> getQueueEntries();

   boolean addToQueue(QueuedCloningArena var1);

   default boolean addToQueue(Arena var1, boolean var2, @Nullable Consumer<Optional<Arena>> var3) {
      return this.addToQueue(new QueuedCloningArena(var1, null, var2, var3));
   }

   default boolean addToQueue(Arena var1, boolean var2) {
      return this.addToQueue(var1, var2, null);
   }

   default boolean addToQueue(Arena var1) {
      return this.addToQueue(var1, false, null);
   }

   boolean removeFromQueue(Arena var1);
}
