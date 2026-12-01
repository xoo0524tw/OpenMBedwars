package de.marcely.bedwars.network.web.packet.setup;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebSetupInitReply extends WebPacket {
   public int sessionId;
   public boolean accepted;
   public String setupUrl;

   @Override
   public WebPacketType getType() {
      return WebPacketType.SETUP_INIT_REPLY;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
      throw new UnsupportedOperationException();
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) { try {
      this.sessionId = var1.readInt();
      this.accepted = var1.readBoolean();
      if (this.accepted) {
         this.setupUrl = var1.readString();
      }
    } catch (Throwable _st) { throw WebSetupInitReply._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
