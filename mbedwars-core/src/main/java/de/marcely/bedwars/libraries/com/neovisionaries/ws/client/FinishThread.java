package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class FinishThread extends WebSocketThread {
   public FinishThread(WebSocket var1) {
      super("FinishThread", var1, ThreadType.FINISH_THREAD);
   }

   @Override
   public void runMain() {
      this.mWebSocket.finish();
   }
}
