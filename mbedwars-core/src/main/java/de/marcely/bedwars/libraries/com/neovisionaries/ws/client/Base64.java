package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class Base64 {
   private static final byte[] INDEX_TABLE = new byte[]{
      65,
      66,
      67,
      68,
      69,
      70,
      71,
      72,
      73,
      74,
      75,
      76,
      77,
      78,
      79,
      80,
      81,
      82,
      83,
      84,
      85,
      86,
      87,
      88,
      89,
      90,
      97,
      98,
      99,
      100,
      101,
      102,
      103,
      104,
      105,
      106,
      107,
      108,
      109,
      110,
      111,
      112,
      113,
      114,
      115,
      116,
      117,
      118,
      119,
      120,
      121,
      122,
      48,
      49,
      50,
      51,
      52,
      53,
      54,
      55,
      56,
      57,
      43,
      47
   };

   public static String encode(String var0) {
      return var0 == null ? null : encode(Misc.getBytesUTF8(var0));
   }

   public static String encode(byte[] var0) {
      if (var0 == null) {
         return null;
      }

      int var1 = ((var0.length * 8 + 5) / 6 + 3) / 4 * 4;
      StringBuilder var2 = new StringBuilder(var1);
      byte var3 = 0;

      while (true) {
         int var4 = extractBits(var0, var3);
         if (var4 < 0) {
            for (int var5 = var2.length(); var5 < var1; var5++) {
               var2.append('=');
            }

            return var2.toString();
         }

         var2.append((char)INDEX_TABLE[var4]);
         var3 += 6;
      }
   }

   private static int extractBits(byte[] var0, int var1) {
      int var2 = var1 / 8;
      if (var0.length <= var2) {
         return -1;
      }

      byte var3;
      if (var0.length - 1 == var2) {
         var3 = 0;
      } else {
         var3 = var0[var2 + 1];
      }

      switch (var1 % 24 / 6) {
         case 0:
            return var0[var2] >> 2 & 63;
         case 1:
            return var0[var2] << 4 & 48 | var3 >> 4 & 15;
         case 2:
            return var0[var2] << 2 & 60 | var3 >> 6 & 3;
         case 3:
            return var0[var2] & 63;
         default:
            return 0;
      }
   }
}
