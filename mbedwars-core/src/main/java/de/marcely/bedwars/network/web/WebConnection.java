package de.marcely.bedwars.network.web;

import de.marcely.bedwars.libraries.com.neovisionaries.ws.client.WebSocket;
import de.marcely.bedwars.libraries.com.neovisionaries.ws.client.WebSocketAdapter;
import de.marcely.bedwars.libraries.com.neovisionaries.ws.client.WebSocketException;
import de.marcely.bedwars.libraries.com.neovisionaries.ws.client.WebSocketFactory;
import de.marcely.bedwars.libraries.com.neovisionaries.ws.client.WebSocketFrame;
import java.net.URI;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import de.marcely.bedwars.core.module.ModuleInfo;

public abstract class WebConnection extends WebSocketAdapter {
   private final WebSocket webSocket;
   private final WebProtocolManager protocolManager;
   private boolean disconnected = false;

   public WebConnection(URI var1) {
      this.webSocket = new WebSocketFactory().createSocket(var1);
      this.protocolManager = new WebProtocolManager(this);
      this.webSocket.addListener(this);
   }

   public abstract void onAuthenticated();

   public abstract void handleDisconnect(WebConnection.DisconnectReason var1);

   public abstract void onAvailableModules(ModuleInfo[] var1);

   public abstract void onUpdateCheckResult(boolean var1, String var2);

   @Override
   public void onConnected(WebSocket var1, Map<String, List<String>> var2) {
      this.protocolManager.run();
   }

   @Override
   public void onDisconnected(WebSocket var1, WebSocketFrame var2, WebSocketFrame var3, boolean var4) {
      if (!this.disconnected) {
         try {
            if (var4) {
               this.handleDisconnect(WebConnection.DisconnectReason.REMOTE_DISCONNECT);
            } else {
               this.handleDisconnect(WebConnection.DisconnectReason.SELF_DISCONNECT);
            }
         } catch (Exception var6) {
            var6.printStackTrace();
         }

         this.disconnected = true;
      }
   }

   @Override
   public void onConnectError(WebSocket var1, WebSocketException var2) {
      var2.printStackTrace();
   }

   @Override
   public void onError(WebSocket var1, WebSocketException var2) {
      var2.printStackTrace();
   }

   @Override
   public void onBinaryMessage(WebSocket var1, byte[] var2) {
      this.protocolManager.onBinaryMessage(var2);
   }

   public boolean isOpen() {
      return this.webSocket.isOpen();
   }

   public void connect() {
      this.disconnected = false;

      try { if (false) throw (WebSocketException)null;
         this.webSocket.connect();
      } catch (WebSocketException var2) {
         var2.printStackTrace();
         this.handleDisconnect(WebConnection.DisconnectReason.CONNECT_ERROR);
      }
   }

   public void disconnect(WebConnection.DisconnectReason var1) {
      if (!this.disconnected) {
         try {
            this.handleDisconnect(var1);
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      }

      this.disconnected = true;
      this.protocolManager.disconnect(null);
      this.webSocket.disconnect();
   }

   @Generated
   public WebSocket getWebSocket() {
      return this.webSocket;
   }

   @Generated
   public WebProtocolManager getProtocolManager() {
      return this.protocolManager;
   }

   public enum DisconnectReason {
      LOGIN_FAIL_TIME_OUT,
      LOGIN_FAIL_BANNED,
      LOGIN_FAIL_ERROR,
      LOGIN_FAIL_UNSUPPORTED_PROTOCOL,
      LOGIN_FAIL_UNSUPPORTED_BEDWARS,
      SELF_DISCONNECT,
      REMOTE_DISCONNECT,
      CONNECT_ERROR,
      UNKNOWN;
   }
}
