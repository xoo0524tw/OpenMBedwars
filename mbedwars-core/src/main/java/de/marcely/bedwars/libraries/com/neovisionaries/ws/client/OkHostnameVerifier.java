package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.security.cert.Certificate;
import java.security.cert.CertificateParsingException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSession;
import javax.security.auth.x500.X500Principal;

final class OkHostnameVerifier implements HostnameVerifier {
   public static final OkHostnameVerifier INSTANCE = new OkHostnameVerifier();
   private static final Pattern VERIFY_AS_IP_ADDRESS = Pattern.compile("([0-9a-fA-F]*:[0-9a-fA-F:.]*)|([\\d.]+)");
   private static final int ALT_DNS_NAME = 2;
   private static final int ALT_IPA_NAME = 7;

   private OkHostnameVerifier() {
   }

   @Override
   public boolean verify(String var1, SSLSession var2) {
      try {
         Certificate[] var3 = var2.getPeerCertificates();
         return this.verify(var1, (X509Certificate)var3[0]);
      } catch (SSLException var4) {
         return false;
      }
   }

   public boolean verify(String var1, X509Certificate var2) {
      return verifyAsIpAddress(var1) ? this.verifyIpAddress(var1, var2) : this.verifyHostName(var1, var2);
   }

   static boolean verifyAsIpAddress(String var0) {
      return VERIFY_AS_IP_ADDRESS.matcher(var0).matches();
   }

   private boolean verifyIpAddress(String var1, X509Certificate var2) {
      List var3 = getSubjectAltNames(var2, 7);
      int var4 = 0;

      for (int var5 = var3.size(); var4 < var5; var4++) {
         if (var1.equalsIgnoreCase((String)var3.get(var4))) {
            return true;
         }
      }

      return false;
   }

   private boolean verifyHostName(String var1, X509Certificate var2) {
      var1 = var1.toLowerCase(Locale.US);
      boolean var3 = false;
      List var4 = getSubjectAltNames(var2, 2);
      int var5 = 0;

      for (int var6 = var4.size(); var5 < var6; var5++) {
         var3 = true;
         if (this.verifyHostName(var1, (String)var4.get(var5))) {
            return true;
         }
      }

      if (!var3) {
         X500Principal var8 = var2.getSubjectX500Principal();
         String var9 = new DistinguishedNameParser(var8).findMostSpecific("cn");
         if (var9 != null) {
            return this.verifyHostName(var1, var9);
         }
      }

      return false;
   }

   public static List<String> allSubjectAltNames(X509Certificate var0) {
      List var1 = getSubjectAltNames(var0, 7);
      List var2 = getSubjectAltNames(var0, 2);
      ArrayList var3 = new ArrayList(var1.size() + var2.size());
      var3.addAll(var1);
      var3.addAll(var2);
      return var3;
   }

   private static List<String> getSubjectAltNames(X509Certificate var0, int var1) {
      ArrayList var2 = new ArrayList();

      try {
         Collection var3 = var0.getSubjectAlternativeNames();
         if (var3 == null) {
            return Collections.emptyList();
         }

         for (Object var5 : var3) {
            List var6 = (List)var5;
            if (var6 != null && var6.size() >= 2) {
               Integer var7 = (Integer)var6.get(0);
               if (var7 != null && var7 == var1) {
                  String var8 = (String)var6.get(1);
                  if (var8 != null) {
                     var2.add(var8);
                  }
               }
            }
         }

         return var2;
      } catch (CertificateParsingException var9) {
         return Collections.emptyList();
      }
   }

   private boolean verifyHostName(String var1, String var2) {
      if (var1 == null || var1.length() == 0 || var1.startsWith(".") || var1.endsWith("..")) {
         return false;
      }

      if (var2 != null && var2.length() != 0 && !var2.startsWith(".") && !var2.endsWith("..")) {
         if (!var1.endsWith(".")) {
            var1 = var1 + '.';
         }

         if (!var2.endsWith(".")) {
            var2 = var2 + '.';
         }

         var2 = var2.toLowerCase(Locale.US);
         if (!var2.contains("*")) {
            return var1.equals(var2);
         }

         if (!var2.startsWith("*.") || var2.indexOf(42, 1) != -1) {
            return false;
         }

         if (var1.length() < var2.length()) {
            return false;
         }

         if ("*.".equals(var2)) {
            return false;
         }

         String var3 = var2.substring(1);
         if (!var1.endsWith(var3)) {
            return false;
         }

         int var4 = var1.length() - var3.length();
         return var4 <= 0 || var1.lastIndexOf(46, var4 - 1) == -1;
      } else {
         return false;
      }
   }
}
