package de.marcely.bedwars.network.web.packet.library;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebGetAvailableLibrariesPacket extends WebPacket {
   @Override
   public WebPacketType getType() {
      return WebPacketType.GET_AVAILABLE_LIBRARIES;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) {
      throw new UnsupportedOperationException();
   }
}
