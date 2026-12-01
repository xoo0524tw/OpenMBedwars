package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

public class WebSocketFactory {
   private final SocketFactorySettings mSocketFactorySettings;
   private final ProxySettings mProxySettings;
   private int mConnectionTimeout;
   private int mSocketTimeout;
   private DualStackMode mDualStackMode = DualStackMode.BOTH;
   private int mDualStackFallbackDelay = 250;
   private boolean mVerifyHostname = true;
   private String[] mServerNames;

   public WebSocketFactory() {
      this.mSocketFactorySettings = new SocketFactorySettings();
      this.mProxySettings = new ProxySettings(this);
   }

   public WebSocketFactory(WebSocketFactory var1) {
      if (var1 == null) {
         throw new IllegalArgumentException("The given WebSocketFactory is null");
      }

      this.mSocketFactorySettings = new SocketFactorySettings(var1.mSocketFactorySettings);
      this.mProxySettings = new ProxySettings(this, var1.mProxySettings);
      this.mConnectionTimeout = var1.mConnectionTimeout;
      this.mSocketTimeout = var1.mSocketTimeout;
      this.mDualStackMode = var1.mDualStackMode;
      this.mDualStackFallbackDelay = var1.mDualStackFallbackDelay;
      this.mVerifyHostname = var1.mVerifyHostname;
      if (var1.mServerNames != null) {
         this.mServerNames = new String[var1.mServerNames.length];
         System.arraycopy(var1.mServerNames, 0, this.mServerNames, 0, this.mServerNames.length);
      }
   }

   public SocketFactory getSocketFactory() {
      return this.mSocketFactorySettings.getSocketFactory();
   }

   public WebSocketFactory setSocketFactory(SocketFactory var1) {
      this.mSocketFactorySettings.setSocketFactory(var1);
      return this;
   }

   public SSLSocketFactory getSSLSocketFactory() {
      return this.mSocketFactorySettings.getSSLSocketFactory();
   }

   public WebSocketFactory setSSLSocketFactory(SSLSocketFactory var1) {
      this.mSocketFactorySettings.setSSLSocketFactory(var1);
      return this;
   }

   public SSLContext getSSLContext() {
      return this.mSocketFactorySettings.getSSLContext();
   }

   public WebSocketFactory setSSLContext(SSLContext var1) {
      this.mSocketFactorySettings.setSSLContext(var1);
      return this;
   }

   public ProxySettings getProxySettings() {
      return this.mProxySettings;
   }

   public int getConnectionTimeout() {
      return this.mConnectionTimeout;
   }

   public WebSocketFactory setConnectionTimeout(int var1) {
      if (var1 < 0) {
         throw new IllegalArgumentException("timeout value cannot be negative.");
      }

      this.mConnectionTimeout = var1;
      return this;
   }

   public int getSocketTimeout() {
      return this.mSocketTimeout;
   }

   public WebSocketFactory setSocketTimeout(int var1) {
      if (var1 < 0) {
         throw new IllegalArgumentException("timeout value cannot be negative.");
      }

      this.mSocketTimeout = var1;
      return this;
   }

   public DualStackMode getDualStackMode() {
      return this.mDualStackMode;
   }

   public WebSocketFactory setDualStackMode(DualStackMode var1) {
      this.mDualStackMode = var1;
      return this;
   }

   public int getDualStackFallbackDelay() {
      return this.mDualStackFallbackDelay;
   }

   public WebSocketFactory setDualStackFallbackDelay(int var1) {
      if (var1 < 0) {
         throw new IllegalArgumentException("delay value cannot be negative.");
      }

      this.mDualStackFallbackDelay = var1;
      return this;
   }

   public boolean getVerifyHostname() {
      return this.mVerifyHostname;
   }

   public WebSocketFactory setVerifyHostname(boolean var1) {
      this.mVerifyHostname = var1;
      return this;
   }

   public String[] getServerNames() {
      return this.mServerNames;
   }

   public WebSocketFactory setServerNames(String[] var1) {
      this.mServerNames = var1;
      return this;
   }

   public WebSocketFactory setServerName(String var1) {
      return this.setServerNames(new String[]{var1});
   }

   public WebSocket createSocket(String var1) {
      return this.createSocket(var1, this.getConnectionTimeout());
   }

   public WebSocket createSocket(String var1, int var2) {
      if (var1 == null) {
         throw new IllegalArgumentException("The given URI is null.");
      } else if (var2 < 0) {
         throw new IllegalArgumentException("The given timeout value is negative.");
      } else {
         return this.createSocket(URI.create(var1), var2);
      }
   }

   public WebSocket createSocket(URL var1) {
      return this.createSocket(var1, this.getConnectionTimeout());
   }

