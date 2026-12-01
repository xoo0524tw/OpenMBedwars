package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.util.concurrent.Callable;

class Connectable implements Callable<WebSocket> {
   private final WebSocket mWebSocket;

   public Connectable(WebSocket var1) {
      this.mWebSocket = var1;
   }

   public WebSocket call() {
      return this.mWebSocket.connect();
   }
}
