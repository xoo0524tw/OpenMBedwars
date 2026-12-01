package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.util.Timer;
import java.util.TimerTask;

abstract class PeriodicalFrameSender {
   private final WebSocket mWebSocket;
   private String mTimerName;
   private Timer mTimer;
   private boolean mScheduled;
   private long mInterval;
   private PayloadGenerator mGenerator;

   public PeriodicalFrameSender(WebSocket var1, String var2, PayloadGenerator var3) {
      this.mWebSocket = var1;
      this.mTimerName = var2;
      this.mGenerator = var3;
   }

   public void start() {
      this.setInterval(this.getInterval());
   }

   public void stop() {
      synchronized (this) {
         if (this.mTimer != null) {
            this.mScheduled = false;
            this.mTimer.cancel();
         }
      }
   }

   public long getInterval() {
      synchronized (this) {
         return this.mInterval;
      }
   }

   public void setInterval(long var1) {
      if (var1 < 0L) {
         var1 = 0L;
      }

      synchronized (this) {
         this.mInterval = var1;
      }

      if (var1 != 0L) {
         if (this.mWebSocket.isOpen()) {
            synchronized (this) {
               if (this.mTimer == null) {
                  if (this.mTimerName == null) {
                     this.mTimer = new Timer();
                  } else {
                     this.mTimer = new Timer(this.mTimerName);
                  }
               }

               if (!this.mScheduled) {
                  this.mScheduled = schedule(this.mTimer, new PeriodicalFrameSender.Task(), var1);
               }
            }
         }
      }
   }

   public PayloadGenerator getPayloadGenerator() {
      synchronized (this) {
         return this.mGenerator;
      }
   }

   public void setPayloadGenerator(PayloadGenerator var1) {
      synchronized (this) {
         this.mGenerator = var1;
      }
   }

   public String getTimerName() {
      return this.mTimerName;
   }

   public void setTimerName(String var1) {
      synchronized (this) {
         this.mTimerName = var1;
      }
   }

   private void doTask() {
      synchronized (this) {
         if (this.mInterval != 0L && this.mWebSocket.isOpen()) {
            this.mWebSocket.sendFrame(this.createFrame());
            this.mScheduled = schedule(this.mTimer, new PeriodicalFrameSender.Task(), this.mInterval);
         } else {
            this.mScheduled = false;
         }
      }
   }

   private WebSocketFrame createFrame() {
      byte[] var1 = this.generatePayload();
      return this.createFrame(var1);
   }

   private byte[] generatePayload() {
      if (this.mGenerator == null) {
         return null;
      }

      try {
         return this.mGenerator.generate();
      } catch (Throwable var2) {
         return null;
      }
   }

   private static boolean schedule(Timer var0, PeriodicalFrameSender.Task var1, long var2) {
      try {
         var0.schedule(var1, var2);
         return true;
      } catch (RuntimeException var5) {
         return false;
      }
   }

   protected abstract WebSocketFrame createFrame(byte[] var1);

   final class Task extends TimerTask {
      private Task() {
      }

      @Override
      public void run() {
         PeriodicalFrameSender.this.doTask();
      }
   }
}
