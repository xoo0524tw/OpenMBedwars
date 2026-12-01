package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class ListenerManager {
   private final WebSocket mWebSocket;
   private final List<WebSocketListener> mListeners = new ArrayList<>();
   private boolean mSyncNeeded = true;
   private List<WebSocketListener> mCopiedListeners;

   public ListenerManager(WebSocket var1) {
      this.mWebSocket = var1;
   }

   public List<WebSocketListener> getListeners() {
      return this.mListeners;
   }

   public void addListener(WebSocketListener var1) {
      if (var1 != null) {
         synchronized (this.mListeners) {
            this.mListeners.add(var1);
            this.mSyncNeeded = true;
         }
      }
   }

   public void addListeners(List<WebSocketListener> var1) {
      if (var1 != null) {
         synchronized (this.mListeners) {
            for (WebSocketListener var4 : var1) {
               if (var4 != null) {
                  this.mListeners.add(var4);
                  this.mSyncNeeded = true;
               }
            }
         }
      }
   }

   public void removeListener(WebSocketListener var1) {
      if (var1 != null) {
         synchronized (this.mListeners) {
            if (this.mListeners.remove(var1)) {
               this.mSyncNeeded = true;
            }
         }
      }
   }

   public void removeListeners(List<WebSocketListener> var1) {
      if (var1 != null) {
         synchronized (this.mListeners) {
            for (WebSocketListener var4 : var1) {
               if (var4 != null && this.mListeners.remove(var4)) {
                  this.mSyncNeeded = true;
               }
            }
         }
      }
   }

   public void clearListeners() {
      synchronized (this.mListeners) {
         if (this.mListeners.size() != 0) {
            this.mListeners.clear();
            this.mCopiedListeners = null;
            this.mSyncNeeded = true;
         }
      }
   }

   private List<WebSocketListener> getSynchronizedListeners() {
      synchronized (this.mListeners) {
         if (!this.mSyncNeeded) {
            return this.mCopiedListeners;
         }

         ArrayList var2 = new ArrayList(this.mListeners.size());

         for (WebSocketListener var4 : this.mListeners) {
            var2.add(var4);
         }

         this.mCopiedListeners = var2;
         this.mSyncNeeded = false;
         return var2;
      }
   }

   public void callOnStateChanged(WebSocketState var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onStateChanged(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnConnected(Map<String, List<String>> var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onConnected(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnConnectError(WebSocketException var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onConnectError(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnDisconnected(WebSocketFrame var1, WebSocketFrame var2, boolean var3) {
      for (WebSocketListener var5 : this.getSynchronizedListeners()) {
         try {
            var5.onDisconnected(this.mWebSocket, var1, var2, var3);
         } catch (Throwable var7) {
            this.callHandleCallbackError(var5, var7);
         }
      }
   }

   public void callOnFrame(WebSocketFrame var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onFrame(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnContinuationFrame(WebSocketFrame var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onContinuationFrame(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnTextFrame(WebSocketFrame var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onTextFrame(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnBinaryFrame(WebSocketFrame var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onBinaryFrame(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnCloseFrame(WebSocketFrame var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onCloseFrame(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnPingFrame(WebSocketFrame var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onPingFrame(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnPongFrame(WebSocketFrame var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onPongFrame(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnTextMessage(String var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onTextMessage(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnTextMessage(byte[] var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onTextMessage(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnBinaryMessage(byte[] var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onBinaryMessage(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnSendingFrame(WebSocketFrame var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onSendingFrame(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnFrameSent(WebSocketFrame var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onFrameSent(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnFrameUnsent(WebSocketFrame var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onFrameUnsent(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnThreadCreated(ThreadType var1, Thread var2) {
      for (WebSocketListener var4 : this.getSynchronizedListeners()) {
         try {
            var4.onThreadCreated(this.mWebSocket, var1, var2);
         } catch (Throwable var6) {
            this.callHandleCallbackError(var4, var6);
         }
      }
   }

   public void callOnThreadStarted(ThreadType var1, Thread var2) {
      for (WebSocketListener var4 : this.getSynchronizedListeners()) {
         try {
            var4.onThreadStarted(this.mWebSocket, var1, var2);
         } catch (Throwable var6) {
            this.callHandleCallbackError(var4, var6);
         }
      }
   }

   public void callOnThreadStopping(ThreadType var1, Thread var2) {
      for (WebSocketListener var4 : this.getSynchronizedListeners()) {
         try {
            var4.onThreadStopping(this.mWebSocket, var1, var2);
         } catch (Throwable var6) {
            this.callHandleCallbackError(var4, var6);
         }
      }
   }

   public void callOnError(WebSocketException var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onError(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   public void callOnFrameError(WebSocketException var1, WebSocketFrame var2) {
      for (WebSocketListener var4 : this.getSynchronizedListeners()) {
         try {
            var4.onFrameError(this.mWebSocket, var1, var2);
         } catch (Throwable var6) {
            this.callHandleCallbackError(var4, var6);
         }
      }
   }

   public void callOnMessageError(WebSocketException var1, List<WebSocketFrame> var2) {
      for (WebSocketListener var4 : this.getSynchronizedListeners()) {
         try {
            var4.onMessageError(this.mWebSocket, var1, var2);
         } catch (Throwable var6) {
            this.callHandleCallbackError(var4, var6);
         }
      }
   }

   public void callOnMessageDecompressionError(WebSocketException var1, byte[] var2) {
      for (WebSocketListener var4 : this.getSynchronizedListeners()) {
         try {
            var4.onMessageDecompressionError(this.mWebSocket, var1, var2);
         } catch (Throwable var6) {
            this.callHandleCallbackError(var4, var6);
         }
      }
   }

   public void callOnTextMessageError(WebSocketException var1, byte[] var2) {
      for (WebSocketListener var4 : this.getSynchronizedListeners()) {
         try {
            var4.onTextMessageError(this.mWebSocket, var1, var2);
         } catch (Throwable var6) {
            this.callHandleCallbackError(var4, var6);
         }
      }
   }

   public void callOnSendError(WebSocketException var1, WebSocketFrame var2) {
      for (WebSocketListener var4 : this.getSynchronizedListeners()) {
         try {
            var4.onSendError(this.mWebSocket, var1, var2);
         } catch (Throwable var6) {
            this.callHandleCallbackError(var4, var6);
         }
      }
   }

   public void callOnUnexpectedError(WebSocketException var1) {
      for (WebSocketListener var3 : this.getSynchronizedListeners()) {
         try {
            var3.onUnexpectedError(this.mWebSocket, var1);
         } catch (Throwable var5) {
            this.callHandleCallbackError(var3, var5);
         }
      }
   }

   private void callHandleCallbackError(WebSocketListener var1, Throwable var2) {
      try {
         var1.handleCallbackError(this.mWebSocket, var2);
      } catch (Throwable var4) {
      }
   }

   public void callOnSendingHandshake(String var1, List<String[]> var2) {
      for (WebSocketListener var4 : this.getSynchronizedListeners()) {
         try {
            var4.onSendingHandshake(this.mWebSocket, var1, var2);
         } catch (Throwable var6) {
            this.callHandleCallbackError(var4, var6);
         }
      }
   }
}
