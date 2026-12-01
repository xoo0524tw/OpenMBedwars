package de.marcely.bedwars.network.web;

import de.marcely.bedwars.network.web.WebConnection.DisconnectReason;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import lombok.Generated;
import de.marcely.bedwars.compat.PlatformUtil;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.module.ModuleInfo;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.network.web.packet.WebPacket;
import de.marcely.bedwars.network.web.packet.library.WebDownloadLibraryPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginPlatformPacket;
import de.marcely.bedwars.network.web.packet.login.WebLoginState;

public final class WebProtocolManager {
   public static final byte PROTOCOL_VERSION = 6;
   public static final String PLUGIN_VERSION = "5.5.9.1";
   private static final String AUTH_KEY = "YB3xT9foZAyCrvnN";
   private final WebConnection connection;
   private final WebPacketReceiveDuplex receiveDuplex;
   private WebLoginState loginState;
   public final Map<Byte, DownloadCallback> downloadCallbacks = new HashMap<>();
   private byte nextRequestId = -127;

   public WebProtocolManager(WebConnection var1) {
      this.connection = var1;
      this.receiveDuplex = new WebPacketReceiveDuplex();
      this.receiveDuplex.getHandlers().add(new BasicWebPacketReceiveHandler(this));
      this.loginState = WebLoginState.DISCONNECTED;
   }

   public void disconnect(DisconnectReason var1) {
      this.setLoginState(WebLoginState.DISCONNECTED);
      if (var1 != null) {
         this.connection.disconnect(var1);
      }
   }

   public void run() {
      this.setLoginState(WebLoginState.LOGIN_1);
      WebLoginPacket var1 = new WebLoginPacket();
      var1.protocolVersion = 6;
      var1.pluginVersion = "5.5.9.1";
      var1.authKey = "YB3xT9foZAyCrvnN";
      var1.buildSignature = Util.getBuildSignature();
      var1.platformType = 0;
      var1.jarMetadata = Util.readJarMetadata(false);
      this.sendPacket(var1);
      WebLoginPlatformPacket var2 = new WebLoginPlatformPacket();
      var2.buildInfoJson = PlatformUtil.getBuildInfoJson();
      this.sendPacket(var2);
   }

   public void setLoginState(WebLoginState var1) {
      this.loginState = var1;
   }

   public void onBinaryMessage(byte[] var1) {
      try {
         WebPacket var2 = WebPacket.read(new ExpandedDataInputStream(new ByteArrayInputStream(var1)));
         if (var2 != null) {
            this.receiveDuplex.dispatch(var2, this.loginState);
         } else {
            Console.warnWebService("Received unknown message with the ID '" + var1[0] + "'");
         }
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public void sendPacket(WebPacket var1) {
      ByteArrayOutputStream var2 = new ByteArrayOutputStream();

      try {
         var1.write(new ExpandedDataOutputStream(var2));
         this.connection.getWebSocket().sendBinary(var2.toByteArray());
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }

   public void downloadModule(ModuleInfo var1, DownloadCallback var2) {
      byte var3 = this.nextRequestId++;
      this.downloadCallbacks.put(var3, var2);
      WebDownloadLibraryPacket var4 = new WebDownloadLibraryPacket();
      var4.moduleId = var1.id;
      var4.version = var1.version;
      var4.checksum = var1.checksum;
      var4.requestId = var3;
      this.sendPacket(var4);
   }

   @Generated
   public WebConnection getConnection() {
      return this.connection;
   }

   @Generated
   public WebPacketReceiveDuplex getReceiveDuplex() {
      return this.receiveDuplex;
   }

   @Generated
   public WebLoginState getLoginState() {
      return this.loginState;
   }
}
