package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import de.marcely.bedwars.libraries.com.neovisionaries.ws.client.StateManager.CloseInitiator;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

class ReadingThread extends WebSocketThread {
   private boolean mStopRequested;
   private WebSocketFrame mCloseFrame;
   private List<WebSocketFrame> mContinuation = new ArrayList<>();
   private final PerMessageCompressionExtension mPMCE;
   private Object mCloseLock = new Object();
   private Timer mCloseTimer;
   private ReadingThread.CloseTask mCloseTask;
   private long mCloseDelay;
   private boolean mNotWaitForCloseFrame;

   public ReadingThread(WebSocket var1) {
      super("ReadingThread", var1, ThreadType.READING_THREAD);
      this.mPMCE = var1.getPerMessageCompressionExtension();
   }

   @Override
   public void runMain() {
      try {
         this.main();
      } catch (Throwable var4) {
         WebSocketException var2 = new WebSocketException(
            WebSocketError.UNEXPECTED_ERROR_IN_READING_THREAD, "An uncaught throwable was detected in the reading thread: " + var4.getMessage(), var4
         );
         ListenerManager var3 = this.mWebSocket.getListenerManager();
         var3.callOnError(var2);
         var3.callOnUnexpectedError(var2);
      }

      this.notifyFinished();
   }

   private void main() {
      this.mWebSocket.onReadingThreadStarted();

      boolean var2;
      do {
         synchronized (this) {
            if (this.mStopRequested) {
               break;
            }
         }

         WebSocketFrame var1 = this.readFrame();
         if (var1 == null) {
            break;
         }

         var2 = this.handleFrame(var1);
      } while (var2);

      this.waitForCloseFrame();
      this.cancelClose();
   }

   void requestStop(long var1) {
      synchronized (this) {
         if (this.mStopRequested) {
            return;
         }

         this.mStopRequested = true;
      }

      this.interrupt();
      this.mCloseDelay = var1;
      this.scheduleClose();
   }

   private void callOnFrame(WebSocketFrame var1) {
      this.mWebSocket.getListenerManager().callOnFrame(var1);
   }

   private void callOnContinuationFrame(WebSocketFrame var1) {
      this.mWebSocket.getListenerManager().callOnContinuationFrame(var1);
   }

   private void callOnTextFrame(WebSocketFrame var1) {
      this.mWebSocket.getListenerManager().callOnTextFrame(var1);
   }

   private void callOnBinaryFrame(WebSocketFrame var1) {
      this.mWebSocket.getListenerManager().callOnBinaryFrame(var1);
   }

   private void callOnCloseFrame(WebSocketFrame var1) {
      this.mWebSocket.getListenerManager().callOnCloseFrame(var1);
   }

   private void callOnPingFrame(WebSocketFrame var1) {
      this.mWebSocket.getListenerManager().callOnPingFrame(var1);
   }

   private void callOnPongFrame(WebSocketFrame var1) {
      this.mWebSocket.getListenerManager().callOnPongFrame(var1);
   }

   private void callOnTextMessage(byte[] var1) {
      if (this.mWebSocket.isDirectTextMessage()) {
         this.mWebSocket.getListenerManager().callOnTextMessage(var1);
      } else {
         try {
            String var2 = Misc.toStringUTF8(var1);
            this.callOnTextMessage(var2);
         } catch (Throwable var4) {
            WebSocketException var3 = new WebSocketException(
               WebSocketError.TEXT_MESSAGE_CONSTRUCTION_ERROR, "Failed to convert payload data into a string: " + var4.getMessage(), var4
            );
            this.callOnError(var3);
            this.callOnTextMessageError(var3, var1);
         }
      }
   }

   private void callOnTextMessage(String var1) {
      this.mWebSocket.getListenerManager().callOnTextMessage(var1);
   }

   private void callOnBinaryMessage(byte[] var1) {
      this.mWebSocket.getListenerManager().callOnBinaryMessage(var1);
   }

   private void callOnError(WebSocketException var1) {
      this.mWebSocket.getListenerManager().callOnError(var1);
   }

   private void callOnFrameError(WebSocketException var1, WebSocketFrame var2) {
      this.mWebSocket.getListenerManager().callOnFrameError(var1, var2);
   }

   private void callOnMessageError(WebSocketException var1, List<WebSocketFrame> var2) {
      this.mWebSocket.getListenerManager().callOnMessageError(var1, var2);
   }

   private void callOnMessageDecompressionError(WebSocketException var1, byte[] var2) {
      this.mWebSocket.getListenerManager().callOnMessageDecompressionError(var1, var2);
   }

