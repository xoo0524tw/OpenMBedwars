package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class ConnectThread extends WebSocketThread {
   public ConnectThread(WebSocket var1) {
      super("ConnectThread", var1, ThreadType.CONNECT_THREAD);
   }

   @Override
   public void runMain() {
      try { if (false) throw (WebSocketException)null;
         this.mWebSocket.connect();
      } catch (WebSocketException var2) {
         this.handleError(var2);
      }
   }

   private void handleError(WebSocketException var1) {
      ListenerManager var2 = this.mWebSocket.getListenerManager();
      var2.callOnError(var1);
      var2.callOnConnectError(var1);
   }
}
