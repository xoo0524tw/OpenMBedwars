package de.marcely.bedwars.network.web;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Generated;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginState;

public final class WebPacketReceiveDuplex {
   private List<WebPacketReceiveHandler> handlers = new CopyOnWriteArrayList<>();

   public void dispatch(WebPacket var1, WebLoginState var2) {
      this.handlers.forEach(var2x -> var2x.dispatch(var1, var2));
   }

   @Generated
   public List<WebPacketReceiveHandler> getHandlers() {
      return this.handlers;
   }
}
