package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.io.IOException;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.Comparator;
import javax.net.SocketFactory;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

class SocketConnector {
   private final SocketFactory mSocketFactory;
   private final Address mAddress;
   private final int mConnectionTimeout;
   private final int mSocketTimeout;
   private final String[] mServerNames;
   private final ProxyHandshaker mProxyHandshaker;
   private final SSLSocketFactory mSSLSocketFactory;
   private final String mHost;
   private final int mPort;
   private DualStackMode mDualStackMode = DualStackMode.BOTH;
   private int mDualStackFallbackDelay = 250;
   private boolean mVerifyHostname;
   private Socket mSocket;

   SocketConnector(SocketFactory var1, Address var2, int var3, String[] var4, int var5) {
      this(var1, var2, var3, var5, var4, null, null, null, 0);
   }

   SocketConnector(SocketFactory var1, Address var2, int var3, int var4, String[] var5, ProxyHandshaker var6, SSLSocketFactory var7, String var8, int var9) {
      this.mSocketFactory = var1;
      this.mAddress = var2;
      this.mConnectionTimeout = var3;
      this.mSocketTimeout = var4;
      this.mServerNames = var5;
      this.mProxyHandshaker = var6;
      this.mSSLSocketFactory = var7;
      this.mHost = var8;
      this.mPort = var9;
   }

   public int getConnectionTimeout() {
      return this.mConnectionTimeout;
   }

   public Socket getSocket() {
      return this.mSocket;
   }

   public Socket getConnectedSocket() {
      if (this.mSocket == null) {
         this.connectSocket();
      }

      return this.mSocket;
   }

   private void connectSocket() { try {
      SocketInitiator var1 = new SocketInitiator(
         this.mSocketFactory, this.mAddress, this.mConnectionTimeout, this.mServerNames, this.mDualStackMode, this.mDualStackFallbackDelay
      );
      InetAddress[] var2 = this.resolveHostname();

      try {
         this.mSocket = var1.establish(var2);
      } catch (Exception var6) {
         boolean var4 = this.mProxyHandshaker != null;
         String var5 = String.format("Failed to connect to %s'%s': %s", var4 ? "the proxy " : "", this.mAddress, var6.getMessage());
         throw new WebSocketException(WebSocketError.SOCKET_CONNECT_ERROR, var5, var6);
      }
    } catch (Throwable _st) { throw SocketConnector._sneakyThrow(_st); } }

   private InetAddress[] resolveHostname() { try {
      InetAddress[] var1 = null;
      UnknownHostException var2 = null;

      try {
         var1 = InetAddress.getAllByName(this.mAddress.getHostname());
         Arrays.sort(var1, new Comparator<InetAddress>() {
            public int compare(InetAddress var1, InetAddress var2x) {
               if (var1.getClass() == var2x.getClass()) {
                  return 0;
               } else {
                  return var1 instanceof Inet6Address ? -1 : 1;
               }
            }
         });
      } catch (UnknownHostException var4) {
         var2 = var4;
      }

      if (var1 != null && var1.length > 0) {
         return var1;
      }

      if (var2 == null) {
         var2 = new UnknownHostException("No IP addresses found");
      }

      String var3 = String.format("Failed to resolve hostname %s: %s", this.mAddress, var2.getMessage());
      throw new WebSocketException(WebSocketError.SOCKET_CONNECT_ERROR, var3, var2);
    } catch (Throwable _st) { throw SocketConnector._sneakyThrow(_st); } }

   public Socket connect() {
      try { if (false) throw (WebSocketException)null;
         this.doConnect();
         assert this.mSocket != null;
         return this.mSocket;
      } catch (WebSocketException var4) {
         if (this.mSocket != null) {
            try {
               this.mSocket.close();
            } catch (IOException var3) {
            }
         }

         throw SocketConnector._sneakyThrow(var4);
      }
   }

   SocketConnector setDualStackSettings(DualStackMode var1, int var2) {
      this.mDualStackMode = var1;
      this.mDualStackFallbackDelay = var2;
      return this;
   }

   SocketConnector setVerifyHostname(boolean var1) {
      this.mVerifyHostname = var1;
      return this;
   }

   private void doConnect() {
      boolean var1 = this.mProxyHandshaker != null;
      this.connectSocket();
      assert this.mSocket != null;
      if (this.mSocketTimeout > 0) {
         this.setSoTimeout(this.mSocketTimeout);
      }

      if (this.mSocket instanceof SSLSocket) {
         this.verifyHostname((SSLSocket)this.mSocket, this.mAddress.getHostname());
      }

      if (var1) {
         this.handshake();
      }
   }

   private void setSoTimeout(int var1) { try {
      assert this.mSocket != null;

      try {
         this.mSocket.setSoTimeout(var1);
      } catch (SocketException var4) {
         String var3 = String.format("Failed to set SO_TIMEOUT: %s", var4.getMessage());
         throw new WebSocketException(WebSocketError.SOCKET_CONNECT_ERROR, var3, var4);
      }
    } catch (Throwable _st) { throw SocketConnector._sneakyThrow(_st); } }

   private void verifyHostname(SSLSocket var1, String var2) { try {
      if (this.mVerifyHostname) {
         OkHostnameVerifier var3 = OkHostnameVerifier.INSTANCE;
         SSLSession var4 = var1.getSession();
         if (!var3.verify(var2, var4)) {
            throw new HostnameUnverifiedException(var1, var2);
         }
      }
    } catch (Throwable _st) { throw SocketConnector._sneakyThrow(_st); } }

   private void handshake() { try {
      assert this.mSocket != null;

      try { if (false) throw (IOException)null;
         this.mProxyHandshaker.perform(this.mSocket);
      } catch (IOException var5) {
         String var2 = String.format("Handshake with the proxy server (%s) failed: %s", this.mAddress, var5.getMessage());
         throw new WebSocketException(WebSocketError.PROXY_HANDSHAKE_ERROR, var2, var5);
      }

      if (this.mSSLSocketFactory != null) {
         try {
            this.mSocket = this.mSSLSocketFactory.createSocket(this.mSocket, this.mHost, this.mPort, true);
         } catch (IOException var4) {
            String var6 = "Failed to overlay an existing socket: " + var4.getMessage();
            throw new WebSocketException(WebSocketError.SOCKET_OVERLAY_ERROR, var6, var4);
         }

         try {
            ((SSLSocket)this.mSocket).startHandshake();
            this.verifyHostname((SSLSocket)this.mSocket, this.mProxyHandshaker.getProxiedHostname());
         } catch (IOException var3) {
            String var7 = String.format("SSL handshake with the WebSocket endpoint (%s) failed: %s", this.mAddress, var3.getMessage());
            throw new WebSocketException(WebSocketError.SSL_HANDSHAKE_ERROR, var7, var3);
         }
      }
    } catch (Throwable _st) { throw SocketConnector._sneakyThrow(_st); } }

   void closeSilently() {
      if (this.mSocket != null) {
         try {
            this.mSocket.close();
         } catch (Throwable var2) {
         }
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
