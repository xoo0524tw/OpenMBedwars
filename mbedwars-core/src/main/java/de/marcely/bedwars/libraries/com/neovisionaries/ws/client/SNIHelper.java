package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;

class SNIHelper {
   private static Constructor<?> sSNIHostNameConstructor;
   private static Method sSetServerNamesMethod;

   private static void initialize() {
      sSNIHostNameConstructor = Misc.getConstructor("javax.net.ssl.SNIHostName", new Class[]{String.class});
      sSetServerNamesMethod = Misc.getMethod("javax.net.ssl.SSLParameters", "setServerNames", new Class[]{List.class});
   }

   private static Object createSNIHostName(String var0) {
      return Misc.newInstance(sSNIHostNameConstructor, new Object[]{var0});
   }

   private static List<Object> createSNIHostNames(String[] var0) {
      ArrayList var1 = new ArrayList(var0.length);

      for (String var5 : var0) {
         var1.add(createSNIHostName(var5));
      }

      return var1;
   }

   private static void setServerNames(SSLParameters var0, String[] var1) {
      Misc.invoke(sSetServerNamesMethod, var0, new Object[]{createSNIHostNames(var1)});
   }

   static void setServerNames(Socket var0, String[] var1) {
      if (var0 instanceof SSLSocket) {
         if (var1 != null) {
            int var2 = getAndroidSDKVersion();
            if (var2 > 0 && var2 < 24) {
               try {
                  Method var5 = var0.getClass().getMethod("setHostname", String.class);
                  var5.invoke(var0, var1[0]);
               } catch (Exception var4) {
                  System.err.println("SNI configuration failed: " + var4.getMessage());
               }
            } else {
               SSLParameters var3 = ((SSLSocket)var0).getSSLParameters();
               if (var3 != null) {
                  setServerNames(var3, var1);
               }
            }
         }
      }
   }

   public static int getAndroidSDKVersion() {
      try {
         return Class.forName("android.os.Build$VERSION").getField("SDK_INT").getInt(null);
      } catch (Exception var3) {
         try {
            return Integer.parseInt((String)Class.forName("android.os.Build$VERSION").getField("SDK").get(null));
         } catch (Exception var2) {
            return 0;
         }
      }
   }

   static {
      try {
         initialize();
      } catch (Exception var1) {
         var1.printStackTrace();
      }
   }
}