   public WebSocket createSocket(URL var1, int var2) {
      if (var1 == null) {
         throw new IllegalArgumentException("The given URL is null.");
      }

      if (var2 < 0) {
         throw new IllegalArgumentException("The given timeout value is negative.");
      }

      try {
         return this.createSocket(var1.toURI(), var2);
      } catch (URISyntaxException var4) {
         throw new IllegalArgumentException("Failed to convert the given URL into a URI.");
      }
   }

   public WebSocket createSocket(URI var1) {
      return this.createSocket(var1, this.getConnectionTimeout());
   }

   public WebSocket createSocket(URI var1, int var2) {
      if (var1 == null) {
         throw new IllegalArgumentException("The given URI is null.");
      }

      if (var2 < 0) {
         throw new IllegalArgumentException("The given timeout value is negative.");
      }

      String var3 = var1.getScheme();
      String var4 = var1.getUserInfo();
      String var5 = Misc.extractHost(var1);
      int var6 = var1.getPort();
      String var7 = var1.getRawPath();
      String var8 = var1.getRawQuery();
      return this.createSocket(var3, var4, var5, var6, var7, var8, var2);
   }

   private WebSocket createSocket(String var1, String var2, String var3, int var4, String var5, String var6, int var7) {
      boolean var8 = isSecureConnectionRequired(var1);
      if (var3 != null && var3.length() != 0) {
         var5 = determinePath(var5);
         SocketConnector var9 = this.createRawSocket(var3, var4, var8, var7);
         return this.createWebSocket(var8, var2, var3, var4, var5, var6, var9);
      } else {
         throw new IllegalArgumentException("The host part is empty.");
      }
   }

   private static boolean isSecureConnectionRequired(String var0) {
      if (var0 == null || var0.length() == 0) {
         throw new IllegalArgumentException("The scheme part is empty.");
      } else if ("wss".equalsIgnoreCase(var0) || "https".equalsIgnoreCase(var0)) {
         return true;
      } else if (!"ws".equalsIgnoreCase(var0) && !"http".equalsIgnoreCase(var0)) {
         throw new IllegalArgumentException("Bad scheme: " + var0);
      } else {
         return false;
      }
   }

   private static String determinePath(String var0) {
      if (var0 == null || var0.length() == 0) {
         return "/";
      } else {
         return var0.startsWith("/") ? var0 : "/" + var0;
      }
   }

   private SocketConnector createRawSocket(String var1, int var2, boolean var3, int var4) {
      var2 = determinePort(var2, var3);
      boolean var5 = this.mProxySettings.getHost() != null;
      return var5 ? this.createProxiedRawSocket(var1, var2, var3, var4) : this.createDirectRawSocket(var1, var2, var3, var4);
   }

   private SocketConnector createProxiedRawSocket(String var1, int var2, boolean var3, int var4) {
      int var5 = determinePort(this.mProxySettings.getPort(), this.mProxySettings.isSecure());
      SocketFactory var6 = this.mProxySettings.selectSocketFactory();
      Address var7 = new Address(this.mProxySettings.getHost(), var5);
      ProxyHandshaker var8 = new ProxyHandshaker(var1, var2, this.mProxySettings);
      SSLSocketFactory var9 = var3 ? (SSLSocketFactory)this.mSocketFactorySettings.selectSocketFactory(var3) : null;
      return new SocketConnector(var6, var7, var4, this.mSocketTimeout, this.mProxySettings.getServerNames(), var8, var9, var1, var2)
         .setDualStackSettings(this.mDualStackMode, this.mDualStackFallbackDelay)
         .setVerifyHostname(this.mVerifyHostname);
   }

   private SocketConnector createDirectRawSocket(String var1, int var2, boolean var3, int var4) {
      SocketFactory var5 = this.mSocketFactorySettings.selectSocketFactory(var3);
      Address var6 = new Address(var1, var2);
      return new SocketConnector(var5, var6, var4, this.mServerNames, this.mSocketTimeout)
         .setDualStackSettings(this.mDualStackMode, this.mDualStackFallbackDelay)
         .setVerifyHostname(this.mVerifyHostname);
   }

   private static int determinePort(int var0, boolean var1) {
      if (0 <= var0) {
         return var0;
      } else {
         return var1 ? 443 : 80;
      }
   }

   private WebSocket createWebSocket(boolean var1, String var2, String var3, int var4, String var5, String var6, SocketConnector var7) {
      if (0 <= var4) {
         var3 = var3 + ":" + var4;
      }

      if (var6 != null) {
         var5 = var5 + "?" + var6;
      }

      return new WebSocket(this, var1, var2, var3, var5, var7);
   }
}
