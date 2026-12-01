package de.marcely.bedwars.api.game.spectator;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum SpectatorItemHandlerType {
   CHANGE_SPEED("bedwars:change_speed"),
   LEAVE("bedwars:leave"),
   NEXT_ROUND("bedwars:next_round"),
   VIEW_PLAYERS("bedwars:view_players"),
   PLUGIN(null);

   private final String id;

   SpectatorItemHandlerType(@Nullable String var3) {
      this.id = var3;
   }

   @Nullable
   public String getId() {
      return this.id;
   }
}
