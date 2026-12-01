package de.marcely.bedwars.network.web.packet.login;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebLoginUserInfoReplyPacket extends WebPacket {
   public static final byte RESULT_OK = -1;
   public static final byte RESULT_ERROR = 0;
   public static final byte RESULT_BANNED = 1;
   public byte result;

   @Override
   public WebPacketType getType() {
      return WebPacketType.LOGIN_USER_INFO_REPLY;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
      throw new UnsupportedOperationException();
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) { try {
      this.result = var1.readByte();
    } catch (Throwable _st) { throw WebLoginUserInfoReplyPacket._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