   private void callOnTextMessageError(WebSocketException var1, byte[] var2) {
      this.mWebSocket.getListenerManager().callOnTextMessageError(var1, var2);
   }

   private WebSocketFrame readFrame() {
      WebSocketFrame var1 = null;
      WebSocketException var2 = null;

      try { if (false) throw (InterruptedIOException)null; if (false) throw (IOException)null; if (false) throw (WebSocketException)null;
         var1 = this.mWebSocket.getInput().readFrame();
         this.verifyFrame(var1);
         return var1;
      } catch (InterruptedIOException var5) {
         if (this.mStopRequested) {
            return null;
         }

         var2 = new WebSocketException(
            WebSocketError.INTERRUPTED_IN_READING, "Interruption occurred while a frame was being read from the web socket: " + var5.getMessage(), var5
         );
      } catch (IOException var6) {
         if (this.mStopRequested && this.isInterrupted()) {
            return null;
         }

         var2 = new WebSocketException(
            WebSocketError.IO_ERROR_IN_READING, "An I/O error occurred while a frame was being read from the web socket: " + var6.getMessage(), var6
         );
      } catch (WebSocketException var7) {
         var2 = var7;
      }

      boolean var3 = true;
      if (var2 instanceof NoMoreFrameException) {
         this.mNotWaitForCloseFrame = true;
         if (this.mWebSocket.isMissingCloseFrameAllowed()) {
            var3 = false;
         }
      }

      if (var3) {
         this.callOnError(var2);
         this.callOnFrameError(var2, var1);
      }

      WebSocketFrame var4 = this.createCloseFrame(var2);
      this.mWebSocket.sendFrame(var4);
      return null;
   }

   private void verifyFrame(WebSocketFrame var1) {
      this.verifyReservedBits(var1);
      this.verifyFrameOpcode(var1);
      this.verifyFrameMask(var1);
      this.verifyFrameFragmentation(var1);
      this.verifyFrameSize(var1);
   }

   private void verifyReservedBits(WebSocketFrame var1) {
      if (!this.mWebSocket.isExtended()) {
         this.verifyReservedBit1(var1);
         this.verifyReservedBit2(var1);
         this.verifyReservedBit3(var1);
      }
   }

   private void verifyReservedBit1(WebSocketFrame var1) { try {
      if (this.mPMCE != null) {
         boolean var2 = this.verifyReservedBit1ForPMCE(var1);
         if (var2) {
            return;
         }
      }

      if (var1.getRsv1()) {
         throw new WebSocketException(WebSocketError.UNEXPECTED_RESERVED_BIT, "The RSV1 bit of a frame is set unexpectedly.");
      }
    } catch (Throwable _st) { throw ReadingThread._sneakyThrow(_st); } }

   private boolean verifyReservedBit1ForPMCE(WebSocketFrame var1) {
      return var1.isTextFrame() || var1.isBinaryFrame();
   }

   private void verifyReservedBit2(WebSocketFrame var1) { try {
      if (var1.getRsv2()) {
         throw new WebSocketException(WebSocketError.UNEXPECTED_RESERVED_BIT, "The RSV2 bit of a frame is set unexpectedly.");
      }
    } catch (Throwable _st) { throw ReadingThread._sneakyThrow(_st); } }

   private void verifyReservedBit3(WebSocketFrame var1) { try {
      if (var1.getRsv3()) {
         throw new WebSocketException(WebSocketError.UNEXPECTED_RESERVED_BIT, "The RSV3 bit of a frame is set unexpectedly.");
      }
    } catch (Throwable _st) { throw ReadingThread._sneakyThrow(_st); } }

   private void verifyFrameOpcode(WebSocketFrame var1) { try {
      switch (var1.getOpcode()) {
         case 0:
         case 1:
         case 2:
         case 8:
         case 9:
         case 10:
            return;
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         default:
            if (!this.mWebSocket.isExtended()) {
               throw new WebSocketException(WebSocketError.UNKNOWN_OPCODE, "A frame has an unknown opcode: 0x" + Integer.toHexString(var1.getOpcode()));
            }
      }
    } catch (Throwable _st) { throw ReadingThread._sneakyThrow(_st); } }

   private void verifyFrameMask(WebSocketFrame var1) { try {
      if (var1.getMask()) {
         throw new WebSocketException(WebSocketError.FRAME_MASKED, "A frame from the server is masked.");
      }
    } catch (Throwable _st) { throw ReadingThread._sneakyThrow(_st); } }

