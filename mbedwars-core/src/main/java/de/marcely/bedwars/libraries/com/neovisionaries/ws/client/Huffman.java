package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class Huffman {
   private final int mMinCodeLen;
   private final int mMaxCodeLen;
   private final int[] mMaxCodeValsFromCodeLen;
   private final int[] mSymsFromCodeVal;

   public Huffman(int[] var1) {
      this.mMinCodeLen = Math.max(Misc.min(var1), 1);
      this.mMaxCodeLen = Misc.max(var1);
      int[] var2 = createCountsFromCodeLen(var1, this.mMaxCodeLen);
      Object[] var3 = new Object[2];
      this.mMaxCodeValsFromCodeLen = createMaxCodeValsFromCodeLen(var2, this.mMaxCodeLen, var3);
      int[] var4 = (int[])var3[0];
      int var5 = (Integer)var3[1];
      this.mSymsFromCodeVal = createSymsFromCodeVal(var1, var4, var5);
   }

   private static int[] createIntArray(int var0, int var1) {
      int[] var2 = new int[var0];

      for (int var3 = 0; var3 < var0; var3++) {
         var2[var3] = var1;
      }

      return var2;
   }

   private static int[] createCountsFromCodeLen(int[] var0, int var1) {
      int[] var2 = new int[var1 + 1];

      for (int var3 = 0; var3 < var0.length; var3++) {
         int var4 = var0[var3];
         var2[var4]++;
      }

      return var2;
   }

   private static int[] createMaxCodeValsFromCodeLen(int[] var0, int var1, Object[] var2) {
      int[] var3 = createIntArray(var1 + 1, -1);
      int var4 = 0;
      int var5 = 0;
      var0[0] = 0;
      int[] var6 = new int[var1 + 1];

      for (int var7 = 1; var7 < var0.length; var7++) {
         int var8 = var0[var7 - 1];
         var4 = var4 + var8 << 1;
         var6[var7] = var4;
         var5 = var4 + var0[var7] - 1;
         var3[var7] = var5;
      }

      var2[0] = var6;
      var2[1] = var5;
      return var3;
   }

   private static int[] createSymsFromCodeVal(int[] var0, int[] var1, int var2) {
      int[] var3 = new int[var2 + 1];

      for (int var4 = 0; var4 < var0.length; var4++) {
         int var5 = var0[var4];
         if (var5 != 0) {
            int var6 = var1[var5]++;
            var3[var6] = var4;
         }
      }

      return var3;
   }

   public int readSym(ByteArray var1, int[] var2) { try {
      for (int var3 = this.mMinCodeLen; var3 <= this.mMaxCodeLen; var3++) {
         int var4 = this.mMaxCodeValsFromCodeLen[var3];
         if (var4 >= 0) {
            int var5 = var1.getHuffmanBits(var2[0], var3);
            if (var4 >= var5) {
               int var6 = this.mSymsFromCodeVal[var5];
               var2[0] += var3;
               return var6;
            }
         }
      }

      String var7 = String.format("[%s] Bad code at the bit index '%d'.", this.getClass().getSimpleName(), var2[0]);
      throw new FormatException(var7);
    } catch (Throwable _st) { throw Huffman._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
