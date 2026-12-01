package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class PongSender extends PeriodicalFrameSender {
   private static final String TIMER_NAME = "PongSender";

   public PongSender(WebSocket var1, PayloadGenerator var2) {
      super(var1, "PongSender", var2);
   }

   @Override
   protected WebSocketFrame createFrame(byte[] var1) {
      return WebSocketFrame.createPongFrame(var1);
   }
}
