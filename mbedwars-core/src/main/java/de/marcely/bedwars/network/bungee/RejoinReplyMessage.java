package de.marcely.bedwars.network.bungee;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import de.marcely.bedwars.api.arena.RejoinPlayerIssue;
import de.marcely.bedwars.tools.Validate;
import java.util.UUID;
import de.marcely.bedwars.message.MessageType;

public final class RejoinReplyMessage extends BungeeMessage {
   public UUID playerUUID;
   public short requestId;
   public boolean allowed;
   public RejoinPlayerIssue issue;

   @Override
   public MessageType getType() {
      return MessageType.REJOIN_REPLY;
   }

   @Override
   public void read(ByteArrayDataInput var1) {
      this.playerUUID = readUUID(var1);
      this.requestId = var1.readShort();
      if (!(this.allowed = var1.readBoolean())) {
         this.issue = RejoinPlayerIssue.byName(var1.readUTF());
         Validate.isTrue(this.issue != null, "Read unknown rejoin issue");
      }
   }

   @Override
   public void write(ByteArrayDataOutput var1) {
      writeUUID(var1, this.playerUUID);
      var1.writeShort(this.requestId);
      var1.writeBoolean(this.allowed);
      if (!this.allowed) {
         var1.writeUTF(this.issue.name());
      }
   }
}
