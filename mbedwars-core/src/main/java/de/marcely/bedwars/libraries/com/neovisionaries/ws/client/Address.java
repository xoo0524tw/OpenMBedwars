package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class Address {
   private final String mHost;
   private final int mPort;
   private transient String mString;

   Address(String var1, int var2) {
      this.mHost = var1;
      this.mPort = var2;
   }

   String getHostname() {
      return this.mHost;
   }

   int getPort() {
      return this.mPort;
   }

   @Override
   public String toString() {
      if (this.mString == null) {
         this.mString = String.format("%s:%d", this.mHost, this.mPort);
      }

      return this.mString;
   }
}
