package de.marcely.bedwars.api.arena;

public enum AddPlayerCause {
   COMMAND,
   SIGN,
   SETUP_GUI,
   ARENAS_GUI,
   AUTO_JOIN,
   SPECTATOR_FIND_NEXT_ROUND,
   VOTING_SWITCH_ARENA,
   PARTY_SWITCH_ARENA,
   @Deprecated
   END_LOBBY,
   PLUGIN;
}
