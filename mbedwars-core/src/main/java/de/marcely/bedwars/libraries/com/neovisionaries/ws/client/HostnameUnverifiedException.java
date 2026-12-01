package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import javax.net.ssl.SSLSocket;

public class HostnameUnverifiedException extends WebSocketException {
   private static final long serialVersionUID = 1L;
   private final SSLSocket mSSLSocket;
   private final String mHostname;

   public HostnameUnverifiedException(SSLSocket var1, String var2) {
      super(
         WebSocketError.HOSTNAME_UNVERIFIED,
         String.format("The certificate of the peer%s does not match the expected hostname (%s)", stringifyPrincipal(var1), var2)
      );
      this.mSSLSocket = var1;
      this.mHostname = var2;
   }

   private static String stringifyPrincipal(SSLSocket var0) {
      try {
         return String.format(" (%s)", var0.getSession().getPeerPrincipal().toString());
      } catch (Exception var2) {
         return "";
      }
   }

   public SSLSocket getSSLSocket() {
      return this.mSSLSocket;
   }

   public String getHostname() {
      return this.mHostname;
   }
}
