package de.marcely.bedwars.network.web.packet.login;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebLoginReplyPacket extends WebPacket {
   public static final byte RESULT_OK = -1;
   public static final byte RESULT_ERROR = 0;
   public static final byte RESULT_UNSUPPORTED_PROTOCOL = 1;
   public static final byte RESULT_UNKNOWN_ERROR = 2;
   public static final byte RESULT_UNSUPPORTED_BEDWARS = 3;
   public byte result;

   @Override
   public WebPacketType getType() {
      return WebPacketType.LOGIN_REPLY;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
      throw new UnsupportedOperationException();
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) { try {
      this.result = var1.readByte();
    } catch (Throwable _st) { throw WebLoginReplyPacket._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
