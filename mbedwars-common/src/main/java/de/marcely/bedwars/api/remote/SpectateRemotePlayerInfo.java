package de.marcely.bedwars.api.remote;

import de.marcely.bedwars.api.game.spectator.SpectateReason;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;

public final class SpectateRemotePlayerInfo implements Cloneable {
   private RemotePlayer player;
   private boolean ignoreArenaStatus = false;
   private SpectateReason reason = SpectateReason.PLUGIN;

   public SpectateRemotePlayerInfo setPlayer(RemotePlayer var1) {
      Validate.notNull(var1, "player");
      this.player = var1;
      return this;
   }

   @Nullable
   public RemotePlayer getPlayer() {
      return this.player;
   }

   public SpectateRemotePlayerInfo setIgnoreArenaStatus(boolean var1) {
      this.ignoreArenaStatus = var1;
      return this;
   }

   public boolean isIgnoringArenaStatus() {
      return this.ignoreArenaStatus;
   }

   public SpectateRemotePlayerInfo setReason(SpectateReason var1) {
      Validate.notNull(var1, "reason");
      this.reason = var1;
      return this;
   }

   public SpectateReason getReason() {
      return this.reason;
   }
}
