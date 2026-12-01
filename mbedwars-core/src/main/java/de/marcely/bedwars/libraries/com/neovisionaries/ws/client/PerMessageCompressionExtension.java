package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

abstract class PerMessageCompressionExtension extends WebSocketExtension {
   public PerMessageCompressionExtension(String var1) {
      super(var1);
   }

   public PerMessageCompressionExtension(WebSocketExtension var1) {
      super(var1);
   }

   protected abstract byte[] decompress(byte[] var1);

   protected abstract byte[] compress(byte[] var1);
}
