package de.marcely.bedwars.network.web.packet.setup;

import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.WebPacketType;

public final class WebSetupFinishReply extends WebPacket {
   public static final String RESULT_SUCCESS = "success";
   public static final String RESULT_ALREADY_RUNNING = "already_running";
   public static final String RESULT_ERROR_TEMPLATE = "error_template";
   public static final String auxx = "error_misc";
   public String result;

   @Override
   public WebPacketType getType() {
      return WebPacketType.SETUP_FINISH_REPLY;
   }

   @Override
   protected void writeData(ExpandedDataOutputStream var1) {
      var1.writeString(this.result);
   }

   @Override
   protected void readData(ExpandedDataInputStream var1) {
      throw new UnsupportedOperationException();
   }
}
