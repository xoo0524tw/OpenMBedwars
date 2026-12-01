package de.marcely.bedwars.api.game.lobby;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum LobbyItemHandlerType {
   VIEW_ACHIEVEMENTS("bedwars:view_achievements"),
   FORCE_START("bedwars:force_start"),
   LEAVE("bedwars:leave"),
   SELECT_TEAM("bedwars:select_team"),
   VOTE_ARENA("bedwars:vote_arena"),
   PLUGIN(null);

   private final String id;

   LobbyItemHandlerType(@Nullable String var3) {
      this.id = var3;
   }

   @Nullable
   public String getId() {
      return this.id;
   }
}
