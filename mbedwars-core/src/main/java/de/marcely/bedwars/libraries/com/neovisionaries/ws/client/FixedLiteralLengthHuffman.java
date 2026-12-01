package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class FixedLiteralLengthHuffman extends Huffman {
   private static final FixedLiteralLengthHuffman INSTANCE = new FixedLiteralLengthHuffman();

   private FixedLiteralLengthHuffman() {
      super(buildCodeLensFromSym());
   }

   private static int[] buildCodeLensFromSym() {
      int[] var0 = new int[288];

      int var1;
      for (var1 = 0; var1 < 144; var1++) {
         var0[var1] = 8;
      }

      while (var1 < 256) {
         var0[var1] = 9;
         var1++;
      }

      while (var1 < 280) {
         var0[var1] = 7;
         var1++;
      }

      while (var1 < 288) {
         var0[var1] = 8;
         var1++;
      }

      return var0;
   }

   public static FixedLiteralLengthHuffman getInstance() {
      return INSTANCE;
   }
}
