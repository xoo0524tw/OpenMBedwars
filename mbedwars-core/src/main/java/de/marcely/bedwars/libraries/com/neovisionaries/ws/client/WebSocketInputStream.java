package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

class WebSocketInputStream extends FilterInputStream {
   public WebSocketInputStream(InputStream var1) {
      super(var1);
   }

   public String readLine() {
      return Misc.readLine(this, "UTF-8");
   }

   public WebSocketFrame readFrame() { try {
      byte[] var1 = new byte[8];

      try { if (false) throw (InsufficientDataException)null;
         this.readBytes(var1, 2);
      } catch (InsufficientDataException var12) {
         if (var12.getReadByteCount() == 0) {
            throw new NoMoreFrameException();
         }

         throw var12;
      }

      boolean var2 = (var1[0] & 128) != 0;
      boolean var3 = (var1[0] & 64) != 0;
      boolean var4 = (var1[0] & 32) != 0;
      boolean var5 = (var1[0] & 16) != 0;
      int var6 = var1[0] & 15;
      boolean var7 = (var1[1] & 128) != 0;
      long var8 = var1[1] & 127;
      if (var8 == 126L) {
         this.readBytes(var1, 2);
         var8 = (var1[0] & 255) << 8 | var1[1] & 0xFF;
      } else if (var8 == 127L) {
         this.readBytes(var1, 8);
         if ((var1[0] & 128) != 0) {
            throw new WebSocketException(WebSocketError.INVALID_PAYLOAD_LENGTH, "The payload length of a frame is invalid.");
         }

         var8 = (var1[0] & 255) << 56
            | (var1[1] & 255) << 48
            | (var1[2] & 255) << 40
            | (var1[3] & 255) << 32
            | (var1[4] & 255) << 24
            | (var1[5] & 255) << 16
            | (var1[6] & 255) << 8
            | var1[7] & 0xFF;
      }

      byte[] var10 = null;
      if (var7) {
         var10 = new byte[4];
         this.readBytes(var10, 4);
      }

      if (2147483647L < var8) {
         this.skipQuietly(var8);
         throw new WebSocketException(WebSocketError.TOO_LONG_PAYLOAD, "The payload length of a frame exceeds the maximum array size in Java.");
      } else {
         byte[] var11 = this.readPayload(var8, var7, var10);
         return new WebSocketFrame().setFin(var2).setRsv1(var3).setRsv2(var4).setRsv3(var5).setOpcode(var6).setMask(var7).setPayload(var11);
      }
    } catch (Throwable _st) { throw WebSocketInputStream._sneakyThrow(_st); } }

   void readBytes(byte[] var1, int var2) { try {
      int var3 = 0;

      while (var3 < var2) {
         int var4 = this.read(var1, var3, var2 - var3);
         if (var4 <= 0) {
            throw new InsufficientDataException(var2, var3);
         }

         var3 += var4;
      }
    } catch (Throwable _st) { throw WebSocketInputStream._sneakyThrow(_st); } }

   private void skipQuietly(long var1) {
      try {
         this.skip(var1);
      } catch (IOException var4) {
      }
   }

   private byte[] readPayload(long var1, boolean var3, byte[] var4) { try {
      if (var1 == 0L) {
         return null;
      }

      byte[] var5;
      try {
         var5 = new byte[(int)var1];
      } catch (OutOfMemoryError var7) {
         this.skipQuietly(var1);
         throw new WebSocketException(
            WebSocketError.INSUFFICIENT_MEMORY_FOR_PAYLOAD,
            "OutOfMemoryError occurred during a trial to allocate a memory area for a frame's payload: " + var7.getMessage(),
            var7
         );
      }

      this.readBytes(var5, var5.length);
      if (var3) {
         WebSocketFrame.mask(var4, var5);
      }

      return var5;
    } catch (Throwable _st) { throw WebSocketInputStream._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
