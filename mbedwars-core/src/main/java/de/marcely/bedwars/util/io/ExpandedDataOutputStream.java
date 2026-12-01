package de.marcely.bedwars.util.io;

import java.io.DataOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class ExpandedDataOutputStream extends DataOutputStream {
   public ExpandedDataOutputStream(OutputStream var1) {
      super(var1);
   }

   public void writeString(String var1) {
      this.writeByteArray(var1.getBytes(StandardCharsets.UTF_8));
   }

   public void writeByteArray(byte[] var1) { try {
      this.writeInt(var1.length);
      this.write(var1);
    } catch (Throwable _st) { throw ExpandedDataOutputStream._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
