package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

public class WebSocketExtension {
   public static final String PERMESSAGE_DEFLATE = "permessage-deflate";
   private final String mName;
   private final Map<String, String> mParameters;

   public WebSocketExtension(String var1) {
      if (!Token.isValid(var1)) {
         throw new IllegalArgumentException("'name' is not a valid token.");
      }

      this.mName = var1;
      this.mParameters = new LinkedHashMap<>();
   }

   public WebSocketExtension(WebSocketExtension var1) {
      if (var1 == null) {
         throw new IllegalArgumentException("'source' is null.");
      }

      this.mName = var1.getName();
      this.mParameters = new LinkedHashMap<>(var1.getParameters());
   }

   public String getName() {
      return this.mName;
   }

   public Map<String, String> getParameters() {
      return this.mParameters;
   }

   public boolean containsParameter(String var1) {
      return this.mParameters.containsKey(var1);
   }

   public String getParameter(String var1) {
      return this.mParameters.get(var1);
   }

   public WebSocketExtension setParameter(String var1, String var2) {
      if (!Token.isValid(var1)) {
         throw new IllegalArgumentException("'key' is not a valid token.");
      }

      if (var2 != null && !Token.isValid(var2)) {
         throw new IllegalArgumentException("'value' is not a valid token.");
      }

      this.mParameters.put(var1, var2);
      return this;
   }

   @Override
   public String toString() {
      StringBuilder var1 = new StringBuilder(this.mName);

      for (Entry var3 : this.mParameters.entrySet()) {
         var1.append("; ").append((String)var3.getKey());
         String var4 = (String)var3.getValue();
         if (var4 != null && var4.length() != 0) {
            var1.append("=").append(var4);
         }
      }

      return var1.toString();
   }

   void validate() {
   }

   public static WebSocketExtension parse(String var0) {
      if (var0 == null) {
         return null;
      }

      String[] var1 = var0.trim().split("\\s*;\\s*");
      if (var1.length == 0) {
         return null;
      }

      String var2 = var1[0];
      if (!Token.isValid(var2)) {
         return null;
      }

      WebSocketExtension var3 = createInstance(var2);

      for (int var4 = 1; var4 < var1.length; var4++) {
         String[] var5 = var1[var4].split("\\s*=\\s*", 2);
         if (var5.length != 0 && var5[0].length() != 0) {
            String var6 = var5[0];
            if (Token.isValid(var6)) {
               String var7 = extractValue(var5);
               if (var7 == null || Token.isValid(var7)) {
                  var3.setParameter(var6, var7);
               }
            }
         }
      }

      return var3;
   }

   private static String extractValue(String[] var0) {
      return var0.length != 2 ? null : Token.unquote(var0[1]);
   }

   private static WebSocketExtension createInstance(String var0) {
      return (WebSocketExtension)("permessage-deflate".equals(var0) ? new PerMessageDeflateExtension(var0) : new WebSocketExtension(var0));
   }
}
