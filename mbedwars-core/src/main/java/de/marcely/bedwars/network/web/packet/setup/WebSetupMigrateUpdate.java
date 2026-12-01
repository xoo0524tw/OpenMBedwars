package de.marcely.bedwars.network.web.packet.setup;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebSetupMigrateUpdate extends WebPacket {
   private String[] logs;
   private boolean finished;

   @Override
   public WebPacketType getType() {
      return WebPacketType.SETUP_MIGRATE_UPDATE;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) { try {
      var1.writeBoolean(this.finished);
      var1.writeShort(this.logs.length);

      for (String var5 : this.logs) {
         var1.writeString(var5);
      }
    } catch (Throwable _st) { throw WebSetupMigrateUpdate._sneakyThrow(_st); } }

   @Override
   protected void readData(ExpandedDataInputStream var1) {
      throw new UnsupportedOperationException();
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
