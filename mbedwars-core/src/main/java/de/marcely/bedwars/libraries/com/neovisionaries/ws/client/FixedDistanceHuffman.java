package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class FixedDistanceHuffman extends Huffman {
   private static final FixedDistanceHuffman INSTANCE = new FixedDistanceHuffman();

   private FixedDistanceHuffman() {
      super(buildCodeLensFromSym());
   }

   private static int[] buildCodeLensFromSym() {
      int[] var0 = new int[32];

      for (int var1 = 0; var1 < 32; var1++) {
         var0[var1] = 5;
      }

      return var0;
   }

   public static FixedDistanceHuffman getInstance() {
      return INSTANCE;
   }
}
