package de.marcely.bedwars.api.game.spectator;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.time.Instant;
import org.bukkit.entity.Player;

public interface Spectator {
   Player getPlayer();

   Arena getArena();

   SpectateReason getReason();

   Instant getEnterTime();

   @Nullable
   Instant getReleaseTime();

   boolean isPresent();

   default boolean kick() {
      return this.kick(KickSpectatorReason.PLUGIN);
   }

   boolean kick(KickSpectatorReason var1);
}
