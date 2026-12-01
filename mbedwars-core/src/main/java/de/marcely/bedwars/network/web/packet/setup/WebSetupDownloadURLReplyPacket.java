package de.marcely.bedwars.network.web.packet.setup;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebSetupDownloadURLReplyPacket extends WebPacket {
   public byte requestId;
   public boolean success;
   public byte[] data;

   @Override
   public WebPacketType getType() {
      return WebPacketType.SETUP_DOWNLOAD_URL_REPLY;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
      throw new UnsupportedOperationException();
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) { try {
      this.requestId = var1.readByte();
      this.success = var1.readBoolean();
      if (this.success) {
         this.data = var1.readByteArray();
      }
    } catch (Throwable _st) { throw WebSetupDownloadURLReplyPacket._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
