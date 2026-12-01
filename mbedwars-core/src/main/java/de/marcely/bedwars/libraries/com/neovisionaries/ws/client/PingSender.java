package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class PingSender extends PeriodicalFrameSender {
   private static final String TIMER_NAME = "PingSender";

   public PingSender(WebSocket var1, PayloadGenerator var2) {
      super(var1, "PingSender", var2);
   }

   @Override
   protected WebSocketFrame createFrame(byte[] var1) {
      return WebSocketFrame.createPingFrame(var1);
   }
}
