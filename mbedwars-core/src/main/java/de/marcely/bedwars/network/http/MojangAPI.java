package de.marcely.bedwars.network.http;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Skin;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;
import lombok.Generated;
import de.marcely.bedwars.util.io.IOUtil;

public final class MojangAPI {
   @Nullable
   public static Response<Skin> fetchSkin(UUID var0) {
      return fetch(RequestTarget.forSkin(var0));
   }

   @Nullable
   public static Response<Optional<UUID>> fetchUUID(String var0) {
      return fetch(RequestTarget.forUUID(var0));
   }

   @Nullable
   private static <T> Response<T> fetch(RequestTarget<T>[] var0) {
      for (RequestTarget var4 : var0) {
         HttpURLConnection var5 = null;

         Response var8;
         try {
            var5 = (HttpURLConnection)new URL(var4.getUrl()).openConnection();
            var5.setConnectTimeout(5000);
            var5.setReadTimeout(5000);
            var5.setUseCaches(false);
            var5.setInstanceFollowRedirects(false);
            InputStream var6;
            switch (var5.getResponseCode()) {
               case 204:
                  return new Response(true, null, var4);
               case 301:
               case 429:
                  continue;
               default:
                  var6 = var5.getInputStream();

                  try {
                     String var7 = new String(IOUtil.readNBytes(var6, -1, true), StandardCharsets.UTF_8);
                     var8 = new Response(false, var7, var4);
                  } catch (Throwable var16) {
                     if (var6 != null) {
                        try {
                           var6.close();
                        } catch (Throwable var15) {
                           var16.addSuppressed(var15);
                        }
                     }

                     throw var16;
                  }
            }

            if (var6 != null) {
               var6.close();
            }
         } catch (FileNotFoundException var17) {
            return new Response(true, null, var4);
         } catch (Exception var18) {
            continue;
         } finally {
            if (var5 != null) {
               var5.disconnect();
            }
         }

         return var8;
      }

      return null;
   }

   @Generated
   private MojangAPI() {
   }
}
