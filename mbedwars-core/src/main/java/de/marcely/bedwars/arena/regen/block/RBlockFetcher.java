package de.marcely.bedwars.arena.regen.block;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public interface RBlockFetcher {
   boolean hasNextReady();

   @Nullable
   RBlock fetchNextBlock() throws Exception;
}
