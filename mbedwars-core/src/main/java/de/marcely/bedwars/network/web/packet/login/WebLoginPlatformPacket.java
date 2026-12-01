package de.marcely.bedwars.network.web.packet.login;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public class WebLoginPlatformPacket extends WebPacket {
   public String buildInfoJson;

   @Override
   public WebPacketType getType() {
      return WebPacketType.LOGIN_PLATFORM;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
      var1.writeString(this.buildInfoJson);
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) {
      throw new UnsupportedOperationException();
   }
}
