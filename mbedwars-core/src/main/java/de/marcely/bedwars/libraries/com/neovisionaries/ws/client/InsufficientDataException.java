package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class InsufficientDataException extends WebSocketException {
   private static final long serialVersionUID = 1L;
   private final int mRequestedByteCount;
   private final int mReadByteCount;

   public InsufficientDataException(int var1, int var2) {
      super(WebSocketError.INSUFFICENT_DATA, "The end of the stream has been reached unexpectedly.");
      this.mRequestedByteCount = var1;
      this.mReadByteCount = var2;
   }

   public int getRequestedByteCount() {
      return this.mRequestedByteCount;
   }

   public int getReadByteCount() {
      return this.mReadByteCount;
   }
}
