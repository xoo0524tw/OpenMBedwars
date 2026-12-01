package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class DeflateUtil {
   private static int[] INDICES_FROM_CODE_LENGTH_ORDER = new int[]{16, 17, 18, 0, 8, 7, 9, 6, 10, 5, 11, 4, 12, 3, 13, 2, 14, 1, 15};

   public static void readDynamicTables(ByteArray var0, int[] var1, Huffman[] var2) {
      int var3 = var0.readBits(var1, 5) + 257;
      int var4 = var0.readBits(var1, 5) + 1;
      int var5 = var0.readBits(var1, 4) + 4;
      int[] var6 = new int[19];

      for (int var7 = 0; var7 < var5; var7++) {
         byte var8 = (byte)var0.readBits(var1, 3);
         int var9 = codeLengthOrderToIndex(var7);
         var6[var9] = var8;
      }

      Huffman var12 = new Huffman(var6);
      int[] var13 = new int[var3];
      readCodeLengths(var0, var1, var13, var12);
      Huffman var14 = new Huffman(var13);
      int[] var10 = new int[var4];
      readCodeLengths(var0, var1, var10, var12);
      Huffman var11 = new Huffman(var10);
      var2[0] = var14;
      var2[1] = var11;
   }

   private static void readCodeLengths(ByteArray var0, int[] var1, int[] var2, Huffman var3) { try {
      for (int var4 = 0; var4 < var2.length; var4++) {
         int var5 = var3.readSym(var0, var1);
         if (0 <= var5 && var5 <= 15) {
            var2[var4] = var5;
         } else {
            int var6;
            switch (var5) {
               case 16:
                  var5 = var2[var4 - 1];
                  var6 = var0.readBits(var1, 2) + 3;
                  break;
               case 17:
                  var5 = 0;
                  var6 = var0.readBits(var1, 3) + 3;
                  break;
               case 18:
                  var5 = 0;
                  var6 = var0.readBits(var1, 7) + 11;
                  break;
               default:
                  String var7 = String.format("[%s] Bad code length '%d' at the bit index '%d'.", DeflateUtil.class.getSimpleName(), var5, var1);
                  throw new FormatException(var7);
            }

            for (int var9 = 0; var9 < var6; var9++) {
               var2[var4 + var9] = var5;
            }

            var4 += var6 - 1;
         }
      }
    } catch (Throwable _st) { throw DeflateUtil._sneakyThrow(_st); } }

   private static int codeLengthOrderToIndex(int var0) {
      return INDICES_FROM_CODE_LENGTH_ORDER[var0];
   }

   public static int readLength(ByteArray var0, int[] var1, int var2) { try {
      short var3;
      byte var4;
      switch (var2) {
         case 257:
         case 258:
         case 259:
         case 260:
         case 261:
         case 262:
         case 263:
         case 264:
            return var2 - 254;
         case 265:
            var3 = 11;
            var4 = 1;
            break;
         case 266:
            var3 = 13;
            var4 = 1;
            break;
         case 267:
            var3 = 15;
            var4 = 1;
            break;
         case 268:
            var3 = 17;
            var4 = 1;
            break;
         case 269:
            var3 = 19;
            var4 = 2;
            break;
         case 270:
            var3 = 23;
            var4 = 2;
            break;
         case 271:
            var3 = 27;
            var4 = 2;
            break;
         case 272:
            var3 = 31;
            var4 = 2;
            break;
         case 273:
            var3 = 35;
            var4 = 3;
            break;
         case 274:
            var3 = 43;
            var4 = 3;
            break;
         case 275:
            var3 = 51;
            var4 = 3;
            break;
         case 276:
            var3 = 59;
            var4 = 3;
            break;
         case 277:
            var3 = 67;
            var4 = 4;
            break;
         case 278:
            var3 = 83;
            var4 = 4;
            break;
         case 279:
            var3 = 99;
            var4 = 4;
            break;
         case 280:
            var3 = 115;
            var4 = 4;
            break;
         case 281:
            var3 = 131;
            var4 = 5;
            break;
         case 282:
            var3 = 163;
            var4 = 5;
            break;
         case 283:
            var3 = 195;
            var4 = 5;
            break;
         case 284:
            var3 = 227;
            var4 = 5;
            break;
         case 285:
            return 258;
         default:
            String var5 = String.format("[%s] Bad literal/length code '%d' at the bit index '%d'.", DeflateUtil.class.getSimpleName(), var2, var1[0]);
            throw new FormatException(var5);
      }

      int var6 = var0.readBits(var1, var4);
      return var3 + var6;
    } catch (Throwable _st) { throw DeflateUtil._sneakyThrow(_st); } }

   public static int readDistance(ByteArray var0, int[] var1, Huffman var2) { try {
      int var3 = var2.readSym(var0, var1);
      short var4;
      byte var5;
      switch (var3) {
         case 0:
         case 1:
         case 2:
         case 3:
            return var3 + 1;
         case 4:
            var4 = 5;
            var5 = 1;
            break;
         case 5:
            var4 = 7;
            var5 = 1;
            break;
         case 6:
            var4 = 9;
            var5 = 2;
            break;
         case 7:
            var4 = 13;
            var5 = 2;
            break;
         case 8:
            var4 = 17;
            var5 = 3;
            break;
         case 9:
            var4 = 25;
            var5 = 3;
            break;
         case 10:
            var4 = 33;
            var5 = 4;
            break;
         case 11:
            var4 = 49;
            var5 = 4;
            break;
         case 12:
            var4 = 65;
            var5 = 5;
            break;
         case 13:
            var4 = 97;
            var5 = 5;
            break;
         case 14:
            var4 = 129;
            var5 = 6;
            break;
         case 15:
            var4 = 193;
            var5 = 6;
            break;
         case 16:
            var4 = 257;
            var5 = 7;
            break;
         case 17:
            var4 = 385;
            var5 = 7;
            break;
         case 18:
            var4 = 513;
            var5 = 8;
            break;
         case 19:
            var4 = 769;
            var5 = 8;
            break;
         case 20:
            var4 = 1025;
            var5 = 9;
            break;
         case 21:
            var4 = 1537;
            var5 = 9;
            break;
         case 22:
            var4 = 2049;
            var5 = 10;
            break;
         case 23:
            var4 = 3073;
            var5 = 10;
            break;
         case 24:
            var4 = 4097;
            var5 = 11;
            break;
         case 25:
            var4 = 6145;
            var5 = 11;
            break;
         case 26:
            var4 = 8193;
            var5 = 12;
            break;
         case 27:
            var4 = 12289;
            var5 = 12;
            break;
         case 28:
            var4 = 16385;
            var5 = 13;
            break;
         case 29:
            var4 = 24577;
            var5 = 13;
            break;
         default:
            String var6 = String.format("[%s] Bad distance code '%d' at the bit index '%d'.", DeflateUtil.class.getSimpleName(), var3, var1[0]);
            throw new FormatException(var6);
      }

      int var7 = var0.readBits(var1, var5);
      return var4 + var7;
    } catch (Throwable _st) { throw DeflateUtil._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
