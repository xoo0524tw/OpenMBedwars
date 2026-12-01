package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import java.util.Map.Entry;

class PerMessageDeflateExtension extends PerMessageCompressionExtension {
   private static final String SERVER_NO_CONTEXT_TAKEOVER = "server_no_context_takeover";
   private static final String CLIENT_NO_CONTEXT_TAKEOVER = "client_no_context_takeover";
   private static final String SERVER_MAX_WINDOW_BITS = "server_max_window_bits";
   private static final String CLIENT_MAX_WINDOW_BITS = "client_max_window_bits";
   private static final byte[] COMPRESSION_TERMINATOR = new byte[]{0, 0, -1, -1};
   private static final int MIN_BITS = 8;
   private static final int MAX_BITS = 15;
   private static final int MIN_WINDOW_SIZE = 256;
   private static final int MAX_WINDOW_SIZE = 32768;
   private static final int INCOMING_SLIDING_WINDOW_MARGIN = 1024;
   private boolean mServerNoContextTakeover;
   private boolean mClientNoContextTakeover;
   private int mServerWindowSize = 32768;
   private int mClientWindowSize = 32768;
   private int mIncomingSlidingWindowBufferSize;
   private ByteArray mIncomingSlidingWindow;

   public PerMessageDeflateExtension() {
      super("permessage-deflate");
   }

   public PerMessageDeflateExtension(String var1) {
      super(var1);
   }

   @Override
   void validate() {
      for (Entry var2 : this.getParameters().entrySet()) {
         this.validateParameter((String)var2.getKey(), (String)var2.getValue());
      }

      this.mIncomingSlidingWindowBufferSize = this.mServerWindowSize + 1024;
   }

   public boolean isServerNoContextTakeover() {
      return this.mServerNoContextTakeover;
   }

   public boolean isClientNoContextTakeover() {
      return this.mClientNoContextTakeover;
   }

   public int getServerWindowSize() {
      return this.mServerWindowSize;
   }

   public int getClientWindowSize() {
      return this.mClientWindowSize;
   }

   private void validateParameter(String var1, String var2) { try {
      if ("server_no_context_takeover".equals(var1)) {
         this.mServerNoContextTakeover = true;
      } else if ("client_no_context_takeover".equals(var1)) {
         this.mClientNoContextTakeover = true;
      } else if ("server_max_window_bits".equals(var1)) {
         this.mServerWindowSize = this.computeWindowSize(var1, var2);
      } else {
         if (!"client_max_window_bits".equals(var1)) {
            throw new WebSocketException(
               WebSocketError.PERMESSAGE_DEFLATE_UNSUPPORTED_PARAMETER, "permessage-deflate extension contains an unsupported parameter: " + var1
            );
         }

         this.mClientWindowSize = this.computeWindowSize(var1, var2);
      }
    } catch (Throwable _st) { throw PerMessageDeflateExtension._sneakyThrow(_st); } }

   private int computeWindowSize(String var1, String var2) {
      int var3 = this.extractMaxWindowBits(var1, var2);
      short var4 = 256;

      for (int var5 = 8; var5 < var3; var5++) {
         var4 *= 2;
      }

      return var4;
   }

   private int extractMaxWindowBits(String var1, String var2) { try {
      int var3 = this.parseMaxWindowBits(var2);
      if (var3 < 0) {
         String var4 = String.format("The value of %s parameter of permessage-deflate extension is invalid: %s", var1, var2);
         throw new WebSocketException(WebSocketError.PERMESSAGE_DEFLATE_INVALID_MAX_WINDOW_BITS, var4);
      } else {
         return var3;
      }
    } catch (Throwable _st) { throw PerMessageDeflateExtension._sneakyThrow(_st); } }

   private int parseMaxWindowBits(String var1) {
      if (var1 == null) {
         return -1;
      }

      int var2;
      try {
         var2 = Integer.parseInt(var1);
      } catch (NumberFormatException var4) {
         return -1;
      }

      return var2 >= 8 && 15 >= var2 ? var2 : -1;
   }

