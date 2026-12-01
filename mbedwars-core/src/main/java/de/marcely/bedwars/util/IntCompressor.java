package de.marcely.bedwars.util;

import java.io.ByteArrayOutputStream;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;

public final class IntCompressor {
   public static byte[] encodeVarInt(int var0) {
      ByteArrayOutputStream var1 = new ByteArrayOutputStream();
      byte var2 = (byte)(var0 >> 25 & 64);
      var0 ^= var0 >> 31;
      var2 = (byte)(var2 | var0 & 63);
      var0 >>= 6;
      if (var0 != 0) {
         var2 = (byte)(var2 | 128);

         do {
            var1.write(var2);
            var2 = (byte)(var0 & 127);
            var0 >>= 7;
            var2 = (byte)(var2 | (byte)(var0 != 0 ? 128 : 0));
         } while (var0 != 0);
      }

      var1.write(var2);

      try {
         var1.close();
      } catch (IOException var4) {
         var4.printStackTrace();
      }

      return var1.toByteArray();
   }

   public static Entry<Integer, Integer> decodeVarInt(byte[] var0, int var1) {
      int var2 = var0[var1] >> 6 & 1;
      int var3 = var0[var1] & 63;
      if ((var0[var1] & 128) != 0) {
         if (var1 + 1 >= var0.length) {
            return null;
         }

         var3 |= (var0[++var1] & 127) << 6;
         if ((var0[var1] & 128) != 0) {
            if (var1 + 1 >= var0.length) {
               return null;
            }

            var3 |= (var0[++var1] & 127) << 13;
            if ((var0[var1] & 128) != 0) {
               if (var1 + 1 >= var0.length) {
                  return null;
               }

               var3 |= (var0[++var1] & 127) << 20;
               if ((var0[var1] & 128) != 0) {
                  if (var1 + 1 >= var0.length) {
                     return null;
                  }

                  var3 |= (var0[++var1] & 127) << 27;
               }
            }
         }
      }

      var1++;
      var3 ^= -var2;
      return new SimpleEntry<>(var1, var3);
   }

   public static void writeVarInt(int var0, DataOutput var1) { try {
      byte var2 = (byte)(var0 >> 25 & 64);
      var0 ^= var0 >> 31;
      var2 = (byte)(var2 | var0 & 63);
      var0 >>= 6;
      if (var0 != 0) {
         var2 = (byte)(var2 | 128);

         do {
            var1.write(var2);
            var2 = (byte)(var0 & 127);
            var0 >>= 7;
            var2 = (byte)(var2 | (byte)(var0 != 0 ? 128 : 0));
         } while (var0 != 0);
      }

      var1.write(var2);
    } catch (Throwable _st) { throw IntCompressor._sneakyThrow(_st); } }

   public static int readVarInt(DataInput var0) { try {
      byte var1 = var0.readByte();
      int var2 = var1 >> 6 & 1;
      int var3 = var1 & 63;
      if ((var1 & 128) != 0) {
         var1 = var0.readByte();
         var3 |= (var1 & 127) << 6;
         if ((var1 & 128) != 0) {
            var1 = var0.readByte();
            var3 |= (var1 & 127) << 13;
            if ((var1 & 128) != 0) {
               var1 = var0.readByte();
               var3 |= (var1 & 127) << 20;
               if ((var1 & 128) != 0) {
                  var1 = var0.readByte();
                  var3 |= (var1 & 127) << 27;
               }
            }
         }
      }

      return var3 ^ -var2;
    } catch (Throwable _st) { throw IntCompressor._sneakyThrow(_st); } }

   public static int encodeArray(int[] var0, int var1, int var2, byte[] var3, int var4) {
      int var5 = var4;

      for (int var6 = 0; var6 < var2; var6++) {
         byte[] var7 = encodeVarInt(var0[var1++]);
         System.arraycopy(var7, 0, var3, var4, var7.length);
         var4 += var7.length;
      }

      return var4 - var5;
   }

   public static int decodeArray(byte[] var0, int var1, int var2, int[] var3, int var4) {
      int var5 = var4;
      int var6 = var1 + var2;

      while (var1 < var6) {
         Entry var7 = decodeVarInt(var0, var1);
         var1 = (Integer)var7.getKey();
         var3[var4++] = (Integer)var7.getValue();
      }

      return var4 - var5;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
