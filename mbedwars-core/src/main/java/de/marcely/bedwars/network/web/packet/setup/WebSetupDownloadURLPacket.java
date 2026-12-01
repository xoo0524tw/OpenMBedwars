package de.marcely.bedwars.network.web.packet.setup;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebSetupDownloadURLPacket extends WebPacket {
   public byte requestId;
   public String url;

   @Override
   public WebPacketType getType() {
      return WebPacketType.SETUP_DOWNLOAD_URL;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) { try {
      var1.writeByte(this.requestId);
      var1.writeString(this.url);
    } catch (Throwable _st) { throw WebSetupDownloadURLPacket._sneakyThrow(_st); } }

   @Override
   protected void readData(ExpandedDataInputStream var1) {
      throw new UnsupportedOperationException();
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
