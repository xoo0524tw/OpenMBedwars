package de.marcely.bedwars.network.web.packet.library;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebDownloadLibraryPacket extends WebPacket {
   public short moduleId;
   public int version;
   public long checksum;
   public byte requestId;

   @Override
   public WebPacketType getType() {
      return WebPacketType.DOWNLOAD_LIBRARY;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) { try {
      var1.writeShort(this.moduleId);
      var1.writeShort(this.version);
      var1.writeLong(this.checksum);
      var1.writeByte(this.requestId);
    } catch (Throwable _st) { throw WebDownloadLibraryPacket._sneakyThrow(_st); } }

   @Override
   protected void readData(ExpandedDataInputStream var1) {
      throw new UnsupportedOperationException();
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
