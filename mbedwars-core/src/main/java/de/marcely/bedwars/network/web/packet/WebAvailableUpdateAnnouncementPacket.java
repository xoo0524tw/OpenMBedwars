package de.marcely.bedwars.network.web.packet;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;

public final class WebAvailableUpdateAnnouncementPacket extends WebPacket {
   public String name;

   @Override
   public WebPacketType getType() {
      return WebPacketType.AVAILABLE_UPDATE_ANNOUNCEMENT;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
      throw new UnsupportedOperationException();
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) {
      this.name = var1.readString();
   }
}
