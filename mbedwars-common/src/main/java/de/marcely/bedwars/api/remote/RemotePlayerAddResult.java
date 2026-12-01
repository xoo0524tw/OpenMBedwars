package de.marcely.bedwars.api.remote;

import de.marcely.bedwars.api.arena.AddPlayerIssue;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Pair;
import de.marcely.bedwars.tools.Validate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class RemotePlayerAddResult {
   private final RemotePlayerAddResult.GeneralResult result;
   private Map<UUID, Pair<RemotePlayerAddResult.PlayerResult, AddPlayerIssue>> players;

   public RemotePlayerAddResult(RemotePlayerAddResult.GeneralResult var1, Map<UUID, Pair<RemotePlayerAddResult.PlayerResult, AddPlayerIssue>> var2) {
      Validate.notNull(var1, "result");
      Validate.notNull(var2, "players");
      this.result = var1;
      this.players = var2;
   }

   public RemotePlayerAddResult(Map<UUID, Pair<RemotePlayerAddResult.PlayerResult, AddPlayerIssue>> var1) {
      Validate.notNull(var1, "players");
      this.players = var1;
      int var2 = 0;

      for (Pair var4 : var1.values()) {
         if (var4.getKey() != RemotePlayerAddResult.PlayerResult.SUCCESS && var4.getKey() != RemotePlayerAddResult.PlayerResult.SUCCESS_SPECTATE) {
            var2++;
         }
      }

      if (var2 == 0) {
         this.result = RemotePlayerAddResult.GeneralResult.SUCCESS;
      } else if (var2 == var1.size()) {
         this.result = RemotePlayerAddResult.GeneralResult.ALL_HAVE_FAILED;
      } else {
         this.result = RemotePlayerAddResult.GeneralResult.SOME_HAVE_FAILED;
      }

      this.players = Collections.unmodifiableMap(this.players);
   }

   public RemotePlayerAddResult(AddRemotePlayerInfo var1, @Nullable AddPlayerIssue var2) {
      Validate.notNull(var1, "info");
      this.players = new HashMap<>();

      for (RemotePlayer var4 : var1.getPlayers()) {
         if (var2 != null) {
            this.players.put(var4.getUniqueId(), new Pair(RemotePlayerAddResult.PlayerResult.HAS_ISSUE, var2));
         } else {
            this.players.put(var4.getUniqueId(), new Pair(RemotePlayerAddResult.PlayerResult.SUCCESS, null));
         }
      }

      if (var2 == null) {
         this.result = RemotePlayerAddResult.GeneralResult.SUCCESS;
      } else {
         this.result = RemotePlayerAddResult.GeneralResult.ALL_HAVE_FAILED;
      }

      this.players = Collections.unmodifiableMap(this.players);
   }

   public RemotePlayerAddResult(AddRemotePlayerInfo var1, RemotePlayerAddResult.GeneralResult var2) {
      Validate.notNull(var1, "info");
      Validate.notNull(var2, "result");
      this.result = var2;
      this.players = new HashMap<>();

      for (RemotePlayer var4 : var1.getPlayers()) {
         this.players
            .put(
               var4.getUniqueId(),
               new Pair(
                  var2 == RemotePlayerAddResult.GeneralResult.SUCCESS
                     ? RemotePlayerAddResult.PlayerResult.SUCCESS
                     : RemotePlayerAddResult.PlayerResult.GENERAL_ISSUE,
                  null
               )
            );
      }

      this.players = Collections.unmodifiableMap(this.players);
   }

   public Set<UUID> getPlayerUniqueIds() {
      return this.players.keySet();
   }

   @Nullable
   public RemotePlayerAddResult.PlayerResult getPlayerResult(UUID var1) {
      return (RemotePlayerAddResult.PlayerResult)this.players.get(var1).getKey();
   }

   @Nullable
   public AddPlayerIssue getPlayerIssue(UUID var1) {
      return (AddPlayerIssue)this.players.get(var1).getValue();
   }

   public boolean includesPlayer(UUID var1) {
      return this.players.containsKey(var1);
   }

   public RemotePlayerAddResult.GeneralResult getGeneralResult() {
      return this.result;
   }

   public enum GeneralResult {
      SUCCESS,
      SOME_HAVE_FAILED,
      ALL_HAVE_FAILED,
      ARENA_NOT_EXISTING_ANYMORE,
      ARENA_NOT_LOBBY,
      PLUGIN_EVENT_CANCELLED,
      TIMEOUT,
      UNKNOWN;
   }

   public enum PlayerResult {
      SUCCESS,
      SUCCESS_SPECTATE,
      HAS_ISSUE,
      GENERAL_ISSUE,
      PLAYER_OFFLINE,
      ALREADY_MOVING,
      SPECTATE_FAILED,
      JOINED_TOO_LATE,
      TIMEOUT,
      UNKNOWN;
   }
}
