package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

class HandshakeBuilder {
   private static final String[] CONNECTION_HEADER = new String[]{"Connection", "Upgrade"};
   private static final String[] UPGRADE_HEADER = new String[]{"Upgrade", "websocket"};
   private static final String[] VERSION_HEADER = new String[]{"Sec-WebSocket-Version", "13"};
   private static final String RN = "\r\n";
   private boolean mSecure;
   private String mUserInfo;
   private final String mHost;
   private final String mPath;
   private final URI mUri;
   private String mKey;
   private Set<String> mProtocols;
   private List<WebSocketExtension> mExtensions;
   private List<String[]> mHeaders;

   public HandshakeBuilder(boolean var1, String var2, String var3, String var4) {
      this.mSecure = var1;
      this.mUserInfo = var2;
      this.mHost = var3;
      this.mPath = var4;
      this.mUri = URI.create(String.format("%s://%s%s", var1 ? "wss" : "ws", var3, var4));
   }

   public HandshakeBuilder(HandshakeBuilder var1) {
      this.mSecure = var1.mSecure;
      this.mUserInfo = var1.mUserInfo;
      this.mHost = var1.mHost;
      this.mPath = var1.mPath;
      this.mUri = var1.mUri;
      this.mKey = var1.mKey;
      this.mProtocols = copyProtocols(var1.mProtocols);
      this.mExtensions = copyExtensions(var1.mExtensions);
      this.mHeaders = copyHeaders(var1.mHeaders);
   }

   public void addProtocol(String var1) {
      if (!isValidProtocol(var1)) {
         throw new IllegalArgumentException(
            "'protocol' must be a non-empty string with characters in the range U+0021 to U+007E not including separator characters."
         );
      }

      synchronized (this) {
         if (this.mProtocols == null) {
            this.mProtocols = new LinkedHashSet<>();
         }

         this.mProtocols.add(var1);
      }
   }

   public void removeProtocol(String var1) {
      if (var1 != null) {
         synchronized (this) {
            if (this.mProtocols != null) {
               this.mProtocols.remove(var1);
               if (this.mProtocols.size() == 0) {
                  this.mProtocols = null;
               }
            }
         }
      }
   }

   public void clearProtocols() {
      synchronized (this) {
         this.mProtocols = null;
      }
   }

