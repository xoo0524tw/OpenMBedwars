package de.marcely.bedwars.api.game.spectator;

public enum KickSpectatorReason {
   LEAVE,
   SERVER_DISCONNECT,
   ARENA_STOP,
   PLUGIN_STOP,
   KICK,
   CHANGE_ARENA,
   DEATH_RESPAWN,
   FOLLOW_PARTY,
   FORCE_SWITCH_ARENA,
   END_LOBBY,
   JOIN_ARENA,
   PLUGIN;

   public boolean isTeleportingToHub() {
      switch (this) {
         case CHANGE_ARENA:
         case DEATH_RESPAWN:
         case FOLLOW_PARTY:
         case END_LOBBY:
         case JOIN_ARENA:
            return false;
         case FORCE_SWITCH_ARENA:
         default:
            return true;
      }
   }

   public boolean isApplyingStoredInventory() {
      switch (this) {
         case CHANGE_ARENA:
         case DEATH_RESPAWN:
         case END_LOBBY:
            return false;
         case FOLLOW_PARTY:
         case FORCE_SWITCH_ARENA:
         default:
            return true;
      }
   }

   public boolean isDisplayingLeaveMessage() {
      switch (this) {
         case CHANGE_ARENA:
         case DEATH_RESPAWN:
         case END_LOBBY:
         case JOIN_ARENA:
            return false;
         case FOLLOW_PARTY:
         case FORCE_SWITCH_ARENA:
         default:
            return true;
      }
   }
}
