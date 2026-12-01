package de.marcely.bedwars.network.web.packet.setup;

import de.marcely.bedwars.api.MigrationProcess.Origin;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebSetupMigrate extends WebPacket {
   private Origin origin;

   @Override
   public WebPacketType getType() {
      return WebPacketType.SETUP_MIGRATE;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
      throw new UnsupportedOperationException();
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) {
      this.origin = Origin.valueOf(var1.readString());
   }
}
