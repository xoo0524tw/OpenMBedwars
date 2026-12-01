package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

public class StatusLine {
   private final String mHttpVersion;
   private final int mStatusCode;
   private final String mReasonPhrase;
   private final String mString;

   StatusLine(String var1) {
      String[] var2 = var1.split(" +", 3);
      if (var2.length < 2) {
         throw new IllegalArgumentException();
      }

      this.mHttpVersion = var2[0];
      this.mStatusCode = Integer.parseInt(var2[1]);
      this.mReasonPhrase = var2.length == 3 ? var2[2] : null;
      this.mString = var1;
   }

   public String getHttpVersion() {
      return this.mHttpVersion;
   }

   public int getStatusCode() {
      return this.mStatusCode;
   }

   public String getReasonPhrase() {
      return this.mReasonPhrase;
   }

   @Override
   public String toString() {
      return this.mString;
   }
}
