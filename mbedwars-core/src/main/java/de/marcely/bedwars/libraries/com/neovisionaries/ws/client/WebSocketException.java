package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

public class WebSocketException extends Exception {
   private static final long serialVersionUID = 1L;
   private final WebSocketError mError;

   public WebSocketException(WebSocketError var1) {
      this.mError = var1;
   }

   public WebSocketException(WebSocketError var1, String var2) {
      super(var2);
      this.mError = var1;
   }

   public WebSocketException(WebSocketError var1, Throwable var2) {
      super(var2);
      this.mError = var1;
   }

   public WebSocketException(WebSocketError var1, String var2, Throwable var3) {
      super(var2, var3);
      this.mError = var1;
   }

   public WebSocketError getError() {
      return this.mError;
   }
}
