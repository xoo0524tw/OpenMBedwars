package de.marcely.bedwars.network.web.packet.setup;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebSetupTestStorageReply extends WebPacket {
   public int sessionId;
   public boolean success;
   public boolean hasMessage;
   public boolean hasStackTrace;
   public String errorMessage;
   public String stackTrace;

   @Override
   public WebPacketType getType() {
      return WebPacketType.SETUP_TEST_STORAGE_REPLY;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) { try {
      var1.writeInt(this.sessionId);
      var1.writeBoolean(this.success);
      if (!this.success) {
         var1.writeBoolean(this.hasMessage);
         if (this.hasMessage) {
            var1.writeString(this.errorMessage);
         }

         var1.writeBoolean(this.hasStackTrace);
         if (this.hasStackTrace) {
            var1.writeString(this.stackTrace);
         }
      }
    } catch (Throwable _st) { throw WebSetupTestStorageReply._sneakyThrow(_st); } }

   @Override
   protected void readData(ExpandedDataInputStream var1) {
      throw new UnsupportedOperationException();
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