   private void verifyFrameFragmentation(WebSocketFrame var1) { try {
      if (var1.isControlFrame()) {
         if (!var1.getFin()) {
            throw new WebSocketException(WebSocketError.FRAGMENTED_CONTROL_FRAME, "A control frame is fragmented.");
         }
      } else {
         boolean var2 = this.mContinuation.size() != 0;
         if (var1.isContinuationFrame()) {
            if (!var2) {
               throw new WebSocketException(
                  WebSocketError.UNEXPECTED_CONTINUATION_FRAME, "A continuation frame was detected although a continuation had not started."
               );
            }
         } else {
            if (var2) {
               throw new WebSocketException(
                  WebSocketError.CONTINUATION_NOT_CLOSED, "A non-control frame was detected although the existing continuation had not been closed."
               );
            }
         }
      }
    } catch (Throwable _st) { throw ReadingThread._sneakyThrow(_st); } }

   private void verifyFrameSize(WebSocketFrame var1) { try {
      if (var1.isControlFrame()) {
         byte[] var2 = var1.getPayload();
         if (var2 != null) {
            if (125 < var2.length) {
               throw new WebSocketException(
                  WebSocketError.TOO_LONG_CONTROL_FRAME_PAYLOAD, "The payload size of a control frame exceeds the maximum size (125 bytes): " + var2.length
               );
            }
         }
      }
    } catch (Throwable _st) { throw ReadingThread._sneakyThrow(_st); } }

   private WebSocketFrame createCloseFrame(WebSocketException var1) {
      short var2;
      switch (var1.getError()) {
         case INSUFFICENT_DATA:
         case INVALID_PAYLOAD_LENGTH:
         case NO_MORE_FRAME:
            var2 = 1002;
            break;
         case TOO_LONG_PAYLOAD:
         case INSUFFICIENT_MEMORY_FOR_PAYLOAD:
            var2 = 1009;
            break;
         case NON_ZERO_RESERVED_BITS:
         case UNEXPECTED_RESERVED_BIT:
         case UNKNOWN_OPCODE:
         case FRAME_MASKED:
         case FRAGMENTED_CONTROL_FRAME:
         case UNEXPECTED_CONTINUATION_FRAME:
         case CONTINUATION_NOT_CLOSED:
         case TOO_LONG_CONTROL_FRAME_PAYLOAD:
            var2 = 1002;
            break;
         case INTERRUPTED_IN_READING:
         case IO_ERROR_IN_READING:
            var2 = 1008;
            break;
         default:
            var2 = 1008;
      }

      return WebSocketFrame.createCloseFrame(var2, var1.getMessage());
   }

   private boolean handleFrame(WebSocketFrame var1) {
      this.callOnFrame(var1);
      switch (var1.getOpcode()) {
         case 0:
            return this.handleContinuationFrame(var1);
         case 1:
            return this.handleTextFrame(var1);
         case 2:
            return this.handleBinaryFrame(var1);
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         default:
            return true;
         case 8:
            return this.handleCloseFrame(var1);
         case 9:
            return this.handlePingFrame(var1);
         case 10:
            return this.handlePongFrame(var1);
      }
   }

   private boolean handleContinuationFrame(WebSocketFrame var1) {
      this.callOnContinuationFrame(var1);
      this.mContinuation.add(var1);
      if (!var1.getFin()) {
         return true;
      }

      byte[] var2 = this.getMessage(this.mContinuation);
      if (var2 == null) {
         return false;
      }

      if (this.mContinuation.get(0).isTextFrame()) {
         this.callOnTextMessage(var2);
      } else {
         this.callOnBinaryMessage(var2);
      }

      this.mContinuation.clear();
      return true;
   }

   private byte[] getMessage(List<WebSocketFrame> var1) {
      byte[] var2 = this.concatenatePayloads(this.mContinuation);
      if (var2 == null) {
         return null;
      }

      if (this.mPMCE != null && ((WebSocketFrame)var1.get(0)).getRsv1()) {
         var2 = this.decompress(var2);
      }

      return var2;
   }

   private byte[] concatenatePayloads(List<WebSocketFrame> var1) {
      Throwable var2;
      try {
         ByteArrayOutputStream var9 = new ByteArrayOutputStream();

         for (WebSocketFrame var5 : var1) {
            byte[] var6 = var5.getPayload();
            if (var6 != null && var6.length != 0) {
               var9.write(var6);
            }
         }

         return var9.toByteArray();
      } catch (IOException var7) {
         var2 = var7;
      } catch (OutOfMemoryError var8) {
         var2 = var8;
      }

      WebSocketException var3 = new WebSocketException(
         WebSocketError.MESSAGE_CONSTRUCTION_ERROR, "Failed to concatenate payloads of multiple frames to construct a message: " + var2.getMessage(), var2
      );
      this.callOnError(var3);
      this.callOnMessageError(var3, var1);
      WebSocketFrame var4 = WebSocketFrame.createCloseFrame(1009, var3.getMessage());
      this.mWebSocket.sendFrame(var4);
      return null;
   }

