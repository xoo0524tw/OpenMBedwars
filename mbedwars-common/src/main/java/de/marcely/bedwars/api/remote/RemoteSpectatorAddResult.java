package de.marcely.bedwars.api.remote;

import de.marcely.bedwars.tools.Validate;
import java.util.UUID;

public final class RemoteSpectatorAddResult {
   private final UUID playerUUID;
   private final RemoteSpectatorAddResult.Result result;

   public RemoteSpectatorAddResult(UUID var1, RemoteSpectatorAddResult.Result var2) {
      Validate.notNull(var1, "playerUUID");
      Validate.notNull(var2, "result");
      this.playerUUID = var1;
      this.result = var2;
   }

   public UUID getPlayerUniqueId() {
      return this.playerUUID;
   }

   public boolean wasSuccessful() {
      return this.result == RemoteSpectatorAddResult.Result.SUCCESS;
   }

   public RemoteSpectatorAddResult.Result getResult() {
      return this.result;
   }

   public enum Result {
      SUCCESS,
      PLAYER_OFFLINE,
      ALREADY_MOVING,
      SERVER_FULL,
      ARENA_NOT_EXISTING_ANYMORE,
      ARENA_NOT_RUNNING,
      PLUGIN_EVENT_CANCELLED,
      TIMEOUT,
      UNKNOWN;
   }
}
