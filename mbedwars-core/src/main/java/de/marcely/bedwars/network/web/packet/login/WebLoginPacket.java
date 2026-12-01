package de.marcely.bedwars.network.web.packet.login;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebLoginPacket extends WebPacket {
   public static final byte PLATFORM_BUKKIT = 0;
   public byte protocolVersion;
   public byte platformType;
   public String pluginVersion;
   public String authKey;
   public long[] jarMetadata;
   public String buildSignature;

   @Override
   public WebPacketType getType() {
      return WebPacketType.LOGIN;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) { try {
      var1.writeByte(this.protocolVersion);
      var1.writeByte(this.platformType);
      var1.writeString(this.pluginVersion);
      var1.writeString(this.authKey);
      var1.writeByte(this.jarMetadata != null ? this.jarMetadata.length : 0);
      if (this.jarMetadata != null) {
         for (long var5 : this.jarMetadata) {
            var1.writeLong(var5);
         }
      }

      var1.writeString(this.buildSignature);
    } catch (Throwable _st) { throw WebLoginPacket._sneakyThrow(_st); } }

   @Override
   protected void readData(ExpandedDataInputStream var1) {
      throw new UnsupportedOperationException();
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