   private static boolean isValidProtocol(String var0) {
      if (var0 != null && var0.length() != 0) {
         int var1 = var0.length();

         for (int var2 = 0; var2 < var1; var2++) {
            char var3 = var0.charAt(var2);
            if (var3 < '!' || '~' < var3 || Token.isSeparator(var3)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean containsProtocol(String var1) {
      synchronized (this) {
         return this.mProtocols == null ? false : this.mProtocols.contains(var1);
      }
   }

   public void addExtension(WebSocketExtension var1) {
      if (var1 != null) {
         synchronized (this) {
            if (this.mExtensions == null) {
               this.mExtensions = new ArrayList<>();
            }

            this.mExtensions.add(var1);
         }
      }
   }

   public void addExtension(String var1) {
      this.addExtension(WebSocketExtension.parse(var1));
   }

   public void removeExtension(WebSocketExtension var1) {
      if (var1 != null) {
         synchronized (this) {
            if (this.mExtensions != null) {
               this.mExtensions.remove(var1);
               if (this.mExtensions.size() == 0) {
                  this.mExtensions = null;
               }
            }
         }
      }
   }

   public void removeExtensions(String var1) {
      if (var1 != null) {
         synchronized (this) {
            if (this.mExtensions != null) {
               ArrayList<WebSocketExtension> var3 = new ArrayList<>();

               for (WebSocketExtension var5 : this.mExtensions) {
                  if (var5.getName().equals(var1)) {
                     var3.add(var5);
                  }
               }

               for (WebSocketExtension var9 : var3) {
                  this.mExtensions.remove(var9);
               }

               if (this.mExtensions.size() == 0) {
                  this.mExtensions = null;
               }
            }
         }
      }
   }

   public void clearExtensions() {
      synchronized (this) {
         this.mExtensions = null;
      }
   }

   public boolean containsExtension(WebSocketExtension var1) {
      if (var1 == null) {
         return false;
      }

      synchronized (this) {
         return this.mExtensions == null ? false : this.mExtensions.contains(var1);
      }
   }

   public boolean containsExtension(String var1) {
      if (var1 == null) {
         return false;
      }

      synchronized (this) {
         if (this.mExtensions == null) {
            return false;
         }

         for (WebSocketExtension var4 : this.mExtensions) {
            if (var4.getName().equals(var1)) {
               return true;
            }
         }

         return false;
      }
   }

   public void addHeader(String var1, String var2) {
      if (var1 != null && var1.length() != 0) {
         if (var2 == null) {
            var2 = "";
         }

         synchronized (this) {
            if (this.mHeaders == null) {
               this.mHeaders = new ArrayList<>();
            }

            this.mHeaders.add(new String[]{var1, var2});
         }
      }
   }

   public void removeHeaders(String var1) {
      if (var1 != null && var1.length() != 0) {
         synchronized (this) {
            if (this.mHeaders != null) {
               ArrayList<String[]> var3 = new ArrayList<>();

               for (String[] var5 : this.mHeaders) {
                  if (var5[0].equals(var1)) {
                     var3.add(var5);
                  }
               }

               for (String[] var9 : var3) {
                  this.mHeaders.remove(var9);
               }

               if (this.mHeaders.size() == 0) {
                  this.mHeaders = null;
               }
            }
         }
      }
   }

   public void clearHeaders() {
      synchronized (this) {
         this.mHeaders = null;
      }
   }

   public void setUserInfo(String var1) {
      synchronized (this) {
         this.mUserInfo = var1;
      }
   }

   public void setUserInfo(String var1, String var2) {
      if (var1 == null) {
         var1 = "";
      }

      if (var2 == null) {
         var2 = "";
      }

      String var3 = String.format("%s:%s", var1, var2);
      this.setUserInfo(var3);
   }

   public void clearUserInfo() {
      synchronized (this) {
         this.mUserInfo = null;
      }
   }

   public URI getURI() {
      return this.mUri;
   }

   public void setKey(String var1) {
      this.mKey = var1;
   }

   public String buildRequestLine() {
      return String.format("GET %s HTTP/1.1", this.mPath);
   }

   public List<String[]> buildHeaders() {
      ArrayList var1 = new ArrayList();
      var1.add(new String[]{"Host", this.mHost});
      var1.add(CONNECTION_HEADER);
      var1.add(UPGRADE_HEADER);
      var1.add(VERSION_HEADER);
      var1.add(new String[]{"Sec-WebSocket-Key", this.mKey});
      if (this.mProtocols != null && this.mProtocols.size() != 0) {
         var1.add(new String[]{"Sec-WebSocket-Protocol", Misc.join(this.mProtocols, ", ")});
      }

      if (this.mExtensions != null && this.mExtensions.size() != 0) {
         var1.add(new String[]{"Sec-WebSocket-Extensions", Misc.join(this.mExtensions, ", ")});
      }

      if (this.mUserInfo != null && this.mUserInfo.length() != 0) {
         var1.add(new String[]{"Authorization", "Basic " + Base64.encode(this.mUserInfo)});
      }

      if (this.mHeaders != null && this.mHeaders.size() != 0) {
         var1.addAll(this.mHeaders);
      }

      return var1;
   }

   public static String build(String var0, List<String[]> var1) {
      StringBuilder var2 = new StringBuilder();
      var2.append(var0).append("\r\n");

      for (String[] var4 : var1) {
         var2.append(var4[0]).append(": ").append(var4[1]).append("\r\n");
      }

      var2.append("\r\n");
      return var2.toString();
   }

   private static Set<String> copyProtocols(Set<String> var0) {
      if (var0 == null) {
         return null;
      }

      LinkedHashSet var1 = new LinkedHashSet(var0.size());
      var1.addAll(var0);
      return var1;
   }

   private static List<WebSocketExtension> copyExtensions(List<WebSocketExtension> var0) {
      if (var0 == null) {
         return null;
      }

      ArrayList var1 = new ArrayList(var0.size());

      for (WebSocketExtension var3 : var0) {
         var1.add(new WebSocketExtension(var3));
      }

      return var1;
   }

   private static List<String[]> copyHeaders(List<String[]> var0) {
      if (var0 == null) {
         return null;
      }

      ArrayList var1 = new ArrayList(var0.size());

      for (String[] var3 : var0) {
         var1.add(copyHeader(var3));
      }

      return var1;
   }

   private static String[] copyHeader(String[] var0) {
      return new String[]{var0[0], var0[1]};
   }
}
