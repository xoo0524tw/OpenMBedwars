package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.io.BufferedOutputStream;
import java.io.OutputStream;

class WebSocketOutputStream extends BufferedOutputStream {
   public WebSocketOutputStream(OutputStream var1) {
      super(var1);
   }

   public void write(String var1) { try {
      byte[] var2 = Misc.getBytesUTF8(var1);
      this.write(var2);
    } catch (Throwable _st) { throw WebSocketOutputStream._sneakyThrow(_st); } }

   public void write(WebSocketFrame var1) { try {
      this.writeFrame0(var1);
      this.writeFrame1(var1);
      this.writeFrameExtendedPayloadLength(var1);
      byte[] var2 = Misc.nextBytes(4);
      this.write(var2);
      this.writeFramePayload(var1, var2);
    } catch (Throwable _st) { throw WebSocketOutputStream._sneakyThrow(_st); } }

   private void writeFrame0(WebSocketFrame var1) { try {
      int var2 = (var1.getFin() ? 128 : 0) | (var1.getRsv1() ? 64 : 0) | (var1.getRsv2() ? 32 : 0) | (var1.getRsv3() ? 16 : 0) | var1.getOpcode() & 15;
      this.write(var2);
    } catch (Throwable _st) { throw WebSocketOutputStream._sneakyThrow(_st); } }

   private void writeFrame1(WebSocketFrame var1) { try {
      int var2 = 128;
      int var3 = var1.getPayloadLength();
      if (var3 <= 125) {
         var2 |= var3;
      } else if (var3 <= 65535) {
         var2 |= 126;
      } else {
         var2 |= 127;
      }

      this.write(var2);
    } catch (Throwable _st) { throw WebSocketOutputStream._sneakyThrow(_st); } }

   private void writeFrameExtendedPayloadLength(WebSocketFrame var1) { try {
      int var2 = var1.getPayloadLength();
      if (var2 > 125) {
         byte[] var3;
         if (var2 <= 65535) {
            var3 = new byte[]{(byte)(var2 >> 8 & 0xFF), (byte)(var2 & 0xFF)};
         } else {
            var3 = new byte[8];

            for (int var4 = 7; var4 >= 0; var4--) {
               var3[var4] = (byte)(var2 & 0xFF);
               var2 >>>= 8;
            }
         }

         this.write(var3);
      }
    } catch (Throwable _st) { throw WebSocketOutputStream._sneakyThrow(_st); } }

   private void writeFramePayload(WebSocketFrame var1, byte[] var2) { try {
      byte[] var3 = var1.getPayload();
      if (var3 != null) {
         byte[] var4 = new byte[var3.length];

         for (int var5 = 0; var5 < var3.length; var5++) {
            var4[var5] = (byte)((var3[var5] ^ var2[var5 % 4]) & 0xFF);
         }

         this.write(var4);
      }
    } catch (Throwable _st) { throw WebSocketOutputStream._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
