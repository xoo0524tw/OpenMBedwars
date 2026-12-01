package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class DeflateDecompressor {
   public static void decompress(ByteArray var0, ByteArray var1) {
      decompress(var0, 0, var1);
   }

   private static void decompress(ByteArray var0, int var1, ByteArray var2) {
      int[] var3 = new int[]{var1 * 8};

      while (inflateBlock(var0, var3, var2)) {
      }
   }

   private static boolean inflateBlock(ByteArray var0, int[] var1, ByteArray var2) { try {
      boolean var3 = var0.readBit(var1);
      int var4 = var0.readBits(var1, 2);
      switch (var4) {
         case 0:
            inflatePlainBlock(var0, var1, var2);
            break;
         case 1:
            inflateFixedBlock(var0, var1, var2);
            break;
         case 2:
            inflateDynamicBlock(var0, var1, var2);
            break;
         default:
            String var5 = String.format("[%s] Bad compression type '11' at the bit index '%d'.", DeflateDecompressor.class.getSimpleName(), var1[0]);
            throw new FormatException(var5);
      }

      if (var0.length() <= var1[0] / 8) {
         var3 = true;
      }

      return !var3;
    } catch (Throwable _st) { throw DeflateDecompressor._sneakyThrow(_st); } }

   private static void inflatePlainBlock(ByteArray var0, int[] var1, ByteArray var2) {
      int var3 = var1[0] + 7 & -8;
      int var4 = var3 / 8;
      int var5 = (var0.get(var4) & 255) + (var0.get(var4 + 1) & 255) * 256;
      var4 += 4;
      var2.put(var0, var4, var5);
      var1[0] = (var4 + var5) * 8;
   }

   private static void inflateFixedBlock(ByteArray var0, int[] var1, ByteArray var2) {
      inflateData(var0, var1, var2, FixedLiteralLengthHuffman.getInstance(), FixedDistanceHuffman.getInstance());
   }

   private static void inflateDynamicBlock(ByteArray var0, int[] var1, ByteArray var2) {
      Huffman[] var3 = new Huffman[2];
      DeflateUtil.readDynamicTables(var0, var1, var3);
      inflateData(var0, var1, var2, var3[0], var3[1]);
   }

   private static void inflateData(ByteArray var0, int[] var1, ByteArray var2, Huffman var3, Huffman var4) {
      while (true) {
         int var5 = var3.readSym(var0, var1);
         if (var5 == 256) {
            return;
         }

         if (0 <= var5 && var5 <= 255) {
            var2.put(var5);
         } else {
            int var6 = DeflateUtil.readLength(var0, var1, var5);
            int var7 = DeflateUtil.readDistance(var0, var1, var4);
            duplicate(var6, var7, var2);
         }
      }
   }

   private static void duplicate(int var0, int var1, ByteArray var2) {
      int var3 = var2.length();
      byte[] var4 = new byte[var0];
      int var5 = var3 - var1;
      int var6 = var5;

      for (int var7 = 0; var7 < var0; var6++) {
         if (var3 <= var6) {
            var6 = var5;
         }

         var4[var7] = var2.get(var6);
         var7++;
      }

      var2.put(var4);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
