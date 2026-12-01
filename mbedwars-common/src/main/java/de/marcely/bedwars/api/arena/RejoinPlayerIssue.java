package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Locale;

public enum RejoinPlayerIssue {
   PROCESS_ALREADY_RUNNING,
   NOT_PARTICIPATING,
   NOT_ACTIVE,
   NOT_VALID_PLAYER,
   NOT_PERMITTED,
   WENT_OFFLINE,
   TEAM_DEAD,
   SERVER_OFFLINE,
   ALREADY_INSIDE,
   PLUGIN;

   public Message getMessage() {
      switch (this) {
         case PROCESS_ALREADY_RUNNING:
            return Message.buildByKey("Rejoin_AlreadyTrying");
         case NOT_PARTICIPATING:
            return Message.buildByKey("Rejoin_Failed_NotParticipating");
         case NOT_ACTIVE:
         case NOT_VALID_PLAYER:
         case NOT_PERMITTED:
         case SERVER_OFFLINE:
            return Message.buildByKey("Rejoin_Failed_NotActive");
         case WENT_OFFLINE:
         default:
            return Message.buildByKey("Rejoin_Failed_Unknown");
         case TEAM_DEAD:
            return Message.buildByKey("Rejoin_Failed_TeamDead");
         case ALREADY_INSIDE:
            return Message.buildByKey("JoinMessage_alreadyInside");
      }
   }

   @Nullable
   public static RejoinPlayerIssue byName(String var0) {
      try {
         return valueOf(var0.toUpperCase(Locale.ENGLISH));
      } catch (Exception var2) {
         return null;
      }
   }
}
