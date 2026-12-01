package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.api.game.spectator.KickSpectatorReason;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;

public enum KickReason {
   LEAVE,
   SERVER_DISCONNECT,
   TELEPORT,
   KICK,
   ARENA_STOP,
   PLUGIN_STOP,
   GAME_LOSE,
   GAME_END,
   LOBBY_NEED_SLOT,
   VOTING_SWITCH_ARENA,
   PARTY_SWITCH_ARENA,
   FORCE_SWITCH_ARENA,
   SPECTATE,
   SPECTATE_ITEM_NEXT_ROUND,
   @Deprecated
   DEBUG,
   PLUGIN;

   public KickSpectatorReason getMatchingSpectatorKickReason() {
      switch (this) {
         case LEAVE:
         case TELEPORT:
         case ARENA_STOP:
         case PLUGIN_STOP:
         case GAME_LOSE:
         case GAME_END:
         case LOBBY_NEED_SLOT:
         case VOTING_SWITCH_ARENA:
         case SPECTATE:
         case DEBUG:
         default:
            return KickSpectatorReason.LEAVE;
         case SERVER_DISCONNECT:
            return KickSpectatorReason.SERVER_DISCONNECT;
         case KICK:
            return KickSpectatorReason.KICK;
         case PARTY_SWITCH_ARENA:
            return KickSpectatorReason.FOLLOW_PARTY;
         case FORCE_SWITCH_ARENA:
            return KickSpectatorReason.FORCE_SWITCH_ARENA;
         case SPECTATE_ITEM_NEXT_ROUND:
            return KickSpectatorReason.CHANGE_ARENA;
         case PLUGIN:
            return KickSpectatorReason.PLUGIN;
      }
   }

   public boolean isApplyingStoredInventory() {
      switch (this) {
         case VOTING_SWITCH_ARENA:
         case SPECTATE:
         case SPECTATE_ITEM_NEXT_ROUND:
            return false;
         case PARTY_SWITCH_ARENA:
         case FORCE_SWITCH_ARENA:
         default:
            return true;
      }
   }

   public boolean isTeleportingToHub() {
      switch (this) {
         case VOTING_SWITCH_ARENA:
         case PARTY_SWITCH_ARENA:
         case FORCE_SWITCH_ARENA:
         case SPECTATE:
         case SPECTATE_ITEM_NEXT_ROUND:
            return false;
         default:
            return true;
      }
   }

   public boolean isRejoinPermitted() {
      switch (this) {
         case LEAVE:
            return BedwarsAPILayer.INSTANCE.getConfigHubcommandsPermitRejoin();
         case SERVER_DISCONNECT:
         case TELEPORT:
         case PARTY_SWITCH_ARENA:
         case FORCE_SWITCH_ARENA:
         case SPECTATE:
         case DEBUG:
         case PLUGIN:
            return true;
         case KICK:
         case ARENA_STOP:
         case PLUGIN_STOP:
         case GAME_LOSE:
         case GAME_END:
         case LOBBY_NEED_SLOT:
         case VOTING_SWITCH_ARENA:
         case SPECTATE_ITEM_NEXT_ROUND:
         default:
            return false;
      }
   }

   public boolean isRageQuit() {
      switch (this) {
         case LEAVE:
         case SERVER_DISCONNECT:
         case TELEPORT:
         case SPECTATE:
         case PLUGIN:
            return true;
         default:
            return false;
      }
   }
}
