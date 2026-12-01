package de.marcely.bedwars.api.game.scoreboard;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;

public enum ScoreboardType {
   INGAME,
   LOBBY,
   END_LOBBY,
   SPECTATOR;

   @Nullable
   public static ScoreboardType getByName(String var0) {
      for (ScoreboardType var4 : values()) {
         if (var4.name().equalsIgnoreCase(var0)) {
            return var4;
         }
      }

      return null;
   }
}
