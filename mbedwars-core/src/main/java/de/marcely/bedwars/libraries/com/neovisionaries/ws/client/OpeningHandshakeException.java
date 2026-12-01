package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.util.List;
import java.util.Map;

public class OpeningHandshakeException extends WebSocketException {
   private static final long serialVersionUID = 1L;
   private final StatusLine mStatusLine;
   private final Map<String, List<String>> mHeaders;
   private final byte[] mBody;

   OpeningHandshakeException(WebSocketError var1, String var2, StatusLine var3, Map<String, List<String>> var4) {
      this(var1, var2, var3, var4, null);
   }

   OpeningHandshakeException(WebSocketError var1, String var2, StatusLine var3, Map<String, List<String>> var4, byte[] var5) {
      super(var1, var2);
      this.mStatusLine = var3;
      this.mHeaders = var4;
      this.mBody = var5;
   }

   public StatusLine getStatusLine() {
      return this.mStatusLine;
   }

   public Map<String, List<String>> getHeaders() {
      return this.mHeaders;
   }

   public byte[] getBody() {
      return this.mBody;
   }
}
