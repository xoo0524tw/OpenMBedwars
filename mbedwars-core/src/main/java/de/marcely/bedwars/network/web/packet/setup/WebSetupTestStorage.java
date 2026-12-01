package de.marcely.bedwars.network.web.packet.setup;

import de.marcely.bedwars.storage.StorageInfo;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebSetupTestStorage extends WebPacket {
   public int sessionId;
   public StorageInfo storageInfo;

   @Override
   public WebPacketType getType() {
      return WebPacketType.SETUP_TEST_STORAGE;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
      throw new UnsupportedOperationException();
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) { try {
      this.sessionId = var1.readInt();
      (this.storageInfo = new StorageInfo()).readFrom(var1);
    } catch (Throwable _st) { throw WebSetupTestStorage._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
