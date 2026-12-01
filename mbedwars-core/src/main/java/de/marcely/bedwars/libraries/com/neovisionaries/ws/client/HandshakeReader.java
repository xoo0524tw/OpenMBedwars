package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.io.IOException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

class HandshakeReader {
   private static final String ACCEPT_MAGIC = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
   private final WebSocket mWebSocket;

   public HandshakeReader(WebSocket var1) {
      this.mWebSocket = var1;
   }

   public Map<String, List<String>> readHandshake(WebSocketInputStream var1, String var2) {
      StatusLine var3 = this.readStatusLine(var1);
      Map var4 = this.readHttpHeaders(var1);
      this.validateStatusLine(var3, var4, var1);
      this.validateUpgrade(var3, var4);
      this.validateConnection(var3, var4);
      this.validateAccept(var3, var4, var2);
      this.validateExtensions(var3, var4);
      this.validateProtocol(var3, var4);
      return var4;
   }

   private StatusLine readStatusLine(WebSocketInputStream var1) { try {
      String var2;
      try { if (false) throw (IOException)null;
         var2 = var1.readLine();
      } catch (IOException var5) {
         throw new WebSocketException(
            WebSocketError.OPENING_HANDSHAKE_RESPONSE_FAILURE, "Failed to read an opening handshake response from the server: " + var5.getMessage(), var5
         );
      }

      if (var2 != null && var2.length() != 0) {
         try {
            return new StatusLine(var2);
         } catch (Exception var4) {
            throw new WebSocketException(
               WebSocketError.STATUS_LINE_BAD_FORMAT, "The status line of the opening handshake response is badly formatted. The status line is: " + var2
            );
         }
      } else {
         throw new WebSocketException(WebSocketError.STATUS_LINE_EMPTY, "The status line of the opening handshake response is empty.");
      }
    } catch (Throwable _st) { throw HandshakeReader._sneakyThrow(_st); } }

   private Map<String, List<String>> readHttpHeaders(WebSocketInputStream var1) { try {
      TreeMap var2 = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      StringBuilder var3 = null;

      while (true) {
         String var4;
         try { if (false) throw (IOException)null;
            var4 = var1.readLine();
         } catch (IOException var6) {
            throw new WebSocketException(
               WebSocketError.HTTP_HEADER_FAILURE, "An error occurred while HTTP header section was being read: " + var6.getMessage(), var6
            );
         }

         if (var4 == null || var4.length() == 0) {
            if (var3 != null) {
               this.parseHttpHeader(var2, var3.toString());
            }

            return var2;
         }

         char var5 = var4.charAt(0);
         if (var5 != ' ' && var5 != '\t') {
            if (var3 != null) {
               this.parseHttpHeader(var2, var3.toString());
            }

            var3 = new StringBuilder(var4);
         } else if (var3 != null) {
            var4 = var4.replaceAll("^[ \t]+", " ");
            var3.append(var4);
         }
      }
    } catch (Throwable _st) { throw HandshakeReader._sneakyThrow(_st); } }

   private void parseHttpHeader(Map<String, List<String>> var1, String var2) {
      String[] var3 = var2.split(":", 2);
      if (var3.length >= 2) {
         String var4 = var3[0].trim();
         String var5 = var3[1].trim();
         List var6 = (List)var1.get(var4);
         if (var6 == null) {
            var6 = new ArrayList();
            var1.put(var4, var6);
         }

         var6.add(var5);
      }
   }

   private void validateStatusLine(StatusLine var1, Map<String, List<String>> var2, WebSocketInputStream var3) { try {
      if (var1.getStatusCode() != 101) {
         byte[] var4 = this.readBody(var2, var3);
         throw new OpeningHandshakeException(
            WebSocketError.NOT_SWITCHING_PROTOCOLS,
            "The status code of the opening handshake response is not '101 Switching Protocols'. The status line is: " + var1,
            var1,
            var2,
            var4
         );
      }
    } catch (Throwable _st) { throw HandshakeReader._sneakyThrow(_st); } }

   private byte[] readBody(Map<String, List<String>> var1, WebSocketInputStream var2) {
      int var3 = this.getContentLength(var1);
      if (var3 <= 0) {
         return null;
      }

      try {
         byte[] var4 = new byte[var3];
         var2.readBytes(var4, var3);
         return var4;
      } catch (Throwable var5) {
         return null;
      }
   }

   private int getContentLength(Map<String, List<String>> var1) {
      try {
         return Integer.parseInt((String)((List)var1.get("Content-Length")).get(0));
      } catch (Exception var3) {
         return -1;
      }
   }

   private void validateUpgrade(StatusLine var1, Map<String, List<String>> var2) { try {
      List<String> var3 = (List<String>)var2.get("Upgrade");
      if (var3 != null && var3.size() != 0) {
         for (String var5 : var3) {
            String[] var6 = var5.split("\\s*,\\s*");

            for (String var10 : var6) {
               if ("websocket".equalsIgnoreCase(var10)) {
                  return;
               }
            }
         }

         throw new OpeningHandshakeException(WebSocketError.NO_WEBSOCKET_IN_UPGRADE_HEADER, "'websocket' was not found in 'Upgrade' header.", var1, var2);
      } else {
         throw new OpeningHandshakeException(WebSocketError.NO_UPGRADE_HEADER, "The opening handshake response does not contain 'Upgrade' header.", var1, var2);
      }
    } catch (Throwable _st) { throw HandshakeReader._sneakyThrow(_st); } }

