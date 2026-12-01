package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.util.List;
import java.util.Map;

public class WebSocketAdapter implements WebSocketListener {
   public void onStateChanged(WebSocket var1, WebSocketState var2) {
   }

   public void onConnected(WebSocket var1, Map<String, List<String>> var2) {
   }

   public void onConnectError(WebSocket var1, WebSocketException var2) {
   }

   public void onDisconnected(WebSocket var1, WebSocketFrame var2, WebSocketFrame var3, boolean var4) {
   }

   public void onFrame(WebSocket var1, WebSocketFrame var2) {
   }

   public void onContinuationFrame(WebSocket var1, WebSocketFrame var2) {
   }

   public void onTextFrame(WebSocket var1, WebSocketFrame var2) {
   }

   public void onBinaryFrame(WebSocket var1, WebSocketFrame var2) {
   }

   public void onCloseFrame(WebSocket var1, WebSocketFrame var2) {
   }

   public void onPingFrame(WebSocket var1, WebSocketFrame var2) {
   }

   public void onPongFrame(WebSocket var1, WebSocketFrame var2) {
   }

   public void onTextMessage(WebSocket var1, String var2) {
   }

   public void onTextMessage(WebSocket var1, byte[] var2) {
   }

   public void onBinaryMessage(WebSocket var1, byte[] var2) {
   }

   public void onSendingFrame(WebSocket var1, WebSocketFrame var2) {
   }

   public void onFrameSent(WebSocket var1, WebSocketFrame var2) {
   }

   public void onFrameUnsent(WebSocket var1, WebSocketFrame var2) {
   }

   public void onError(WebSocket var1, WebSocketException var2) {
   }

   public void onFrameError(WebSocket var1, WebSocketException var2, WebSocketFrame var3) {
   }

   public void onMessageError(WebSocket var1, WebSocketException var2, List<WebSocketFrame> var3) {
   }

   public void onMessageDecompressionError(WebSocket var1, WebSocketException var2, byte[] var3) {
   }

   public void onTextMessageError(WebSocket var1, WebSocketException var2, byte[] var3) {
   }

   public void onSendError(WebSocket var1, WebSocketException var2, WebSocketFrame var3) {
   }

   public void onUnexpectedError(WebSocket var1, WebSocketException var2) {
   }

   public void handleCallbackError(WebSocket var1, Throwable var2) {
   }

   public void onSendingHandshake(WebSocket var1, String var2, List<String[]> var3) {
   }

   public void onThreadCreated(WebSocket var1, ThreadType var2, Thread var3) {
   }

   public void onThreadStarted(WebSocket var1, ThreadType var2, Thread var3) {
   }

   public void onThreadStopping(WebSocket var1, ThreadType var2, Thread var3) {
   }
}
