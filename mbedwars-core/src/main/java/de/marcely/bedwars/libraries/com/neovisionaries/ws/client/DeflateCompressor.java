package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.io.ByteArrayOutputStream;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;

class DeflateCompressor {
   public static byte[] compress(byte[] var0) { try {
      ByteArrayOutputStream var1 = new ByteArrayOutputStream();
      Deflater var2 = createDeflater();
      DeflaterOutputStream var3 = new DeflaterOutputStream(var1, var2);
      var3.write(var0, 0, var0.length);
      var3.close();
      var2.end();
      return var1.toByteArray();
    } catch (Throwable _st) { throw DeflateCompressor._sneakyThrow(_st); } }

   private static Deflater createDeflater() {
      return new Deflater(-1, true);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
