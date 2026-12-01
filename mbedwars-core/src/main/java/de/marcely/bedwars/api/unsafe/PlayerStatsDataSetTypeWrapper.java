package de.marcely.bedwars.api.unsafe;

import de.marcely.bedwars.api.player.PlayerStatSet;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

@Deprecated
public interface PlayerStatsDataSetTypeWrapper {
   @Nullable
   PlayerStatSet getHandle();
}
