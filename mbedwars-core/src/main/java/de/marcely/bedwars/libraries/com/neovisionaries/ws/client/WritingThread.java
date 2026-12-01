package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import de.marcely.bedwars.libraries.com.neovisionaries.ws.client.StateManager.CloseInitiator;
import java.io.IOException;
import java.util.LinkedList;

class WritingThread extends WebSocketThread {
   private static final int SHOULD_SEND = 0;
   private static final int SHOULD_STOP = 1;
   private static final int SHOULD_CONTINUE = 2;
   private static final int SHOULD_FLUSH = 3;
   private static final int FLUSH_THRESHOLD = 1000;
   private final LinkedList<WebSocketFrame> mFrames = new LinkedList<>();
   private final PerMessageCompressionExtension mPMCE;
   private boolean mStopRequested;
   private WebSocketFrame mCloseFrame;
   private boolean mFlushNeeded;
   private boolean mStopped;

   public WritingThread(WebSocket var1) {
      super("WritingThread", var1, ThreadType.WRITING_THREAD);
      this.mPMCE = var1.getPerMessageCompressionExtension();
   }

   @Override
   public void runMain() {
      try {
         this.main();
      } catch (Throwable var6) {
         WebSocketException var2 = new WebSocketException(
            WebSocketError.UNEXPECTED_ERROR_IN_WRITING_THREAD, "An uncaught throwable was detected in the writing thread: " + var6.getMessage(), var6
         );
         ListenerManager var3 = this.mWebSocket.getListenerManager();
         var3.callOnError(var2);
         var3.callOnUnexpectedError(var2);
      }

      synchronized (this) {
         this.mStopped = true;
         this.notifyAll();
      }

      this.notifyFinished();
   }

   private void main() {
      this.mWebSocket.onWritingThreadStarted();

      while (true) {
         int var1 = this.waitForFrames();
         if (var1 == 1) {
            break;
         }

         if (var1 == 3) {
            this.flushIgnoreError();
         } else if (var1 != 2) {
            try { if (false) throw (WebSocketException)null;
               this.sendFrames(false);
            } catch (WebSocketException var4) {
               break;
            }
         }
      }

      try { if (false) throw (WebSocketException)null;
         this.sendFrames(true);
      } catch (WebSocketException var3) {
      }
   }

   public void requestStop() {
      synchronized (this) {
         this.mStopRequested = true;
         this.notifyAll();
      }
   }

   public boolean queueFrame(WebSocketFrame var1) {
      synchronized (this) {
         while (true) {
            if (this.mStopped) {
               return false;
            }

            if (this.mStopRequested || this.mCloseFrame != null || var1.isControlFrame()) {
               break;
            }

            int var3 = this.mWebSocket.getFrameQueueSize();
            if (var3 == 0 || this.mFrames.size() < var3) {
               break;
            }

            try {
               this.wait();
            } catch (InterruptedException var6) {
            }
         }

         if (isHighPriorityFrame(var1)) {
            this.addHighPriorityFrame(var1);
         } else {
            this.mFrames.addLast(var1);
         }

         this.notifyAll();
         return true;
      }
   }

   private static boolean isHighPriorityFrame(WebSocketFrame var0) {
      return var0.isPingFrame() || var0.isPongFrame();
   }

   private void addHighPriorityFrame(WebSocketFrame var1) {
      int var2 = 0;

      for (WebSocketFrame var4 : this.mFrames) {
         if (!isHighPriorityFrame(var4)) {
            break;
         }

         var2++;
      }

      this.mFrames.add(var2, var1);
   }

   public void queueFlush() {
      synchronized (this) {
         this.mFlushNeeded = true;
         this.notifyAll();
      }
   }

   private void flushIgnoreError() {
      try { if (false) throw (IOException)null;
         this.flush();
      } catch (IOException var2) {
      }
   }

   private void flush() { try {
      this.mWebSocket.getOutput().flush();
    } catch (Throwable _st) { throw WritingThread._sneakyThrow(_st); } }

