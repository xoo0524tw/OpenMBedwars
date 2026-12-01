package de.marcely.bedwars.network.bungee;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import de.marcely.bedwars.api.arena.RejoinPlayerCause;
import java.util.UUID;
import de.marcely.bedwars.message.MessageType;

public final class RejoinRequestMessage extends BungeeMessage {
   public UUID playerUUID;
   public String arenaName;
   public short requestId;
   public RejoinPlayerCause cause;

   @Override
   public MessageType getType() {
      return MessageType.REJOIN_REQUEST;
   }

   @Override
   public void read(ByteArrayDataInput var1) {
      this.playerUUID = readUUID(var1);
      this.arenaName = var1.readUTF();
      this.requestId = var1.readShort();

      try {
         this.cause = RejoinPlayerCause.valueOf(var1.readUTF());
      } catch (Exception var3) {
         this.cause = RejoinPlayerCause.UNKNOWN;
      }
   }

   @Override
   public void write(ByteArrayDataOutput var1) {
      writeUUID(var1, this.playerUUID);
      var1.writeUTF(this.arenaName);
      var1.writeShort(this.requestId);
      var1.writeUTF(this.cause.name());
   }
}