   @Override
   protected byte[] decompress(byte[] var1) { try {
      int var2 = var1.length + COMPRESSION_TERMINATOR.length;
      ByteArray var3 = new ByteArray(var2);
      var3.put(var1);
      var3.put(COMPRESSION_TERMINATOR);
      if (this.mIncomingSlidingWindow == null) {
         this.mIncomingSlidingWindow = new ByteArray(this.mIncomingSlidingWindowBufferSize);
      }

      int var4 = this.mIncomingSlidingWindow.length();

      try {
         DeflateDecompressor.decompress(var3, this.mIncomingSlidingWindow);
      } catch (Exception var6) {
         throw new WebSocketException(WebSocketError.DECOMPRESSION_ERROR, String.format("Failed to decompress the message: %s", var6.getMessage()), var6);
      }

      byte[] var5 = this.mIncomingSlidingWindow.toBytes(var4);
      this.mIncomingSlidingWindow.shrink(this.mIncomingSlidingWindowBufferSize);
      if (this.mServerNoContextTakeover) {
         this.mIncomingSlidingWindow.clear();
      }

      return var5;
    } catch (Throwable _st) { throw PerMessageDeflateExtension._sneakyThrow(_st); } }

   @Override
   protected byte[] compress(byte[] var1) { try {
      if (!this.canCompress(var1)) {
         return var1;
      }

      try {
         byte[] var2 = DeflateCompressor.compress(var1);
         return adjustCompressedData(var2);
      } catch (Exception var3) {
         throw new WebSocketException(WebSocketError.COMPRESSION_ERROR, String.format("Failed to compress the message: %s", var3.getMessage()), var3);
      }
    } catch (Throwable _st) { throw PerMessageDeflateExtension._sneakyThrow(_st); } }

   private boolean canCompress(byte[] var1) {
      return this.mClientWindowSize == 32768 ? true : var1.length < this.mClientWindowSize;
   }

   private static byte[] adjustCompressedData(byte[] var0) {
      ByteArray var1 = new ByteArray(var0.length + 1);
      var1.put(var0);
      int[] var2 = new int[1];
      boolean[] var3 = new boolean[1];

      while (skipBlock(var1, var2, var3)) {
      }

      if (var3[0]) {
         return var1.toBytes(0, (var2[0] - 1) / 8 + 1 - 4);
      }

      appendEmptyBlock(var1, var2);
      return var1.toBytes(0, (var2[0] - 1) / 8 + 1);
   }

   private static void appendEmptyBlock(ByteArray var0, int[] var1) {
      int var2 = var1[0] % 8;
      switch (var2) {
         case 0:
         case 6:
         case 7:
            var0.put(0);
         default:
            var1[0] += 3;
      }
   }

   private static boolean skipBlock(ByteArray var0, int[] var1, boolean[] var2) { try {
      boolean var3 = var0.readBit(var1);
      if (var3) {
         var0.clearBit(var1[0] - 1);
      }

      int var4 = var0.readBits(var1, 2);
      boolean var5 = false;
      switch (var4) {
         case 0:
            var5 = skipPlainBlock(var0, var1) == 0;
            break;
         case 1:
            skipFixedBlock(var0, var1);
            break;
         case 2:
            skipDynamicBlock(var0, var1);
            break;
         default:
            String var6 = String.format("[%s] Bad compression type '11' at the bit index '%d'.", PerMessageDeflateExtension.class.getSimpleName(), var1[0]);
            throw new FormatException(var6);
      }

      if (var0.length() <= var1[0] / 8) {
         var3 = true;
      }

      if (var3 && var5) {
         var2[0] = true;
      }

      return !var3;
    } catch (Throwable _st) { throw PerMessageDeflateExtension._sneakyThrow(_st); } }

   private static int skipPlainBlock(ByteArray var0, int[] var1) {
      int var2 = var1[0] + 7 & -8;
      int var3 = var2 / 8;
      int var4 = (var0.get(var3) & 255) + (var0.get(var3 + 1) & 255) * 256;
      var3 += 4;
      var1[0] = (var3 + var4) * 8;
      return var4;
   }

   private static void skipFixedBlock(ByteArray var0, int[] var1) {
      skipData(var0, var1, FixedLiteralLengthHuffman.getInstance(), FixedDistanceHuffman.getInstance());
   }

   private static void skipDynamicBlock(ByteArray var0, int[] var1) {
      Huffman[] var2 = new Huffman[2];
      DeflateUtil.readDynamicTables(var0, var1, var2);
      skipData(var0, var1, var2[0], var2[1]);
   }

   private static void skipData(ByteArray var0, int[] var1, Huffman var2, Huffman var3) {
      while (true) {
         int var4 = var2.readSym(var0, var1);
         if (var4 == 256) {
            return;
         }

         if (0 > var4 || var4 > 255) {
            DeflateUtil.readLength(var0, var1, var4);
            DeflateUtil.readDistance(var0, var1, var3);
         }
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