   private byte[] getMessage(WebSocketFrame var1) {
      byte[] var2 = var1.getPayload();
      if (this.mPMCE != null && var1.getRsv1()) {
         var2 = this.decompress(var2);
      }

      return var2;
   }

   private byte[] decompress(byte[] var1) {
      try { if (false) throw (WebSocketException)null;
         return this.mPMCE.decompress(var1);
      } catch (WebSocketException var4) {
         this.callOnError(var4);
         this.callOnMessageDecompressionError(var4, var1);
         WebSocketFrame var3 = WebSocketFrame.createCloseFrame(1003, var4.getMessage());
         this.mWebSocket.sendFrame(var3);
         return null;
      }
   }

   private boolean handleTextFrame(WebSocketFrame var1) {
      this.callOnTextFrame(var1);
      if (!var1.getFin()) {
         this.mContinuation.add(var1);
         return true;
      } else {
         byte[] var2 = this.getMessage(var1);
         this.callOnTextMessage(var2);
         return true;
      }
   }

   private boolean handleBinaryFrame(WebSocketFrame var1) {
      this.callOnBinaryFrame(var1);
      if (!var1.getFin()) {
         this.mContinuation.add(var1);
         return true;
      } else {
         byte[] var2 = this.getMessage(var1);
         this.callOnBinaryMessage(var2);
         return true;
      }
   }

   private boolean handleCloseFrame(WebSocketFrame var1) {
      StateManager var2 = this.mWebSocket.getStateManager();
      this.mCloseFrame = var1;
      boolean var3 = false;
      synchronized (var2) {
         WebSocketState var5 = var2.getState();
         if (var5 != WebSocketState.CLOSING && var5 != WebSocketState.CLOSED) {
            var2.changeToClosing(CloseInitiator.SERVER);
            this.mWebSocket.sendFrame(var1);
            var3 = true;
         }
      }

      if (var3) {
         this.mWebSocket.getListenerManager().callOnStateChanged(WebSocketState.CLOSING);
      }

      this.callOnCloseFrame(var1);
      return false;
   }

   private boolean handlePingFrame(WebSocketFrame var1) {
      this.callOnPingFrame(var1);
      WebSocketFrame var2 = WebSocketFrame.createPongFrame(var1.getPayload());
      this.mWebSocket.sendFrame(var2);
      return true;
   }

   private boolean handlePongFrame(WebSocketFrame var1) {
      this.callOnPongFrame(var1);
      return true;
   }

   private void waitForCloseFrame() {
      if (!this.mNotWaitForCloseFrame) {
         if (this.mCloseFrame == null) {
            WebSocketFrame var1 = null;
            this.scheduleClose();

            do {
               try {
                  var1 = this.mWebSocket.getInput().readFrame();
               } catch (Throwable var3) {
                  break;
               }

               if (var1.isCloseFrame()) {
                  this.mCloseFrame = var1;
                  break;
               }
            } while (!this.isInterrupted());
         }
      }
   }

   private void notifyFinished() {
      this.mWebSocket.onReadingThreadFinished(this.mCloseFrame);
   }

   private void scheduleClose() {
      synchronized (this.mCloseLock) {
         this.cancelCloseTask();
         this.scheduleCloseTask();
      }
   }

   private void scheduleCloseTask() {
      this.mCloseTask = new ReadingThread.CloseTask();
      this.mCloseTimer = new Timer("ReadingThreadCloseTimer");
      this.mCloseTimer.schedule(this.mCloseTask, this.mCloseDelay);
   }

   private void cancelClose() {
      synchronized (this.mCloseLock) {
         this.cancelCloseTask();
      }
   }

   private void cancelCloseTask() {
      if (this.mCloseTimer != null) {
         this.mCloseTimer.cancel();
         this.mCloseTimer = null;
      }

      if (this.mCloseTask != null) {
         this.mCloseTask.cancel();
         this.mCloseTask = null;
      }
   }

   class CloseTask extends TimerTask {
      private CloseTask() {
      }

      @Override
      public void run() {
         try {
            Socket var1 = ReadingThread.this.mWebSocket.getSocket();
            if (var1 != null) {
               var1.close();
            }
         } catch (Throwable var2) {
         }
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
