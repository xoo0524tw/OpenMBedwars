package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

abstract class WebSocketThread extends Thread {
   protected final WebSocket mWebSocket;
   private final ThreadType mThreadType;

   WebSocketThread(String var1, WebSocket var2, ThreadType var3) {
      super(var1);
      this.mWebSocket = var2;
      this.mThreadType = var3;
   }

   @Override
   public void run() {
      ListenerManager var1 = this.mWebSocket.getListenerManager();
      if (var1 != null) {
         var1.callOnThreadStarted(this.mThreadType, this);
      }

      this.runMain();
      if (var1 != null) {
         var1.callOnThreadStopping(this.mThreadType, this);
      }
   }

   public void callOnThreadCreated() {
      ListenerManager var1 = this.mWebSocket.getListenerManager();
      if (var1 != null) {
         var1.callOnThreadCreated(this.mThreadType, this);
      }
   }

   protected abstract void runMain();
}
