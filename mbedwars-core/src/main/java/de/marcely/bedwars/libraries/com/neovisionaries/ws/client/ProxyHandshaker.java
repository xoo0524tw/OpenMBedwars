package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.List;
import java.util.Map.Entry;

class ProxyHandshaker {
   private static final String RN = "\r\n";
   private final String mHost;
   private final int mPort;
   private final ProxySettings mSettings;

   public ProxyHandshaker(String var1, int var2, ProxySettings var3) {
      this.mHost = var1;
      this.mPort = var2;
      this.mSettings = var3;
   }

   public void perform(Socket var1) {
      this.sendRequest(var1);
      this.receiveResponse(var1);
   }

   private void sendRequest(Socket var1) { try {
      String var2 = this.buildRequest();
      byte[] var3 = Misc.getBytesUTF8(var2);
      OutputStream var4 = var1.getOutputStream();
      var4.write(var3);
      var4.flush();
    } catch (Throwable _st) { throw ProxyHandshaker._sneakyThrow(_st); } }

   private String buildRequest() {
      String var1 = String.format("%s:%d", this.mHost, this.mPort);
      StringBuilder var2 = new StringBuilder().append("CONNECT ").append(var1).append(" HTTP/1.1").append("\r\n").append("Host: ").append(var1).append("\r\n");
      this.addHeaders(var2);
      this.addProxyAuthorization(var2);
      return var2.append("\r\n").toString();
   }

   private void addHeaders(StringBuilder var1) {
      for (Entry var3 : this.mSettings.getHeaders().entrySet()) {
         String var4 = (String)var3.getKey();

         for (String var6 : (List<String>)var3.getValue()) {
            if (var6 == null) {
               var6 = "";
            }

            var1.append(var4).append(": ").append(var6).append("\r\n");
         }
      }
   }

   private void addProxyAuthorization(StringBuilder var1) {
      String var2 = this.mSettings.getId();
      if (var2 != null && var2.length() != 0) {
         String var3 = this.mSettings.getPassword();
         if (var3 == null) {
            var3 = "";
         }

         String var4 = String.format("%s:%s", var2, var3);
         var1.append("Proxy-Authorization: Basic ").append(Base64.encode(var4)).append("\r\n");
      }
   }

   private void receiveResponse(Socket var1) { try {
      InputStream var2 = var1.getInputStream();
      this.readStatusLine(var2);
      this.skipHeaders(var2);
    } catch (Throwable _st) { throw ProxyHandshaker._sneakyThrow(_st); } }

   private void readStatusLine(InputStream var1) { try {
      String var2 = Misc.readLine(var1, "UTF-8");
      if (var2 != null && var2.length() != 0) {
         String[] var3 = var2.split(" +", 3);
         if (var3.length < 2) {
            throw new IOException("The status line in the response from the proxy server is badly formatted. The status line is: " + var2);
         }

         if (!"200".equals(var3[1])) {
            throw new IOException("The status code in the response from the proxy server is not '200 Connection established'. The status line is: " + var2);
         }
      } else {
         throw new IOException("The response from the proxy server does not contain a status line.");
      }
    } catch (Throwable _st) { throw ProxyHandshaker._sneakyThrow(_st); } }

   private void skipHeaders(InputStream var1) { try {
      int var2 = 0;

      while (true) {
         int var3 = var1.read();
         if (var3 == -1) {
            throw new EOFException("The end of the stream from the proxy server was reached unexpectedly.");
         }

         if (var3 == 10) {
            if (var2 == 0) {
               return;
            }

            var2 = 0;
         } else if (var3 != 13) {
            var2++;
         } else {
            var3 = var1.read();
            if (var3 == -1) {
               throw new EOFException("The end of the stream from the proxy server was reached unexpectedly after a carriage return.");
            }

            if (var3 != 10) {
               var2 += 2;
            } else {
               if (var2 == 0) {
                  return;
               }

               var2 = 0;
            }
         }
      }
    } catch (Throwable _st) { throw ProxyHandshaker._sneakyThrow(_st); } }

   String getProxiedHostname() {
      return this.mHost;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
