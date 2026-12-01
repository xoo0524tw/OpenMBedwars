package de.marcely.bedwars.network.bungee;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import java.util.UUID;
import de.marcely.bedwars.message.MessageType;

public abstract class BungeeMessage {
   public String sourceServer;

   public abstract MessageType getType();

   public abstract void read(ByteArrayDataInput var1);

   public abstract void write(ByteArrayDataOutput var1);

   protected static UUID readUUID(ByteArrayDataInput var0) {
      return new UUID(var0.readLong(), var0.readLong());
   }

   protected static void writeUUID(ByteArrayDataOutput var0, UUID var1) {
      var0.writeLong(var1.getMostSignificantBits());
      var0.writeLong(var1.getLeastSignificantBits());
   }
}
