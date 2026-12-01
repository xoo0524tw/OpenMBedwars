package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

public class ProxySettings {
   private final WebSocketFactory mWebSocketFactory;
   private final Map<String, List<String>> mHeaders;
   private final SocketFactorySettings mSocketFactorySettings;
   private boolean mSecure;
   private String mHost;
   private int mPort;
   private String mId;
   private String mPassword;
   private String[] mServerNames;

   ProxySettings(WebSocketFactory var1) {
      this.mWebSocketFactory = var1;
      this.mHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      this.mSocketFactorySettings = new SocketFactorySettings();
      this.reset();
   }

   ProxySettings(WebSocketFactory var1, ProxySettings var2) {
      this(var1);
      this.mHeaders.putAll(var2.mHeaders);
      this.mSecure = var2.mSecure;
      this.mHost = var2.mHost;
      this.mPort = var2.mPort;
      this.mId = var2.mId;
      this.mPassword = var2.mPassword;
      if (var2.mServerNames != null) {
         this.mServerNames = new String[var2.mServerNames.length];
         System.arraycopy(var2.mServerNames, 0, this.mServerNames, 0, this.mServerNames.length);
      }
   }

   public WebSocketFactory getWebSocketFactory() {
      return this.mWebSocketFactory;
   }

   public ProxySettings reset() {
      this.mSecure = false;
      this.mHost = null;
      this.mPort = -1;
      this.mId = null;
      this.mPassword = null;
      this.mHeaders.clear();
      this.mServerNames = null;
      return this;
   }

   public boolean isSecure() {
      return this.mSecure;
   }

   public ProxySettings setSecure(boolean var1) {
      this.mSecure = var1;
      return this;
   }

   public String getHost() {
      return this.mHost;
   }

   public ProxySettings setHost(String var1) {
      this.mHost = var1;
      return this;
   }

   public int getPort() {
      return this.mPort;
   }

   public ProxySettings setPort(int var1) {
      this.mPort = var1;
      return this;
   }

   public String getId() {
      return this.mId;
   }

   public ProxySettings setId(String var1) {
      this.mId = var1;
      return this;
   }

   public String getPassword() {
      return this.mPassword;
   }

   public ProxySettings setPassword(String var1) {
      this.mPassword = var1;
      return this;
   }

   public ProxySettings setCredentials(String var1, String var2) {
      return this.setId(var1).setPassword(var2);
   }

   public ProxySettings setServer(String var1) {
      return var1 == null ? this : this.setServer(URI.create(var1));
   }

   public ProxySettings setServer(URL var1) {
      if (var1 == null) {
         return this;
      }

      try {
         return this.setServer(var1.toURI());
      } catch (URISyntaxException var3) {
         throw new IllegalArgumentException(var3);
      }
   }

   public ProxySettings setServer(URI var1) {
      if (var1 == null) {
         return this;
      }

      String var2 = var1.getScheme();
      String var3 = var1.getUserInfo();
      String var4 = var1.getHost();
      int var5 = var1.getPort();
      return this.setServer(var2, var3, var4, var5);
   }

   private ProxySettings setServer(String var1, String var2, String var3, int var4) {
      this.setByScheme(var1);
      this.setByUserInfo(var2);
      this.mHost = var3;
      this.mPort = var4;
      return this;
   }

   private void setByScheme(String var1) {
      if ("http".equalsIgnoreCase(var1)) {
         this.mSecure = false;
      } else if ("https".equalsIgnoreCase(var1)) {
         this.mSecure = true;
      }
   }

   private void setByUserInfo(String var1) {
      if (var1 != null) {
         String[] var2 = var1.split(":", 2);
         String var3;
         String var4;
         switch (var2.length) {
            case 1:
               var3 = var2[0];
               var4 = null;
               break;
            case 2:
               var3 = var2[0];
               var4 = var2[1];
               break;
            default:
               return;
         }

         if (var3.length() != 0) {
            this.mId = var3;
            this.mPassword = var4;
         }
      }
   }

   public Map<String, List<String>> getHeaders() {
      return this.mHeaders;
   }

   public ProxySettings addHeader(String var1, String var2) {
      if (var1 != null && var1.length() != 0) {
         List var3 = this.mHeaders.get(var1);
         if (var3 == null) {
            var3 = new ArrayList();
            this.mHeaders.put(var1, var3);
         }

         var3.add(var2);
         return this;
      } else {
         return this;
      }
   }

   public SocketFactory getSocketFactory() {
      return this.mSocketFactorySettings.getSocketFactory();
   }

   public ProxySettings setSocketFactory(SocketFactory var1) {
      this.mSocketFactorySettings.setSocketFactory(var1);
      return this;
   }

   public SSLSocketFactory getSSLSocketFactory() {
      return this.mSocketFactorySettings.getSSLSocketFactory();
   }

   public ProxySettings setSSLSocketFactory(SSLSocketFactory var1) {
      this.mSocketFactorySettings.setSSLSocketFactory(var1);
      return this;
   }

   public SSLContext getSSLContext() {
      return this.mSocketFactorySettings.getSSLContext();
   }

   public ProxySettings setSSLContext(SSLContext var1) {
      this.mSocketFactorySettings.setSSLContext(var1);
      return this;
   }

   SocketFactory selectSocketFactory() {
      return this.mSocketFactorySettings.selectSocketFactory(this.mSecure);
   }

   public String[] getServerNames() {
      return this.mServerNames;
   }

   public ProxySettings setServerNames(String[] var1) {
      this.mServerNames = var1;
      return this;
   }

   public ProxySettings setServerName(String var1) {
      return this.setServerNames(new String[]{var1});
   }
}
