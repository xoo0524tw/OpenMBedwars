package de.marcely.bedwars.util.io;

import java.io.DataInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class ExpandedDataInputStream extends DataInputStream {
   public ExpandedDataInputStream(InputStream var1) {
      super(var1);
   }

   public String readString() {
      return new String(this.readByteArray(), StandardCharsets.UTF_8);
   }

   public byte[] readByteArray() {
      try {
         byte[] var1 = new byte[this.readInt()];
         this.read(var1);
         return var1;
      } catch (Throwable var2) {
         throw sneakyThrow(var2);
      }
   }

   public byte[] readBytes(int var1) {
      try {
         byte[] var2 = new byte[var1];
         this.read(var2);
         return var2;
      } catch (Throwable var3) {
         throw sneakyThrow(var3);
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneakyThrow(Throwable var0) throws E {
      throw (E)var0;
   }
}
