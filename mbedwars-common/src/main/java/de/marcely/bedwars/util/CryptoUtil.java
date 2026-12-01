package de.marcely.bedwars.util;

import java.util.zip.CRC32;

public final class CryptoUtil {
   public static long crc32(byte[] var0) {
      CRC32 var1 = new CRC32();
      var1.update(var0);
      return var1.getValue();
   }

   public static long packInts(int var0, int var1) {
      return var0 & 4294967295L | (long)var1 << 32;
   }

   public static int unpackLowInt(long var0) {
      return (int)var0;
   }

   public static int unpackHighInt(long var0) {
      return (int)(var0 >> 32);
   }

   public static int[] longsToInts(long[] var0) {
      int[] var1 = new int[var0.length * 2];

      for (int var2 = 0; var2 < var0.length; var2++) {
         var1[var2 * 2] = (int)var0[var2];
         var1[var2 * 2 + 1] = (int)(var0[var2] >> 32);
      }

      return var1;
   }

   public static long[] intsToLongs(int[] var0) {
      if (var0.length % 2 != 0) {
         throw new IllegalArgumentException("array must be subtractable by 2");
      }

      long[] var1 = new long[var0.length / 2];

      for (int var2 = 0; var2 < var1.length; var2++) {
         var1[var2] = var0[var2 * 2] & 4294967295L | (long)var0[var2 * 2 + 1] << 32;
      }

      return var1;
   }
}