   private void validateConnection(StatusLine var1, Map<String, List<String>> var2) { try {
      List<String> var3 = (List<String>)var2.get("Connection");
      if (var3 != null && var3.size() != 0) {
         for (String var5 : var3) {
            String[] var6 = var5.split("\\s*,\\s*");

            for (String var10 : var6) {
               if ("Upgrade".equalsIgnoreCase(var10)) {
                  return;
               }
            }
         }

         throw new OpeningHandshakeException(WebSocketError.NO_UPGRADE_IN_CONNECTION_HEADER, "'Upgrade' was not found in 'Connection' header.", var1, var2);
      } else {
         throw new OpeningHandshakeException(
            WebSocketError.NO_CONNECTION_HEADER, "The opening handshake response does not contain 'Connection' header.", var1, var2
         );
      }
    } catch (Throwable _st) { throw HandshakeReader._sneakyThrow(_st); } }

   private void validateAccept(StatusLine var1, Map<String, List<String>> var2, String var3) { try {
      List var4 = (List)var2.get("Sec-WebSocket-Accept");
      if (var4 == null) {
         throw new OpeningHandshakeException(
            WebSocketError.NO_SEC_WEBSOCKET_ACCEPT_HEADER, "The opening handshake response does not contain 'Sec-WebSocket-Accept' header.", var1, var2
         );
      }

      String var5 = (String)var4.get(0);
      String var6 = var3 + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";

      String var7;
      try {
         MessageDigest var8 = MessageDigest.getInstance("SHA-1");
         byte[] var9 = var8.digest(Misc.getBytesUTF8(var6));
         var7 = Base64.encode(var9);
      } catch (Exception var10) {
         return;
      }

      if (!var7.equals(var5)) {
         throw new OpeningHandshakeException(
            WebSocketError.UNEXPECTED_SEC_WEBSOCKET_ACCEPT_HEADER, "The value of 'Sec-WebSocket-Accept' header is different from the expected one.", var1, var2
         );
      }
    } catch (Throwable _st) { throw HandshakeReader._sneakyThrow(_st); } }

   private void validateExtensions(StatusLine var1, Map<String, List<String>> var2) { try {
      List<String> var3 = (List<String>)var2.get("Sec-WebSocket-Extensions");
      if (var3 != null && var3.size() != 0) {
         ArrayList var4 = new ArrayList();

         for (String var6 : var3) {
            String[] var7 = var6.split("\\s*,\\s*");

            for (String var11 : var7) {
               WebSocketExtension var12 = WebSocketExtension.parse(var11);
               if (var12 == null) {
                  throw new OpeningHandshakeException(
                     WebSocketError.EXTENSION_PARSE_ERROR, "The value in 'Sec-WebSocket-Extensions' failed to be parsed: " + var11, var1, var2
                  );
               }

               String var13 = var12.getName();
               if (!this.mWebSocket.getHandshakeBuilder().containsExtension(var13)) {
                  throw new OpeningHandshakeException(
                     WebSocketError.UNSUPPORTED_EXTENSION,
                     "The extension contained in the Sec-WebSocket-Extensions header is not supported: " + var13,
                     var1,
                     var2
                  );
               }

               var12.validate();
               var4.add(var12);
            }
         }

         this.validateExtensionCombination(var1, var2, var4);
         this.mWebSocket.setAgreedExtensions(var4);
      }
    } catch (Throwable _st) { throw HandshakeReader._sneakyThrow(_st); } }

   private void validateExtensionCombination(StatusLine var1, Map<String, List<String>> var2, List<WebSocketExtension> var3) { try {
      WebSocketExtension var4 = null;

      for (WebSocketExtension var6 : var3) {
         if (var6 instanceof PerMessageCompressionExtension) {
            if (var4 != null) {
               String var7 = String.format("'%s' extension and '%s' extension conflict with each other.", var4.getName(), var6.getName());
               throw new OpeningHandshakeException(WebSocketError.EXTENSIONS_CONFLICT, var7, var1, var2);
            }

            var4 = var6;
         }
      }
    } catch (Throwable _st) { throw HandshakeReader._sneakyThrow(_st); } }

   private void validateProtocol(StatusLine var1, Map<String, List<String>> var2) { try {
      List var3 = (List)var2.get("Sec-WebSocket-Protocol");
      if (var3 != null) {
         String var4 = (String)var3.get(0);
         if (var4 != null && var4.length() != 0) {
            if (!this.mWebSocket.getHandshakeBuilder().containsProtocol(var4)) {
               throw new OpeningHandshakeException(
                  WebSocketError.UNSUPPORTED_PROTOCOL, "The protocol contained in the Sec-WebSocket-Protocol header is not supported: " + var4, var1, var2
               );
            }

            this.mWebSocket.setAgreedProtocol(var4);
         }
      }
    } catch (Throwable _st) { throw HandshakeReader._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
