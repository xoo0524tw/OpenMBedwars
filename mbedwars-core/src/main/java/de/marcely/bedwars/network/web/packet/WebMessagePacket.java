package de.marcely.bedwars.network.web.packet;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;

public final class WebMessagePacket extends WebPacket {
   public static final byte LEVEL_INFO = 0;
   public static final byte LEVEL_WARN = 16;
   public static final byte LEVEL_SEVERE = 17;
   public static final byte LEVEL_DEBUG = 48;
   public byte level;
   public String message;

   @Override
   public WebPacketType getType() {
      return WebPacketType.MESSAGE;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
      throw new UnsupportedOperationException();
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) { try {
      this.level = var1.readByte();
      this.message = var1.readString();
    } catch (Throwable _st) { throw WebMessagePacket._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
