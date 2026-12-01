package de.marcely.bedwars.message;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.network.bungee.BungeeMessage;
import de.marcely.bedwars.network.bungee.RejoinReplyMessage;
import de.marcely.bedwars.network.bungee.RejoinRequestMessage;

public enum MessageType {
   REJOIN_REQUEST(RejoinRequestMessage.class),
   REJOIN_REPLY(RejoinReplyMessage.class);

   private final Class<? extends BungeeMessage> messageClass;

   MessageType(Class<? extends BungeeMessage> var3) {
      this.messageClass = var3;
   }

   public byte getId() {
      return (byte)this.ordinal();
   }

   public BungeeMessage newInstance() {
      try {
         return this.messageClass.getConstructor().newInstance();
      } catch (Exception var2) {
         var2.printStackTrace();
         throw new RuntimeException();
      }
   }

   @Nullable
   public static MessageType fromId(int var0) {
      return var0 >= 0 && var0 < values().length ? values()[var0] : null;
   }
}
