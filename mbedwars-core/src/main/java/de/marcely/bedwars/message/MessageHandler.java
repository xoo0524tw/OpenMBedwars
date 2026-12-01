package de.marcely.bedwars.message;

import de.marcely.bedwars.network.bungee.BungeeMessage;
import de.marcely.bedwars.network.bungee.RejoinReplyMessage;
import de.marcely.bedwars.network.bungee.RejoinRequestMessage;

public interface MessageHandler {
   void handleRejoinReply(RejoinReplyMessage var1) throws Exception;

   void handleRejoinRequest(RejoinRequestMessage var1) throws Exception;

   default void handle(BungeeMessage var1) throws Exception {
      switch (var1.getType()) {
         case REJOIN_REPLY:
            this.handleRejoinReply((RejoinReplyMessage)var1);
            break;
         case REJOIN_REQUEST:
            this.handleRejoinRequest((RejoinRequestMessage)var1);
      }
   }
}
