package de.marcely.bedwars.api.game.spectator;

public enum SpectateReason {
   ENTER,
   LOSE,
   DEATH,
   ARENA_CHANGE_FAILED,
   FOLLOW_PARTY,
   LOCATE_PLAYER,
   PLUGIN;

   public boolean isBackingUpInventory() {
      switch (this) {
         case DEATH:
         case ARENA_CHANGE_FAILED:
            return false;
         default:
            return true;
      }
   }

   public boolean isDisplayingJoinMessage() {
      switch (this) {
         case DEATH:
         case ARENA_CHANGE_FAILED:
            return false;
         default:
            return true;
      }
   }
}