   private int waitForFrames() {
      synchronized (this) {
         if (this.mStopRequested) {
            return 1;
         }

         if (this.mCloseFrame != null) {
            return 1;
         }

         if (this.mFrames.size() == 0) {
            if (this.mFlushNeeded) {
               this.mFlushNeeded = false;
               return 3;
            }

            try {
               this.wait();
            } catch (InterruptedException var4) {
            }
         }

         if (this.mStopRequested) {
            return 1;
         }

         if (this.mFrames.size() == 0) {
            if (this.mFlushNeeded) {
               this.mFlushNeeded = false;
               return 3;
            } else {
               return 2;
            }
         } else {
            return 0;
         }
      }
   }

   private void sendFrames(boolean var1) {
      long var2 = System.currentTimeMillis();

      while (true) {
         WebSocketFrame var4;
         synchronized (this) {
            var4 = this.mFrames.poll();
            this.notifyAll();
            if (var4 == null) {
               break;
            }
         }

         this.sendFrame(var4);
         if (var4.isPingFrame() || var4.isPongFrame()) {
            this.doFlush();
            var2 = System.currentTimeMillis();
         } else if (this.isFlushNeeded(var1)) {
            var2 = this.flushIfLongInterval(var2);
         }
      }

      if (this.isFlushNeeded(var1)) {
         this.doFlush();
      }
   }

   private boolean isFlushNeeded(boolean var1) {
      return var1 || this.mWebSocket.isAutoFlush() || this.mFlushNeeded || this.mCloseFrame != null;
   }

   private long flushIfLongInterval(long var1) {
      long var3 = System.currentTimeMillis();
      if (1000L < var3 - var1) {
         this.doFlush();
         return var3;
      } else {
         return var1;
      }
   }

   private void doFlush() { try {
      try { if (false) throw (IOException)null;
         this.flush();
         synchronized (this) {
            this.mFlushNeeded = false;
         }
      } catch (IOException var5) {
         WebSocketException var2 = new WebSocketException(WebSocketError.FLUSH_ERROR, "Flushing frames to the server failed: " + var5.getMessage(), var5);
         ListenerManager var3 = this.mWebSocket.getListenerManager();
         var3.callOnError(var2);
         var3.callOnSendError(var2, null);
         throw var2;
      }
    } catch (Throwable _st) { throw WritingThread._sneakyThrow(_st); } }

   private void sendFrame(WebSocketFrame var1) { try {
      var1 = WebSocketFrame.compressFrame(var1, this.mPMCE);
      this.mWebSocket.getListenerManager().callOnSendingFrame(var1);
      boolean var2 = false;
      if (this.mCloseFrame != null) {
         var2 = true;
      } else if (var1.isCloseFrame()) {
         this.mCloseFrame = var1;
      }

      if (var2) {
         this.mWebSocket.getListenerManager().callOnFrameUnsent(var1);
      } else {
         if (var1.isCloseFrame()) {
            this.changeToClosing();
         }

         try { if (false) throw (IOException)null;
            this.mWebSocket.getOutput().write(var1);
         } catch (IOException var6) {
            WebSocketException var4 = new WebSocketException(
               WebSocketError.IO_ERROR_IN_WRITING, "An I/O error occurred when a frame was tried to be sent: " + var6.getMessage(), var6
            );
            ListenerManager var5 = this.mWebSocket.getListenerManager();
            var5.callOnError(var4);
            var5.callOnSendError(var4, var1);
            throw var4;
         }

         this.mWebSocket.getListenerManager().callOnFrameSent(var1);
      }
    } catch (Throwable _st) { throw WritingThread._sneakyThrow(_st); } }

   private void changeToClosing() {
      StateManager var1 = this.mWebSocket.getStateManager();
      boolean var2 = false;
      synchronized (var1) {
         WebSocketState var4 = var1.getState();
         if (var4 != WebSocketState.CLOSING && var4 != WebSocketState.CLOSED) {
            var1.changeToClosing(CloseInitiator.CLIENT);
            var2 = true;
         }
      }

      if (var2) {
         this.mWebSocket.getListenerManager().callOnStateChanged(WebSocketState.CLOSING);
      }
   }

   private void notifyFinished() {
      this.mWebSocket.onWritingThreadFinished(this.mCloseFrame);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
